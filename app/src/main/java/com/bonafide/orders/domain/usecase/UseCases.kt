package com.bonafide.orders.domain.usecase

import com.bonafide.orders.domain.model.AppError
import com.bonafide.orders.domain.model.BatchSummary
import com.bonafide.orders.domain.model.ExportFormat
import com.bonafide.orders.domain.model.MenuItem
import com.bonafide.orders.domain.model.Order
import com.bonafide.orders.domain.model.OrderItem
import com.bonafide.orders.domain.model.OrderStatus
import com.bonafide.orders.domain.model.Permissions
import com.bonafide.orders.domain.model.Resource
import com.bonafide.orders.domain.model.SalesReport
import com.bonafide.orders.domain.model.ThemeMode
import com.bonafide.orders.domain.model.User
import com.bonafide.orders.domain.repository.AuthRepository
import com.bonafide.orders.domain.repository.BowlRepository
import com.bonafide.orders.domain.repository.MenuRepository
import com.bonafide.orders.domain.repository.OrderRepository
import com.bonafide.orders.domain.repository.ReportExporter
import com.bonafide.orders.domain.repository.SettingsRepository
import com.bonafide.orders.domain.repository.StaffRepository
import com.bonafide.orders.domain.repository.SyncRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.File
import javax.inject.Inject

// ---- Auth / session ----

class SignInUseCase @Inject constructor(private val auth: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Resource<User> =
        auth.signIn(email.trim(), password)
}

/**
 * Pushes pending data to the server before signing out.
 * Returns how many records are still unsynced; signs out only when that is 0, or when [force] is true.
 */
class LogoutWithSyncUseCase @Inject constructor(
    private val auth: AuthRepository,
    private val sync: SyncRepository,
) {
    suspend operator fun invoke(force: Boolean = false): Int {
        if (!force) {
            sync.pushPending()
            val left = sync.pendingCount.first()
            if (left > 0) return left
        }
        auth.signOut()
        return 0
    }
}

class SyncNowUseCase @Inject constructor(private val sync: SyncRepository) {
    suspend operator fun invoke(): Boolean = sync.pushPending()
}

class ObservePendingSyncUseCase @Inject constructor(private val sync: SyncRepository) {
    operator fun invoke(): Flow<Int> = sync.pendingCount
}

// ---- Menu / orders ----

class SeedMenuUseCase @Inject constructor(private val repo: MenuRepository) {
    suspend operator fun invoke() = repo.seedIfEmpty()
}

class ObserveMenuUseCase @Inject constructor(private val repo: MenuRepository) {
    operator fun invoke(): Flow<List<MenuItem>> = repo.observeMenu()
}

class PlaceOrderUseCase @Inject constructor(private val repo: OrderRepository) {
    suspend operator fun invoke(customerName: String, cart: Map<MenuItem, Int>, user: User): Resource<Order> {
        val items = cart.filterValues { it > 0 }.map { (m, q) -> OrderItem(m.id, m.name, m.price, q, m.bowlSize) }
        if (items.isEmpty()) return Resource.Error(AppError.EmptyOrder)
        return repo.placeOrder(customerName.trim(), items, user.uid, user.name)
    }
}

/** Same customer orders again: merge the new items into the existing order. */
class AddItemsToOrderUseCase @Inject constructor(private val repo: OrderRepository) {
    suspend operator fun invoke(order: Order, additions: Map<MenuItem, Int>): Resource<Order> {
        if (additions.values.none { it > 0 }) return Resource.Error(AppError.EmptyOrder)
        val merged = order.items.associateBy { it.menuItemId }.toMutableMap()
        additions.filterValues { it > 0 }.forEach { (m, q) ->
            val existing = merged[m.id]
            merged[m.id] = existing?.copy(quantity = existing.quantity + q)
                ?: OrderItem(m.id, m.name, m.price, q, m.bowlSize)
        }
        return repo.updateOrderItems(order.id, merged.values.toList())
    }
}

class UpdateOrderStatusUseCase @Inject constructor(private val repo: OrderRepository) {
    suspend operator fun invoke(orderId: String, status: OrderStatus) = repo.updateStatus(orderId, status)
}

class ObserveOrdersUseCase @Inject constructor(private val repo: OrderRepository) {
    operator fun invoke(): Flow<List<Order>> = repo.observeOrders()
}

class ObserveOrdersBetweenUseCase @Inject constructor(private val repo: OrderRepository) {
    operator fun invoke(from: Long, to: Long): Flow<List<Order>> = repo.observeOrdersBetween(from, to)
}

class ObserveOrderUseCase @Inject constructor(private val repo: OrderRepository) {
    operator fun invoke(id: String): Flow<Order?> = repo.observeOrder(id)
}

// ---- Bowls ----

class ObserveBowlSummariesUseCase @Inject constructor(private val repo: BowlRepository) {
    operator fun invoke(): Flow<List<BatchSummary>> = repo.observeSummaries()
}

class ObserveActiveBowlsUseCase @Inject constructor(private val repo: BowlRepository) {
    operator fun invoke(): Flow<BatchSummary?> = repo.observeSummaries().map { list -> list.firstOrNull { it.isActive } }
}

class StartBowlBatchUseCase @Inject constructor(private val repo: BowlRepository) {
    suspend operator fun invoke(big: Int, small: Int, user: User) {
        require(user.isAdmin) { "Only admin can add bowls" }
        require(big >= 0 && small >= 0 && big + small > 0)
        repo.startNewBatch(big, small, user.uid)
    }
}

// ---- Staff / settings ----

class ObserveStaffUseCase @Inject constructor(private val repo: StaffRepository) {
    operator fun invoke(): Flow<List<User>> = repo.observeStaff()
}

class CreateStaffUseCase @Inject constructor(private val repo: StaffRepository) {
    suspend operator fun invoke(name: String, email: String, password: String, permissions: Permissions) =
        repo.createStaff(name.trim(), email.trim(), password, permissions)
}

class UpdateStaffPermissionsUseCase @Inject constructor(private val repo: StaffRepository) {
    suspend operator fun invoke(uid: String, permissions: Permissions) = repo.updatePermissions(uid, permissions)
}

class SetStaffActiveUseCase @Inject constructor(private val repo: StaffRepository) {
    suspend operator fun invoke(uid: String, active: Boolean) = repo.setActive(uid, active)
}

class ObserveThemeModeUseCase @Inject constructor(private val repo: SettingsRepository) {
    operator fun invoke(): Flow<ThemeMode> = repo.themeMode
}

class SetThemeModeUseCase @Inject constructor(private val repo: SettingsRepository) {
    suspend operator fun invoke(mode: ThemeMode) = repo.setThemeMode(mode)
}

class ObserveReportEmailsUseCase @Inject constructor(private val repo: SettingsRepository) {
    operator fun invoke(): Flow<List<String>> = repo.reportEmails
}

class SetReportEmailsUseCase @Inject constructor(private val repo: SettingsRepository) {
    suspend operator fun invoke(emails: List<String>) = repo.setReportEmails(emails.map { it.trim() }.filter { it.isNotEmpty() }.distinct())
}

// ---- Export ----

class ExportReportUseCase @Inject constructor(private val exporter: ReportExporter) {
    suspend operator fun invoke(report: SalesReport, format: ExportFormat): File = exporter.exportReport(report, format)
}

class ExportOrderSlipUseCase @Inject constructor(private val exporter: ReportExporter) {
    suspend operator fun invoke(order: Order): File = exporter.exportSlip(order)
}
