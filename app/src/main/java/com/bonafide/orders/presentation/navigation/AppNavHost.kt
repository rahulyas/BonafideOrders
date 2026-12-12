package com.bonafide.orders.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bonafide.orders.R
import com.bonafide.orders.domain.model.ThemeMode
import com.bonafide.orders.domain.model.User
import com.bonafide.orders.domain.repository.AuthRepository
import com.bonafide.orders.domain.usecase.ObserveThemeModeUseCase
import com.bonafide.orders.presentation.bowls.BowlsScreen
import com.bonafide.orders.presentation.login.LoginScreen
import com.bonafide.orders.presentation.neworder.NewOrderScreen
import com.bonafide.orders.presentation.orders.OrderDetailScreen
import com.bonafide.orders.presentation.orders.OrdersScreen
import com.bonafide.orders.presentation.reports.ReportsScreen
import com.bonafide.orders.presentation.settings.SettingsScreen
import com.bonafide.orders.presentation.staff.StaffScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

object Route {
    const val LOGIN = "login"
    const val ORDERS = "orders"
    const val NEW_ORDER = "new_order?orderId={orderId}"
    const val BOWLS = "bowls"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"
    const val STAFF = "staff"
    const val ORDER_DETAIL = "order/{orderId}"

    fun newOrder() = "new_order"
    fun addItems(orderId: String) = "new_order?orderId=$orderId"
    fun orderDetail(orderId: String) = "order/$orderId"
}

@HiltViewModel
class MainViewModel @Inject constructor(
    auth: AuthRepository,
    observeTheme: ObserveThemeModeUseCase,
) : ViewModel() {
    val user: StateFlow<User?> = auth.currentUser
    val restoring: StateFlow<Boolean> = auth.isRestoring
    val themeMode: Flow<ThemeMode> = observeTheme()
}

private data class NavItem(
    val route: String,
    @StringRes val label: Int,
    val icon: ImageVector,
)

private fun navItemsFor(user: User): List<NavItem> {
    val can = user.can
    return buildList {
        add(NavItem(Route.ORDERS, R.string.nav_orders, Icons.AutoMirrored.Filled.ReceiptLong))
        if (can.createOrders) add(NavItem(Route.NEW_ORDER, R.string.nav_new_order, Icons.Filled.AddShoppingCart))
        if (can.viewBowlStock) add(NavItem(Route.BOWLS, R.string.nav_bowls, Icons.Filled.Inventory2))
        if (can.viewReports) add(NavItem(Route.REPORTS, R.string.nav_reports, Icons.Filled.BarChart))
        add(NavItem(Route.SETTINGS, R.string.nav_settings, Icons.Filled.Settings))
    }
}

@Composable
fun AppRoot(
    launchRoute: String?,
    onLaunchRouteHandled: () -> Unit,
    vm: MainViewModel = hiltViewModel(),
) {
    val user by vm.user.collectAsStateWithLifecycle()
    val restoring by vm.restoring.collectAsStateWithLifecycle()

    if (restoring) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        }
        return
    }

    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    // Signed out (manually, or the admin disabled the account) -> back to login.
    LaunchedEffect(user == null) {
        if (user == null && nav.currentBackStackEntry != null && nav.currentDestination?.route != Route.LOGIN) {
            nav.navigate(Route.LOGIN) { popUpTo(0) }
        }
    }

    // Notification tap -> open the order / reports screen once signed in.
    LaunchedEffect(launchRoute, user?.uid) {
        val u = user
        if (u != null && launchRoute != null) {
            val allowed = !(launchRoute == "reports" && !u.can.viewReports)
            if (allowed) nav.navigate(launchRoute)
            onLaunchRouteHandled()
        }
    }

    val isEditingOrder = route == Route.NEW_ORDER && backStack?.arguments?.getString("orderId") != null
    val topLevel = route in setOf(Route.ORDERS, Route.NEW_ORDER, Route.BOWLS, Route.REPORTS, Route.SETTINGS)
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val showNav = user != null && topLevel && !isEditingOrder && !imeVisible
    val wide = LocalConfiguration.current.screenWidthDp >= 600
    val items = user?.let { navItemsFor(it) }.orEmpty()

    fun go(target: String) = nav.navigate(target) {
        popUpTo(Route.ORDERS) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    Row(modifier = Modifier.fillMaxSize().imePadding()) {
        if (showNav && wide) {
            NavigationRail {
                items.forEach { item ->
                    NavigationRailItem(
                        selected = route == item.route,
                        onClick = { go(if (item.route == Route.NEW_ORDER) Route.newOrder() else item.route) },
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(stringResource(item.label)) },
                    )
                }
            }
        }
        Scaffold(
            modifier = Modifier.weight(1f),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showNav && !wide) {
                    NavigationBar {
                        items.forEach { item ->
                            NavigationBarItem(
                                selected = route == item.route,
                                onClick = { go(if (item.route == Route.NEW_ORDER) Route.newOrder() else item.route) },
                                icon = { Icon(item.icon, contentDescription = null) },
                                label = { Text(stringResource(item.label)) },
                            )
                        }
                    }
                }
            },
        ) { inner ->
            // When the bottom bar is hidden, keep content clear of the system navigation bar.
            val bottomInset = if (showNav && !wide) PaddingValues(0.dp) else WindowInsets.navigationBars.asPaddingValues()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = inner.calculateBottomPadding())
                    .padding(bottom = bottomInset.calculateBottomPadding())
            ) {
                AppNavHost(nav = nav, startLoggedIn = user != null)
            }
        }
    }
}

@Composable
private fun AppNavHost(nav: NavHostController, startLoggedIn: Boolean) {
    NavHost(
        navController = nav,
        startDestination = if (startLoggedIn) Route.ORDERS else Route.LOGIN,
    ) {
        composable(Route.LOGIN) {
            LoginScreen(onSignedIn = {
                nav.navigate(Route.ORDERS) { popUpTo(Route.LOGIN) { inclusive = true } }
            })
        }
        composable(Route.ORDERS) {
            OrdersScreen(onOpenOrder = { nav.navigate(Route.orderDetail(it)) })
        }
        composable(
            route = Route.NEW_ORDER,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType; nullable = true; defaultValue = null }),
        ) {
            NewOrderScreen(
                onBack = { nav.popBackStack() },
                onOpenOrder = { nav.navigate(Route.orderDetail(it)) },
            )
        }
        composable(
            route = Route.ORDER_DETAIL,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType }),
        ) {
            OrderDetailScreen(
                onBack = { nav.popBackStack() },
                onAddItems = { nav.navigate(Route.addItems(it)) },
            )
        }
        composable(Route.BOWLS) { BowlsScreen() }
        composable(Route.REPORTS) {
            ReportsScreen(onOpenOrder = { nav.navigate(Route.orderDetail(it)) })
        }
        composable(Route.SETTINGS) {
            SettingsScreen(onManageStaff = { nav.navigate(Route.STAFF) })
        }
        composable(Route.STAFF) { StaffScreen(onBack = { nav.popBackStack() }) }
    }
}
