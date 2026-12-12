package com.bonafide.orders.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bonafide.orders.domain.model.ThemeMode
import com.bonafide.orders.domain.model.User
import com.bonafide.orders.domain.repository.AuthRepository
import com.bonafide.orders.domain.usecase.LogoutWithSyncUseCase
import com.bonafide.orders.domain.usecase.ObservePendingSyncUseCase
import com.bonafide.orders.domain.usecase.ObserveReportEmailsUseCase
import com.bonafide.orders.domain.usecase.ObserveThemeModeUseCase
import com.bonafide.orders.domain.usecase.SetReportEmailsUseCase
import com.bonafide.orders.domain.usecase.SetThemeModeUseCase
import com.bonafide.orders.domain.usecase.SyncNowUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val user: User? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val emails: List<String> = emptyList(),
    val pending: Int = 0,
    val busy: Boolean = false,
    /** Non-null = logout was blocked because this many records are not synced yet. */
    val unsyncedOnLogout: Int? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    auth: AuthRepository,
    observeTheme: ObserveThemeModeUseCase,
    observeEmails: ObserveReportEmailsUseCase,
    observePending: ObservePendingSyncUseCase,
    private val setTheme: SetThemeModeUseCase,
    private val setEmails: SetReportEmailsUseCase,
    private val syncNow: SyncNowUseCase,
    private val logoutWithSync: LogoutWithSyncUseCase,
) : ViewModel() {

    private data class Local(val busy: Boolean = false, val unsyncedOnLogout: Int? = null)

    private val local = MutableStateFlow(Local())

    val state: StateFlow<SettingsUiState> = combine(
        auth.currentUser, observeTheme(), observeEmails(), observePending(), local,
    ) { user, theme, emails, pending, l ->
        SettingsUiState(user, theme, emails, pending, l.busy, l.unsyncedOnLogout)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun onTheme(mode: ThemeMode) { viewModelScope.launch { setTheme(mode) } }

    fun addEmail(email: String) {
        viewModelScope.launch { setEmails(observeEmailsNow() + email) }
    }

    fun removeEmail(email: String) {
        viewModelScope.launch { setEmails(observeEmailsNow() - email) }
    }

    private suspend fun observeEmailsNow(): List<String> = state.value.emails

    fun sync() {
        viewModelScope.launch {
            local.update { it.copy(busy = true) }
            syncNow()
            local.update { it.copy(busy = false) }
        }
    }

    /** Syncs first, then signs out. If some data could not be uploaded, asks before leaving. */
    fun logout(force: Boolean = false) {
        viewModelScope.launch {
            local.update { it.copy(busy = true, unsyncedOnLogout = null) }
            val left = logoutWithSync(force)
            local.update { it.copy(busy = false, unsyncedOnLogout = if (left > 0) left else null) }
        }
    }

    fun dismissLogoutWarning() = local.update { it.copy(unsyncedOnLogout = null) }
}
