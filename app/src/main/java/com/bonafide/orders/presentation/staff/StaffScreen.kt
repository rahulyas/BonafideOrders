package com.bonafide.orders.presentation.staff

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bonafide.orders.R
import com.bonafide.orders.domain.model.Permissions
import com.bonafide.orders.domain.model.User
import com.bonafide.orders.presentation.common.NoInsets
import com.bonafide.orders.presentation.common.screenPadding
import com.bonafide.orders.presentation.common.toText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffScreen(onBack: () -> Unit, viewModel: StaffViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current

    Scaffold(
        contentWindowInsets = NoInsets,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.staff_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::openDialog,
                icon = { Icon(Icons.Filled.PersonAdd, contentDescription = null) },
                text = { Text(stringResource(R.string.add_staff)) },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (state.staff.isEmpty()) {
                Text(stringResource(R.string.no_staff), modifier = Modifier.padding(padding).padding(24.dp))
            }
            LazyColumn(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                contentPadding = screenPadding(padding).let {
                    androidx.compose.foundation.layout.PaddingValues(
                        start = 16.dp, end = 16.dp,
                        top = padding.calculateTopPadding() + 8.dp,
                        bottom = padding.calculateBottomPadding() + 96.dp, // room for the FAB
                    )
                },
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.staff, key = { it.uid }) { member ->
                    StaffCard(
                        member = member,
                        onPermissions = { viewModel.setPermissions(member.uid, it) },
                        onActive = { viewModel.setStaffActive(member.uid, it) },
                    )
                }
            }
        }
    }

    if (state.dialogOpen) {
        AlertDialog(
            onDismissRequest = viewModel::closeDialog,
            title = { Text(stringResource(R.string.add_staff)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(state.name, viewModel::onName, label = { Text(stringResource(R.string.staff_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        state.email, viewModel::onEmail, label = { Text(stringResource(R.string.email)) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        state.password, viewModel::onPassword, label = { Text(stringResource(R.string.password)) },
                        supportingText = { Text(stringResource(R.string.staff_password_hint)) }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(),
                    )
                    Text(stringResource(R.string.permissions), style = MaterialTheme.typography.titleMedium)
                    PermissionSwitches(state.permissions, viewModel::onNewPermissions)
                    state.error?.let { Text(it.toText(ctx), color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::create, enabled = state.formValid && !state.isCreating) {
                    if (state.isCreating) CircularProgressIndicator(Modifier.padding(2.dp), strokeWidth = 2.dp)
                    else Text(stringResource(R.string.create))
                }
            },
            dismissButton = { TextButton(onClick = viewModel::closeDialog) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun StaffCard(member: User, onPermissions: (Permissions) -> Unit, onActive: (Boolean) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(member.name, style = MaterialTheme.typography.titleMedium)
                    Text(member.email, style = MaterialTheme.typography.bodyMedium)
                }
                Text(stringResource(R.string.staff_active), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(end = 8.dp))
                Switch(checked = member.isActive, onCheckedChange = onActive)
            }
            HorizontalDivider()
            PermissionSwitches(member.permissions, onPermissions)
        }
    }
}

@Composable
private fun PermissionSwitches(p: Permissions, onChange: (Permissions) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        PermissionRow(R.string.perm_create, p.createOrders) { onChange(p.copy(createOrders = it)) }
        PermissionRow(R.string.perm_edit, p.editOrders) { onChange(p.copy(editOrders = it)) }
        PermissionRow(R.string.perm_status, p.changeStatus) { onChange(p.copy(changeStatus = it)) }
        PermissionRow(R.string.perm_cancel, p.cancelOrders) { onChange(p.copy(cancelOrders = it)) }
        PermissionRow(R.string.perm_bowls, p.viewBowlStock) { onChange(p.copy(viewBowlStock = it)) }
        PermissionRow(R.string.perm_reports, p.viewReports) { onChange(p.copy(viewReports = it)) }
    }
}

@Composable
private fun PermissionRow(label: Int, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(label), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}
