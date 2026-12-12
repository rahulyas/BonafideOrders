package com.bonafide.orders.presentation.neworder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bonafide.orders.domain.model.AppError
import com.bonafide.orders.domain.model.MenuCategory
import com.bonafide.orders.domain.model.MenuItem
import com.bonafide.orders.domain.model.Order
import com.bonafide.orders.domain.model.Resource
import com.bonafide.orders.domain.repository.AuthRepository
import com.bonafide.orders.domain.usecase.AddItemsToOrderUseCase
import com.bonafide.orders.domain.usecase.ObserveMenuUseCase
import com.bonafide.orders.domain.usecase.ObserveOrderUseCase
import com.bonafide.orders.domain.usecase.PlaceOrderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NewOrderUiState(
    val menu: Map<MenuCategory, List<MenuItem>> = emptyMap(),
    /** menuItemId -> quantity */
    val cart: Map<Int, Int> = emptyMap(),
    val customerName: String = "",
    val isPlacing: Boolean = false,
    /** Set when adding items to an existing order (same customer ordering again). */
    val editing: Order? = null,
) {
    val itemCount: Int get() = cart.values.sum()
    val total: Int get() = menu.values.flatten().sumOf { it.price * (cart[it.id] ?: 0) }
}

sealed interface NewOrderEvent {
    data class OrderPlaced(val orderId: String, val orderNumber: Int, val wasEdit: Boolean) : NewOrderEvent
    data class Failed(val error: AppError) : NewOrderEvent
}

@HiltViewModel
class NewOrderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeMenu: ObserveMenuUseCase,
    observeOrder: ObserveOrderUseCase,
    private val placeOrder: PlaceOrderUseCase,
    private val addItems: AddItemsToOrderUseCase,
    private val auth: AuthRepository,
) : ViewModel() {

    private val editOrderId: String? = savedStateHandle["orderId"]

    private val _state = MutableStateFlow(NewOrderUiState())
    val state: StateFlow<NewOrderUiState> = _state.asStateFlow()

    private val _events = Channel<NewOrderEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        observeMenu()
            .onEach { items ->
                _state.update { s -> s.copy(menu = items.filter { it.isAvailable }.groupBy { it.category }) }
            }
            .launchIn(viewModelScope)

        editOrderId?.let { id ->
            observeOrder(id).onEach { o -> _state.update { it.copy(editing = o) } }.launchIn(viewModelScope)
        }
    }

    fun onCustomerName(v: String) = _state.update { it.copy(customerName = v) }

    fun increment(id: Int) = _state.update { it.copy(cart = it.cart + (id to (it.cart[id] ?: 0) + 1)) }

    fun decrement(id: Int) = _state.update { s ->
        val q = (s.cart[id] ?: 0) - 1
        s.copy(cart = if (q <= 0) s.cart - id else s.cart + (id to q))
    }

    fun place() {
        val s = _state.value
        val user = auth.currentUser.value ?: return
        if (s.isPlacing || s.cart.isEmpty()) return
        if (editOrderId != null && s.editing == null) return // order still loading

        val byId = s.menu.values.flatten().associateBy { it.id }
        val cart = s.cart.mapNotNull { (id, q) -> byId[id]?.let { it to q } }.toMap()
        _state.update { it.copy(isPlacing = true) }

        viewModelScope.launch {
            val result = s.editing?.let { addItems(it, cart) } ?: placeOrder(s.customerName, cart, user)
            when (result) {
                is Resource.Success -> {
                    _state.update { it.copy(cart = emptyMap(), customerName = "", isPlacing = false) }
                    _events.send(NewOrderEvent.OrderPlaced(result.data.id, result.data.orderNumber, s.editing != null))
                }
                is Resource.Error -> {
                    _state.update { it.copy(isPlacing = false) }
                    _events.send(NewOrderEvent.Failed(result.error))
                }
            }
        }
    }
}
