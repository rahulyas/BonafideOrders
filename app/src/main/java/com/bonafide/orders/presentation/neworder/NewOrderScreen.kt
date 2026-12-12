package com.bonafide.orders.presentation.neworder

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.bonafide.orders.domain.model.MenuCategory
import com.bonafide.orders.domain.model.MenuItem
import com.bonafide.orders.presentation.common.NoInsets
import com.bonafide.orders.presentation.common.money
import com.bonafide.orders.presentation.common.toText

@StringRes
private fun MenuCategory.titleRes(): Int = when (this) {
    MenuCategory.MINI_STICK_WAFFLE -> R.string.cat_waffles
    MenuCategory.SPECIAL_BROWNIE -> R.string.cat_brownies
    MenuCategory.SPECIAL_CAKE_BOWL -> R.string.cat_cake_bowls
}

/**
 * New order screen. When opened from an order's detail ("Add items"), it adds to that order instead
 * (onBack is then shown as a back arrow).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewOrderScreen(
    onBack: () -> Unit,
    onOpenOrder: (String) -> Unit,
    viewModel: NewOrderViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val ctx = LocalContext.current
    val editing = state.editing

    LaunchedEffect(Unit) {
        viewModel.events.collect { e ->
            when (e) {
                is NewOrderEvent.OrderPlaced -> {
                    if (e.wasEdit) {
                        onBack() // back to the order, which now shows the added items
                    } else {
                        val r = snackbar.showSnackbar(
                            message = ctx.getString(R.string.order_placed, e.orderNumber),
                            actionLabel = ctx.getString(R.string.view),
                            duration = SnackbarDuration.Long,
                        )
                        if (r == SnackbarResult.ActionPerformed) onOpenOrder(e.orderId)
                    }
                }
                is NewOrderEvent.Failed -> snackbar.showSnackbar(e.error.toText(ctx))
            }
        }
    }

    Scaffold(
        contentWindowInsets = NoInsets,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (editing != null) stringResource(R.string.add_items_to, editing.orderNumber)
                        else stringResource(R.string.new_order)
                    )
                },
                navigationIcon = {
                    if (editing != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            CheckoutBar(
                showName = editing == null,
                customerName = state.customerName,
                onCustomerName = viewModel::onCustomerName,
                itemCount = state.itemCount,
                total = state.total,
                enabled = state.itemCount > 0 && !state.isPlacing,
                actionLabel = if (editing != null) R.string.add_to_order else R.string.place_order,
                onPlace = viewModel::place,
            )
        },
    ) { padding ->
        // Adaptive grid: 1 column on phones, 2-3 on tablets/landscape. Always scrollable.
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 340.dp),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding() + 4.dp,
                bottom = padding.calculateBottomPadding() + 16.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            state.menu.forEach { (category, items) ->
                item(key = "h-$category", span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        stringResource(category.titleRes()),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 12.dp, bottom = 2.dp),
                    )
                }
                items(items, key = { it.id }) { item ->
                    MenuItemRow(
                        item = item,
                        quantity = state.cart[item.id] ?: 0,
                        onAdd = { viewModel.increment(item.id) },
                        onRemove = { viewModel.decrement(item.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuItemRow(item: MenuItem, quantity: Int, onAdd: () -> Unit, onRemove: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (quantity > 0) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                Text(money(item.price), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            if (quantity > 0) {
                FilledTonalIconButton(onClick = onRemove) {
                    Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.decrease))
                }
                Box(modifier = Modifier.width(36.dp), contentAlignment = Alignment.Center) {
                    Text("$quantity", style = MaterialTheme.typography.titleMedium)
                }
            }
            FilledIconButton(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.increase))
            }
        }
    }
}

@Composable
private fun CheckoutBar(
    showName: Boolean,
    customerName: String,
    onCustomerName: (String) -> Unit,
    itemCount: Int,
    total: Int,
    enabled: Boolean,
    @StringRes actionLabel: Int,
    onPlace: () -> Unit,
) {
    Surface(tonalElevation = 6.dp, shadowElevation = 8.dp) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (showName) {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = onCustomerName,
                    label = { Text(stringResource(R.string.customer_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (itemCount == 0) stringResource(R.string.cart_empty) else stringResource(R.string.items_count, itemCount),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (itemCount > 0) {
                        Text("${stringResource(R.string.total)}: ${money(total)}", style = MaterialTheme.typography.titleLarge)
                    }
                }
                Button(onClick = onPlace, enabled = enabled) { Text(stringResource(actionLabel)) }
            }
        }
    }
}
