package com.bonafide.orders.presentation.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bonafide.orders.domain.model.ExportFormat
import com.bonafide.orders.domain.model.ItemSale
import com.bonafide.orders.domain.model.Order
import com.bonafide.orders.domain.model.OrderStatus
import com.bonafide.orders.domain.model.ReportPeriod
import com.bonafide.orders.domain.model.SalesReport
import com.bonafide.orders.domain.model.User
import com.bonafide.orders.domain.repository.AuthRepository
import com.bonafide.orders.domain.report.BuildSalesReportUseCase
import com.bonafide.orders.domain.report.ReportRange
import com.bonafide.orders.domain.usecase.ExportReportUseCase
import com.bonafide.orders.domain.usecase.ObserveActiveBowlsUseCase
import com.bonafide.orders.domain.usecase.ObserveMenuUseCase
import com.bonafide.orders.domain.usecase.ObserveOrdersBetweenUseCase
import com.bonafide.orders.domain.usecase.ObserveReportEmailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import javax.inject.Inject

data class ReportsUiState(
    val period: ReportPeriod = ReportPeriod.DAILY,
    val date: LocalDate = LocalDate.now(),
    val report: SalesReport? = null,
    val query: String = "",
    val leastFirst: Boolean = false,
    val selectedItem: String? = null,
    val isExporting: Boolean = false,
    val emails: List<String> = emptyList(),
    val user: User? = null,
) {
    val canView get() = user?.can?.viewReports == true

    /** Can't go past the current day / month / year. */
    val canGoNext: Boolean
        get() = ReportRange.shift(period, date, 1).let { next ->
            !ReportRange.startDate(period, next).isAfter(LocalDate.now())
        }

    val visibleItems: List<ItemSale>
        get() {
            val all = report?.itemSales.orEmpty().filter { it.name.contains(query.trim(), ignoreCase = true) }
            return if (leastFirst) all.sortedWith(compareBy<ItemSale> { it.quantity }.thenBy { it.name }) else all
        }

    /** Orders in this period that contain the selected item (drill-down). */
    val selectedItemOrders: List<Pair<Order, Int>>
        get() = report?.orders.orEmpty()
            .filter { it.status != OrderStatus.CANCELLED }
            .mapNotNull { o -> o.items.firstOrNull { it.name == selectedItem }?.let { o to it.quantity } }
}

sealed interface ReportEvent {
    data class Share(val file: File, val format: ExportFormat, val forEmail: Boolean, val report: SalesReport, val emails: List<String>) : ReportEvent
    data object ExportFailed : ReportEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReportsViewModel @Inject constructor(
    observeOrdersBetween: ObserveOrdersBetweenUseCase,
    observeMenu: ObserveMenuUseCase,
    observeBowls: ObserveActiveBowlsUseCase,
    observeEmails: ObserveReportEmailsUseCase,
    private val buildReport: BuildSalesReportUseCase,
    private val exportReport: ExportReportUseCase,
    auth: AuthRepository,
) : ViewModel() {

    private data class Local(
        val period: ReportPeriod = ReportPeriod.DAILY,
        val date: LocalDate = LocalDate.now(),
        val query: String = "",
        val leastFirst: Boolean = false,
        val selectedItem: String? = null,
        val isExporting: Boolean = false,
    )

    private val local = MutableStateFlow(Local())

    private val report = local
        .map { it.period to it.date }
        .distinctUntilChanged()
        .flatMapLatest { (period, date) ->
            val (from, to) = ReportRange.of(period, date)
            combine(observeOrdersBetween(from, to), observeMenu(), observeBowls()) { orders, menu, stock ->
                buildReport(period, date, orders, menu, stock)
            }
        }

    val state: StateFlow<ReportsUiState> = combine(local, report, observeEmails(), auth.currentUser) { l, r, emails, user ->
        ReportsUiState(l.period, l.date, r, l.query, l.leastFirst, l.selectedItem, l.isExporting, emails, user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportsUiState())

    private val _events = Channel<ReportEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun setPeriod(p: ReportPeriod) = local.update { it.copy(period = p, date = LocalDate.now(), selectedItem = null) }
    fun previous() = local.update { it.copy(date = ReportRange.shift(it.period, it.date, -1), selectedItem = null) }
    fun next() = local.update {
        val n = ReportRange.shift(it.period, it.date, 1)
        if (ReportRange.startDate(it.period, n).isAfter(LocalDate.now())) it else it.copy(date = n, selectedItem = null)
    }
    fun jumpToCurrent() = local.update { it.copy(date = LocalDate.now(), selectedItem = null) }
    fun onQuery(q: String) = local.update { it.copy(query = q) }
    fun toggleSort() = local.update { it.copy(leastFirst = !it.leastFirst) }
    fun selectItem(name: String?) = local.update { it.copy(selectedItem = name) }

    fun export(format: ExportFormat, forEmail: Boolean = false) {
        val s = state.value
        val r = s.report ?: return
        if (s.isExporting) return
        local.update { it.copy(isExporting = true) }
        viewModelScope.launch {
            try {
                val file = exportReport(r, format)
                _events.send(ReportEvent.Share(file, format, forEmail, r, s.emails))
            } catch (e: Exception) {
                _events.send(ReportEvent.ExportFailed)
            } finally {
                local.update { it.copy(isExporting = false) }
            }
        }
    }
}
