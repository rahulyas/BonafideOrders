package com.bonafide.orders.presentation.bowls

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bonafide.orders.domain.model.BatchSummary
import com.bonafide.orders.domain.model.BowlSize
import com.bonafide.orders.domain.model.OrderStatus
import com.bonafide.orders.domain.model.User
import com.bonafide.orders.domain.repository.AuthRepository
import com.bonafide.orders.domain.usecase.ObserveBowlSummariesUseCase
import com.bonafide.orders.domain.usecase.ObserveOrdersBetweenUseCase
import com.bonafide.orders.domain.usecase.StartBowlBatchUseCase
import com.bonafide.orders.presentation.common.startOfToday
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BowlsUiState(
    val active: BatchSummary? = null,
    val history: List<BatchSummary> = emptyList(),
    val soldTodayBig: Int = 0,
    val soldTodaySmall: Int = 0,
    val user: User? = null,
    val bigInput: String = "",
    val smallInput: String = "",
    val confirmOpen: Boolean = false,
) {
    val canEdit get() = user?.isAdmin == true
    val big get() = bigInput.toIntOrNull() ?: 0
    val small get() = smallInput.toIntOrNull() ?: 0
    val inputValid get() = big >= 0 && small >= 0 && big + small > 0
}

@HiltViewModel
class BowlsViewModel @Inject constructor(
    observeSummaries: ObserveBowlSummariesUseCase,
    observeOrdersBetween: ObserveOrdersBetweenUseCase,
    private val startBatch: StartBowlBatchUseCase,
    private val auth: AuthRepository,
) : ViewModel() {

    private data class Inputs(val big: String = "", val small: String = "", val confirm: Boolean = false)

    private val inputs = MutableStateFlow(Inputs())
    private val dayStart = startOfToday()

    val state: StateFlow<BowlsUiState> = combine(
        observeSummaries(),
        observeOrdersBetween(dayStart, dayStart + 24L * 3600 * 1000),
        auth.currentUser,
        inputs,
    ) { summaries, todays, user, inp ->
        val lines = todays.filter { it.status != OrderStatus.CANCELLED }.flatMap { it.items }
        BowlsUiState(
            active = summaries.firstOrNull { it.isActive },
            history = summaries,
            soldTodayBig = lines.filter { it.bowlSize == BowlSize.BIG }.sumOf { it.quantity },
            soldTodaySmall = lines.filter { it.bowlSize == BowlSize.SMALL }.sumOf { it.quantity },
            user = user,
            bigInput = inp.big,
            smallInput = inp.small,
            confirmOpen = inp.confirm,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BowlsUiState())

    fun onBig(v: String) = inputs.update { it.copy(big = v.filter(Char::isDigit).take(6)) }
    fun onSmall(v: String) = inputs.update { it.copy(small = v.filter(Char::isDigit).take(6)) }
    fun askConfirm() = inputs.update { it.copy(confirm = true) }
    fun dismissConfirm() = inputs.update { it.copy(confirm = false) }

    fun confirmStart() {
        val s = state.value
        val user = s.user ?: return
        viewModelScope.launch {
            runCatching { startBatch(s.big, s.small, user) }
            inputs.value = Inputs()
        }
    }
}
