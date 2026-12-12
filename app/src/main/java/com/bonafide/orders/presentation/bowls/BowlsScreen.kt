package com.bonafide.orders.presentation.bowls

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bonafide.orders.R
import com.bonafide.orders.domain.model.BatchSummary
import com.bonafide.orders.presentation.common.NoInsets
import com.bonafide.orders.presentation.common.formatDateTime
import com.bonafide.orders.presentation.common.screenPadding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BowlsScreen(viewModel: BowlsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = NoInsets,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.bowls_title)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                contentPadding = screenPadding(padding),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item { ActiveBatchCard(state.active) }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(stringResource(R.string.bowls_sold_today), style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                                CountLabel(stringResource(R.string.big_bowls), state.soldTodayBig)
                                CountLabel(stringResource(R.string.small_bowls), state.soldTodaySmall)
                            }
                        }
                    }
                }
                if (state.canEdit) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(stringResource(R.string.bowls_add_new), style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = state.bigInput,
                                        onValueChange = viewModel::onBig,
                                        label = { Text(stringResource(R.string.big_bowls)) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                    )
                                    OutlinedTextField(
                                        value = state.smallInput,
                                        onValueChange = viewModel::onSmall,
                                        label = { Text(stringResource(R.string.small_bowls)) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Button(
                                    onClick = viewModel::askConfirm,
                                    enabled = state.inputValid,
                                    modifier = Modifier.fillMaxWidth(),
                                ) { Text(stringResource(R.string.bowls_start_batch)) }
                            }
                        }
                    }
                }
                item { Text(stringResource(R.string.bowls_history), style = MaterialTheme.typography.titleLarge) }
                items(state.history, key = { it.batch.id }) { BatchRow(it) }
            }
        }
    }

    if (state.confirmOpen) {
        val left = state.active
        AlertDialog(
            onDismissRequest = viewModel::dismissConfirm,
            title = { Text(stringResource(R.string.bowls_confirm_title)) },
            text = {
                Text(
                    if (left != null && (left.bigRemaining > 0 || left.smallRemaining > 0))
                        stringResource(R.string.bowls_confirm_body_left, state.big, state.small, left.bigRemaining, left.smallRemaining)
                    else stringResource(R.string.bowls_confirm_body, state.big, state.small)
                )
            },
            confirmButton = { TextButton(onClick = viewModel::confirmStart) { Text(stringResource(R.string.confirm)) } },
            dismissButton = { TextButton(onClick = viewModel::dismissConfirm) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun CountLabel(label: String, value: Int) {
    Column {
        Text("$value", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ActiveBatchCard(active: BatchSummary?) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.bowls_remaining), style = MaterialTheme.typography.titleMedium)
            if (active == null) {
                Text(stringResource(R.string.no_active_batch), style = MaterialTheme.typography.bodyLarge)
            } else {
                RemainingBar(stringResource(R.string.big_bowls), active.bigRemaining, active.batch.bigTotal)
                RemainingBar(stringResource(R.string.small_bowls), active.smallRemaining, active.batch.smallTotal)
                Text(stringResource(R.string.batch_started, formatDateTime(active.batch.createdAt)), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun RemainingBar(label: String, remaining: Int, total: Int) {
    val fraction = if (total == 0) 0f else remaining.toFloat() / total
    val low = total > 0 && remaining <= (total * 0.1f).toInt().coerceAtLeast(5)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row {
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Text("$remaining / $total", fontWeight = FontWeight.Bold, color = if (low) Color(0xFFDC2626) else MaterialTheme.colorScheme.onPrimaryContainer)
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth(),
            color = if (low) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary,
        )
        if (low) Text(stringResource(R.string.bowls_low), color = Color(0xFFDC2626), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun BatchRow(s: BatchSummary) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row {
                Text(formatDateTime(s.batch.createdAt), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(if (s.isActive) R.string.batch_active else R.string.batch_finished),
                    color = if (s.isActive) Color(0xFF16A34A) else MaterialTheme.colorScheme.outline,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Text(
                stringResource(R.string.batch_line_big, s.batch.bigTotal, s.bigUsed, s.bigRemaining),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                stringResource(R.string.batch_line_small, s.batch.smallTotal, s.smallUsed, s.smallRemaining),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
