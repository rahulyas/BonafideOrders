package com.bonafide.orders.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bonafide.orders.data.remote.api.ApiService
import com.bonafide.orders.data.remote.dto.EmailsDto
import com.bonafide.orders.domain.model.ThemeMode
import com.bonafide.orders.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsStore by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: ApiService,
) : SettingsRepository {

    private val themeKey = stringPreferencesKey("theme_mode")
    private val emailsKey = stringPreferencesKey("report_emails")
    private val emailsDirtyKey = booleanPreferencesKey("report_emails_dirty")

    override val themeMode: Flow<ThemeMode> = context.settingsStore.data.map { prefs ->
        prefs[themeKey]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM
    }

    override val reportEmails: Flow<List<String>> = context.settingsStore.data.map { prefs ->
        prefs[emailsKey].orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsStore.edit { it[themeKey] = mode.name }
    }

    override suspend fun setReportEmails(emails: List<String>) {
        context.settingsStore.edit {
            it[emailsKey] = emails.joinToString(",")
            it[emailsDirtyKey] = true
        }
        syncReportEmails() // if offline it stays "dirty" and goes out with the next sync
    }

    /** Uploads the recipients if they were changed offline; on a fresh install it restores them from the server. */
    override suspend fun syncReportEmails() {
        try {
            val prefs = context.settingsStore.data.first()
            if (prefs[emailsDirtyKey] == true) {
                val local = prefs[emailsKey].orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }
                api.putReportEmails(EmailsDto(local))
                context.settingsStore.edit { it[emailsDirtyKey] = false }
            } else if (prefs[emailsKey].isNullOrBlank()) {
                val remote = api.reportEmails().emails
                if (remote.isNotEmpty()) context.settingsStore.edit { it[emailsKey] = remote.joinToString(",") }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // offline or server asleep: try again on the next sync
        }
    }
}
