package com.bonafide.orders.presentation.orders

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bonafide.orders.R
import com.bonafide.orders.domain.model.Order
import com.bonafide.orders.domain.model.OrderStatus
import com.bonafide.orders.presentation.common.NoInsets
import com.bonafide.orders.presentation.common.StatusChip
import com.bonafide.orders.presentation.common.formatDateTime
import com.bonafide.orders.presentation.common.labelRes
import com.bonafide.orders.presentation.common.money

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(onOpenOrder: (String) -> Unit, viewModel: OrdersViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = NoInsets,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.orders)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(state.dateFilter == DateFilter.TODAY, { viewModel.setDateFilter(DateFilter.TODAY) }, { Text(stringResource(R.string.filter_today)) })
                FilterChip(state.dateFilter == DateFilter.ALL, { viewModel.setDateFilter(DateFilter.ALL) }, { Text(stringResource(R.string.filter_all_dates)) })
                FilterChip(state.status == null, { viewModel.setStatus(null) }, { Text(stringResource(R.string.filter_all_status)) })
                OrderStatus.entries.forEach { s ->
                    FilterChip(state.status == s, { viewModel.setStatus(s) }, { Text(stringResource(s.labelRes())) })
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(R.string.orders_count, state.orders.size), style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${stringResource(R.string.total)}: ${money(state.revenue)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (state.pendingSync > 0) {
                Text(
                    stringResource(R.string.sync_pending, state.pendingSync),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            if (state.orders.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.no_orders), style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                // Adaptive: 1 column on phones, 2-3 on tablets/landscape. Always scrollable.
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 340.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.orders, key = { it.id }) { order ->
                        OrderCard(order) { onOpenOrder(order.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: Order, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("#${order.orderNumber}  ${order.customerName.ifBlank { stringResource(R.string.walk_in) }}", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(formatDateTime(order.createdAt) + " · " + order.createdByName, style = MaterialTheme.typography.labelMedium)
                }
                StatusChip(order.status)
            }
            Text(
                order.items.joinToString { "${it.quantity}× ${it.name}" },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(money(order.total), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
