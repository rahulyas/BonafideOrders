package com.bonafide.orders.presentation.reports

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bonafide.orders.R
import com.bonafide.orders.domain.model.ExportFormat
import com.bonafide.orders.domain.model.ItemSale
import com.bonafide.orders.domain.model.Order
import com.bonafide.orders.domain.model.OrderStatus
import com.bonafide.orders.domain.model.ReportPeriod
import com.bonafide.orders.domain.model.SalesReport
import com.bonafide.orders.presentation.common.NoInsets
import com.bonafide.orders.presentation.common.StatusChip
import com.bonafide.orders.presentation.common.formatDateTime
import com.bonafide.orders.presentation.common.mimeFor
import com.bonafide.orders.presentation.common.money
import com.bonafide.orders.presentation.common.screenPadding
import com.bonafide.orders.presentation.common.shareFile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(onOpenOrder: (String) -> Unit, viewModel: ReportsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { e ->
            when (e) {
                is ReportEvent.Share -> {
                    val periodName = ctx.getString(
                        when (e.report.period) {
                            ReportPeriod.DAILY -> R.string.period_daily
                            ReportPeriod.MONTHLY -> R.string.period_monthly
                            ReportPeriod.YEARLY -> R.string.period_yearly
                        }
                    )
                    shareFile(
                        ctx, e.file, mimeFor(e.format),
                        subject = if (e.forEmail) ctx.getString(R.string.report_email_subject, periodName, e.report.label) else null,
                        body = if (e.forEmail) ctx.getString(R.string.report_email_body, periodName, e.report.label, e.report.validOrderCount, e.report.totalRevenue) else null,
                        emails = if (e.forEmail) e.emails else emptyList(),
                    )
                }
                ReportEvent.ExportFailed -> snackbar.showSnackbar(ctx.getString(R.string.export_failed))
            }
        }
    }

    Scaffold(
        contentWindowInsets = NoInsets,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.reports_title)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        val report = state.report
        if (!state.canView) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.no_access))
            }
            return@Scaffold
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 820.dp).fillMaxWidth(),
                contentPadding = screenPadding(padding),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item { PeriodPicker(state.period, viewModel::setPeriod) }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        IconButton(onClick = viewModel::previous) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.previous))
                        }
                        Text(
                            report?.label.orEmpty(),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f).clickable(onClick = viewModel::jumpToCurrent),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                        IconButton(onClick = viewModel::next, enabled = state.canGoNext) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.next))
                        }
                    }
                }
                if (report == null) {
                    item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
                } else {
                    item { SummaryGrid(report) }
                    item { BowlsCard(report) }
                    item { ExportRow(state.isExporting, viewModel::export) }
                    item { TopLowCard(report) }
                    item { ItemSalesCard(state, viewModel) }
                    if (report.breakdown.isNotEmpty()) item { BreakdownCard(report) }
                    item { Text(stringResource(R.string.orders_in_period, report.orders.size), style = MaterialTheme.typography.titleLarge) }
                    if (report.orders.isEmpty()) item { Text(stringResource(R.string.no_data)) }
                    items(report.orders.reversed(), key = { it.id }) { o -> ReportOrderRow(o) { onOpenOrder(o.id) } }
                }
            }
        }
    }

    // Drill-down: which orders contained this item.
    state.selectedItem?.let { name ->
        AlertDialog(
            onDismissRequest = { viewModel.selectItem(null) },
            title = { Text(name) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.selectedItemOrders.isEmpty()) item { Text(stringResource(R.string.no_data)) }
                    items(state.selectedItemOrders, key = { it.first.id }) { (order, qty) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { viewModel.selectItem(null); onOpenOrder(order.id) },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("#${order.orderNumber}  ${order.customerName.ifBlank { stringResource(R.string.walk_in) }}")
                                Text(formatDateTime(order.createdAt), style = MaterialTheme.typography.labelMedium)
                            }
                            Text("${qty}×", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { viewModel.selectItem(null) }) { Text(stringResource(R.string.ok)) } },
        )
    }
}

