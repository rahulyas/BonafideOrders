package com.bonafide.orders.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bonafide.orders.domain.model.AppError
import com.bonafide.orders.domain.model.Resource
import com.bonafide.orders.domain.usecase.SignInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: AppError? = null,
)

@HiltViewModel
class LoginViewModel @Inject constructor(private val signIn: SignInUseCase) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _signedIn = Channel<Unit>(Channel.BUFFERED)
    val signedIn = _signedIn.receiveAsFlow()

    fun onEmail(v: String) = _state.update { it.copy(email = v, error = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, error = null) }

    fun submit() {
        val s = _state.value
        if (s.isLoading) return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val r = signIn(s.email, s.password)) {
                is Resource.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    _signedIn.send(Unit)
                }
                is Resource.Error -> _state.update { it.copy(isLoading = false, error = r.error) }
            }
        }
    }
}
