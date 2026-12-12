package com.bonafide.orders.presentation.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bonafide.orders.R
import com.bonafide.orders.domain.model.Role
import com.bonafide.orders.domain.model.ThemeMode
import com.bonafide.orders.presentation.common.NoInsets
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onManageStaff: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val user = state.user

    Scaffold(
        contentWindowInsets = NoInsets,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (user != null) {
                    SettingsCard {
                        Text(user.name, style = MaterialTheme.typography.titleLarge)
                        Text(user.email, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            stringResource(if (user.role == Role.ADMIN) R.string.role_admin else R.string.role_staff),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                SettingsCard {
                    Text(stringResource(R.string.language), style = MaterialTheme.typography.titleMedium)
                    LanguagePicker()
                    Text(stringResource(R.string.theme), style = MaterialTheme.typography.titleMedium)
                    ThemePicker(state.themeMode, viewModel::onTheme)
                }

                if (user?.isAdmin == true) {
                    SettingsCard {
                        Text(stringResource(R.string.report_emails), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.report_emails_hint), style = MaterialTheme.typography.bodyMedium)
                        state.emails.forEach { email ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(email, modifier = Modifier.weight(1f))
                                IconButton(onClick = { viewModel.removeEmail(email) }) {
                                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.delete))
                                }
                            }
                        }
                        AddEmailRow(onAdd = viewModel::addEmail)
                        OutlinedButton(onClick = onManageStaff, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.manage_staff))
                        }
                    }
                }

                SettingsCard {
                    Text(stringResource(R.string.sync_status), style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (state.pending == 0) stringResource(R.string.all_synced) else stringResource(R.string.sync_pending, state.pending),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(onClick = viewModel::sync, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Sync, contentDescription = null)
                        Text(stringResource(R.string.sync_now), modifier = Modifier.padding(start = 8.dp))
                    }
                }

                Button(
                    onClick = { viewModel.logout() },
                    enabled = !state.busy,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (state.busy) {
                        CircularProgressIndicator(Modifier.padding(2.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onError)
                        Text(stringResource(R.string.logout_syncing), modifier = Modifier.padding(start = 8.dp))
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Text(stringResource(R.string.logout), modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        }
    }

    state.unsyncedOnLogout?.let { count ->
        AlertDialog(
            onDismissRequest = viewModel::dismissLogoutWarning,
            title = { Text(stringResource(R.string.logout_unsynced_title)) },
            text = { Text(stringResource(R.string.logout_unsynced_body, count)) },
            confirmButton = { TextButton(onClick = { viewModel.logout() }) { Text(stringResource(R.string.retry)) } },
            dismissButton = {
                TextButton(onClick = { viewModel.logout(force = true) }) { Text(stringResource(R.string.logout_anyway)) }
            },
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}

@Composable
private fun LanguagePicker() {
    val current = AppCompatDelegate.getApplicationLocales().let { if (it.isEmpty) Locale.getDefault().language else it[0]?.language }
    val options = listOf("en" to R.string.lang_english, "hi" to R.string.lang_hindi)
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { i, (tag, label) ->
            SegmentedButton(
                selected = (current == "hi") == (tag == "hi"),
                onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag)) },
                shape = SegmentedButtonDefaults.itemShape(i, options.size),
            ) { Text(stringResource(label)) }
        }
    }
}

@Composable
private fun ThemePicker(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val options = listOf(
        ThemeMode.SYSTEM to R.string.theme_system,
        ThemeMode.LIGHT to R.string.theme_light,
        ThemeMode.DARK to R.string.theme_dark,
    )
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { i, (mode, label) ->
            SegmentedButton(
                selected = selected == mode,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(i, options.size),
            ) { Text(stringResource(label)) }
        }
    }
}

@Composable
private fun AddEmailRow(onAdd: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it; invalid = false },
            label = { Text(stringResource(R.string.add_email)) },
            isError = invalid,
            supportingText = if (invalid) ({ Text(stringResource(R.string.invalid_email)) }) else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.weight(1f),
        )
        Button(onClick = {
            if (android.util.Patterns.EMAIL_ADDRESS.matcher(text.trim()).matches()) {
                onAdd(text.trim()); text = ""
            } else invalid = true
        }) { Text(stringResource(R.string.add)) }
    }
}