@Composable
private fun PeriodPicker(selected: ReportPeriod, onSelect: (ReportPeriod) -> Unit) {
    val options = listOf(
        ReportPeriod.DAILY to R.string.period_daily,
        ReportPeriod.MONTHLY to R.string.period_monthly,
        ReportPeriod.YEARLY to R.string.period_yearly,
    )
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { i, (p, label) ->
            SegmentedButton(
                selected = p == selected,
                onClick = { onSelect(p) },
                shape = SegmentedButtonDefaults.itemShape(i, options.size),
            ) { Text(stringResource(label)) }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun SummaryGrid(r: SalesReport) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(stringResource(R.string.stat_orders), "${r.validOrderCount}", Modifier.weight(1f))
            StatCard(stringResource(R.string.stat_revenue), money(r.totalRevenue), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(stringResource(R.string.stat_items), "${r.totalItems}", Modifier.weight(1f))
            StatCard(stringResource(R.string.stat_avg), money(r.averageOrder), Modifier.weight(1f))
        }
        val cancelled = r.statusCounts[OrderStatus.CANCELLED] ?: 0
        if (cancelled > 0) Text(stringResource(R.string.cancelled_note, cancelled), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun BowlsCard(r: SalesReport) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.bowls_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.bowls_sold_line, r.bigBowlsSold, r.smallBowlsSold))
            r.bowlStock?.let { Text(stringResource(R.string.bowls_left_line, it.bigRemaining, it.smallRemaining)) }
        }
    }
}

@Composable
private fun ExportRow(busy: Boolean, onExport: (ExportFormat, Boolean) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalButton(onClick = { onExport(ExportFormat.EXCEL, false) }, enabled = !busy) {
                Icon(Icons.Filled.TableChart, contentDescription = null); Text(stringResource(R.string.export_excel), Modifier.padding(start = 6.dp))
            }
            FilledTonalButton(onClick = { onExport(ExportFormat.PDF, false) }, enabled = !busy) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null); Text(stringResource(R.string.export_pdf), Modifier.padding(start = 6.dp))
            }
            FilledTonalButton(onClick = { onExport(ExportFormat.IMAGE, false) }, enabled = !busy) {
                Icon(Icons.Filled.Image, contentDescription = null); Text(stringResource(R.string.export_image), Modifier.padding(start = 6.dp))
            }
            OutlinedButton(onClick = { onExport(ExportFormat.PDF, true) }, enabled = !busy) {
                Icon(Icons.Filled.Email, contentDescription = null); Text(stringResource(R.string.email_report), Modifier.padding(start = 6.dp))
            }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}

@Composable
private fun TopLowCard(r: SalesReport) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(R.string.top_item) + ": " + (r.topItem?.let { "${it.name} (${it.quantity})" } ?: "-"),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                stringResource(R.string.lowest_item) + ": " + (r.lowestItem?.let { "${it.name} (${it.quantity})" } ?: "-"),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun ItemSalesCard(state: ReportsUiState, vm: ReportsViewModel) {
    val items = state.visibleItems
    val max = (state.report?.itemSales?.maxOfOrNull { it.quantity } ?: 1).coerceAtLeast(1)
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.item_sales), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = vm::toggleSort) {
                    Icon(Icons.Filled.SwapVert, contentDescription = null)
                    Text(
                        stringResource(if (state.leastFirst) R.string.sort_least else R.string.sort_most),
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::onQuery,
                label = { Text(stringResource(R.string.search_items)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            items.forEach { ItemSaleRow(it, max) { vm.selectItem(it.name) } }
            if (items.isEmpty()) Text(stringResource(R.string.no_data))
        }
    }
}

@Composable
private fun ItemSaleRow(item: ItemSale, max: Int, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 2.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row {
            Text(item.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Text("${item.quantity}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 12.dp))
            Text(money(item.revenue), style = MaterialTheme.typography.bodyMedium)
        }
        LinearProgressIndicator(progress = { item.quantity.toFloat() / max }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun BreakdownCard(r: SalesReport) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(
                    when (r.period) {
                        ReportPeriod.DAILY -> R.string.by_hour
                        ReportPeriod.MONTHLY -> R.string.by_day
                        ReportPeriod.YEARLY -> R.string.by_month
                    }
                ),
                style = MaterialTheme.typography.titleMedium,
            )
            r.breakdown.forEach {
                Row {
                    Text(it.label, modifier = Modifier.weight(1f))
                    Text(stringResource(R.string.orders_count, it.orders), modifier = Modifier.padding(end = 12.dp))
                    Text(money(it.revenue), fontWeight = FontWeight.Bold)
                }
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun ReportOrderRow(order: Order, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("#${order.orderNumber}  ${order.customerName.ifBlank { stringResource(R.string.walk_in) }}", style = MaterialTheme.typography.titleMedium)
                Text(formatDateTime(order.createdAt) + " · " + order.createdByName, style = MaterialTheme.typography.labelMedium)
                Text(order.items.joinToString { "${it.quantity}× ${it.name}" }, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(money(order.total), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                StatusChip(order.status)
            }
        }
    }
}
