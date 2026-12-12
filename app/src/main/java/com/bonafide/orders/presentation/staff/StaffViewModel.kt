package com.bonafide.orders.presentation.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bonafide.orders.domain.model.AppError
import com.bonafide.orders.domain.model.Permissions
import com.bonafide.orders.domain.model.Resource
import com.bonafide.orders.domain.model.User
import com.bonafide.orders.domain.usecase.CreateStaffUseCase
import com.bonafide.orders.domain.usecase.ObserveStaffUseCase
import com.bonafide.orders.domain.usecase.SetStaffActiveUseCase
import com.bonafide.orders.domain.usecase.UpdateStaffPermissionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StaffUiState(
    val staff: List<User> = emptyList(),
    val dialogOpen: Boolean = false,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val permissions: Permissions = Permissions(),
    val isCreating: Boolean = false,
    val error: AppError? = null,
) {
    val formValid: Boolean
        get() = name.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() && password.length >= 6
}

@HiltViewModel
class StaffViewModel @Inject constructor(
    observeStaff: ObserveStaffUseCase,
    private val createStaff: CreateStaffUseCase,
    private val updatePermissions: UpdateStaffPermissionsUseCase,
    private val setActive: SetStaffActiveUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(StaffUiState())
    val state: StateFlow<StaffUiState> = _state.asStateFlow()

    init {
        observeStaff().onEach { list -> _state.update { it.copy(staff = list) } }.launchIn(viewModelScope)
    }

    fun openDialog() = _state.update { StaffUiState(staff = it.staff, dialogOpen = true) }
    fun closeDialog() = _state.update { it.copy(dialogOpen = false, error = null) }
    fun onName(v: String) = _state.update { it.copy(name = v) }
    fun onEmail(v: String) = _state.update { it.copy(email = v, error = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v) }
    fun onNewPermissions(p: Permissions) = _state.update { it.copy(permissions = p) }

    fun create() {
        val s = _state.value
        if (!s.formValid || s.isCreating) return
        _state.update { it.copy(isCreating = true, error = null) }
        viewModelScope.launch {
            when (val r = createStaff(s.name, s.email, s.password, s.permissions)) {
                is Resource.Success -> _state.update { it.copy(isCreating = false, dialogOpen = false) }
                is Resource.Error -> _state.update { it.copy(isCreating = false, error = r.error) }
            }
        }
    }

    fun setPermissions(uid: String, p: Permissions) {
        viewModelScope.launch { updatePermissions(uid, p) }
    }

    fun setStaffActive(uid: String, active: Boolean) {
        viewModelScope.launch { setActive(uid, active) }
    }
}
