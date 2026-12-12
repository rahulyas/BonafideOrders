package com.bonafide.orders.presentation.orders

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bonafide.orders.domain.model.Order
import com.bonafide.orders.domain.model.OrderStatus
import com.bonafide.orders.domain.model.User
import com.bonafide.orders.domain.repository.AuthRepository
import com.bonafide.orders.domain.usecase.ExportOrderSlipUseCase
import com.bonafide.orders.domain.usecase.ObserveOrderUseCase
import com.bonafide.orders.domain.usecase.ObserveOrdersUseCase
import com.bonafide.orders.domain.usecase.ObservePendingSyncUseCase
import com.bonafide.orders.domain.usecase.UpdateOrderStatusUseCase
import com.bonafide.orders.presentation.common.startOfToday
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

enum class DateFilter { TODAY, ALL }

data class OrdersUiState(
    val orders: List<Order> = emptyList(),
    val status: OrderStatus? = null,
    val dateFilter: DateFilter = DateFilter.TODAY,
    val pendingSync: Int = 0,
) {
    val revenue: Int get() = orders.filter { it.status != OrderStatus.CANCELLED }.sumOf { it.total }
}

@HiltViewModel
class OrdersViewModel @Inject constructor(
    observeOrders: ObserveOrdersUseCase,
    observePending: ObservePendingSyncUseCase,
) : ViewModel() {
    private val status = MutableStateFlow<OrderStatus?>(null)
    private val dateFilter = MutableStateFlow(DateFilter.TODAY)

    val state: StateFlow<OrdersUiState> =
        combine(observeOrders(), status, dateFilter, observePending()) { orders, st, df, pending ->
            val start = startOfToday()
            OrdersUiState(
                orders = orders.filter { (st == null || it.status == st) && (df == DateFilter.ALL || it.createdAt >= start) },
                status = st,
                dateFilter = df,
                pendingSync = pending,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrdersUiState())

    fun setStatus(s: OrderStatus?) { status.value = s }
    fun setDateFilter(f: DateFilter) { dateFilter.value = f }
}

data class OrderDetailUiState(
    val order: Order? = null,
    val user: User? = null,
    val loaded: Boolean = false,
) {
    val canChangeStatus get() = user?.can?.changeStatus == true
    val canCancel get() = user?.can?.cancelOrders == true
    val canEdit get() = user?.can?.editOrders == true
}

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeOrder: ObserveOrderUseCase,
    auth: AuthRepository,
    private val updateStatus: UpdateOrderStatusUseCase,
    private val exportSlip: ExportOrderSlipUseCase,
) : ViewModel() {
    private val orderId: String = checkNotNull(savedStateHandle["orderId"])

    val state: StateFlow<OrderDetailUiState> =
        combine(observeOrder(orderId), auth.currentUser) { order, user -> OrderDetailUiState(order, user, true) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrderDetailUiState())

    private val _slips = Channel<File>(Channel.BUFFERED)
    val slips = _slips.receiveAsFlow()

    fun setStatus(status: OrderStatus) {
        viewModelScope.launch { updateStatus(orderId, status) }
    }

    fun shareSlip() {
        val order = state.value.order ?: return
        viewModelScope.launch { _slips.send(exportSlip(order)) }
    }
}
