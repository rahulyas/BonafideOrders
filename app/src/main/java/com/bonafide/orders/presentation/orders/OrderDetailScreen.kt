package com.bonafide.orders.presentation.orders

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bonafide.orders.R
import com.bonafide.orders.domain.model.OrderStatus
import com.bonafide.orders.presentation.common.NoInsets
import com.bonafide.orders.presentation.common.StatusChip
import com.bonafide.orders.presentation.common.formatDateTime
import com.bonafide.orders.presentation.common.labelRes
import com.bonafide.orders.presentation.common.money
import com.bonafide.orders.presentation.common.shareFile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    onBack: () -> Unit,
    onAddItems: (String) -> Unit,
    viewModel: OrderDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val order = state.order

    LaunchedEffect(Unit) {
        viewModel.slips.collect { file -> shareFile(ctx, file, "application/pdf") }
    }

    Scaffold(
        contentWindowInsets = NoInsets,
        topBar = {
            TopAppBar(
                title = { Text(if (order != null) stringResource(R.string.order_title, order.orderNumber) else "") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (order != null) {
                        IconButton(onClick = viewModel::shareSlip) {
                            Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.share_slip))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        if (order == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                if (state.loaded) Text(stringResource(R.string.order_not_found))
            }
            return@Scaffold
        }
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                order.customerName.ifBlank { stringResource(R.string.walk_in) },
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f),
                            )
                            StatusChip(order.status)
                        }
                        Text(stringResource(R.string.taken_by, order.createdByName), style = MaterialTheme.typography.bodyMedium)
                        Text(stringResource(R.string.created_at, formatDateTime(order.createdAt)), style = MaterialTheme.typography.bodyMedium)
                        if (order.updatedAt != order.createdAt) {
                            Text(stringResource(R.string.updated_at, formatDateTime(order.updatedAt)), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                if (state.canChangeStatus) {
                    Text(stringResource(R.string.status), style = MaterialTheme.typography.titleMedium)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    ) {
                        OrderStatus.entries
                            .filter { it != OrderStatus.CANCELLED || state.canCancel }
                            .forEach { s ->
                                FilterChip(
                                    selected = order.status == s,
                                    onClick = { viewModel.setStatus(s) },
                                    label = { Text(stringResource(s.labelRes())) },
                                )
                            }
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.items), style = MaterialTheme.typography.titleMedium)
                        order.items.forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${item.quantity}×", modifier = Modifier.padding(end = 10.dp), fontWeight = FontWeight.Bold)
                                Text(item.name, modifier = Modifier.weight(1f))
                                Text(money(item.total))
                            }
                        }
                        HorizontalDivider()
                        Row {
                            Text(stringResource(R.string.total), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Text(money(order.total), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                if (state.canEdit && order.status != OrderStatus.CANCELLED) {
                    Button(onClick = { onAddItems(order.id) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Text(stringResource(R.string.add_items), modifier = Modifier.padding(start = 8.dp))
                    }
                }
                OutlinedButton(onClick = viewModel::shareSlip, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Text(stringResource(R.string.share_slip), modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}
