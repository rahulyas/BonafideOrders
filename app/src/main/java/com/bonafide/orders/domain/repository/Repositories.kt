package com.bonafide.orders.domain.repository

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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

interface AuthRepository {
    val currentUser: StateFlow<User?>

    /** true while a saved session is still being loaded at app start. */
    val isRestoring: StateFlow<Boolean>
    suspend fun signIn(email: String, password: String): Resource<User>

    /** Re-reads the profile from the server (role / permission changes, disabled account). No-op offline. */
    suspend fun refreshProfile()
    suspend fun signOut()
}

interface StaffRepository {
    fun observeStaff(): Flow<List<User>>
    suspend fun createStaff(name: String, email: String, password: String, permissions: Permissions): Resource<Unit>
    suspend fun updatePermissions(uid: String, permissions: Permissions)
    suspend fun setActive(uid: String, active: Boolean)
}

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    val reportEmails: Flow<List<String>>
    suspend fun setThemeMode(mode: ThemeMode)

    /** Saved locally and on the server so the daily e-mail still goes out after an uninstall. */
    suspend fun setReportEmails(emails: List<String>)

    /** Uploads recipients changed offline (or restores them on a fresh install). */
    suspend fun syncReportEmails()
}

interface SyncRepository {
    /** Local records not yet confirmed by the server. */
    val pendingCount: Flow<Int>

    /** Pushes everything pending. Returns true only if nothing is left to push. */
    suspend fun pushPending(): Boolean

    /** Downloads changes made on other phones. Returns true if the server was reached. */
    suspend fun pullChanges(): Boolean

    /** Starts the foreground refresh loop (every 15s while the app is on screen). */
    fun startListening()
    fun stopListening()
}

interface MenuRepository {
    fun observeMenu(): Flow<List<MenuItem>>
    suspend fun seedIfEmpty()
}

interface OrderRepository {
    fun observeOrders(): Flow<List<Order>>
    fun observeOrdersBetween(from: Long, to: Long): Flow<List<Order>>
    fun observeOrder(id: String): Flow<Order?>
    suspend fun placeOrder(
        customerName: String,
        items: List<OrderItem>,
        createdBy: String,
        createdByName: String,
    ): Resource<Order>

    /** Replaces the order's items (adding items for a returning customer). */
    suspend fun updateOrderItems(orderId: String, items: List<OrderItem>): Resource<Order>
    suspend fun updateStatus(orderId: String, status: OrderStatus)
}

interface BowlRepository {
    /** Newest batch first. */
    fun observeSummaries(): Flow<List<BatchSummary>>

    /** Admin only: closes the current batch and starts a new one. */
    suspend fun startNewBatch(big: Int, small: Int, createdBy: String)
}

interface ReportExporter {
    suspend fun exportReport(report: SalesReport, format: ExportFormat): File

    /** Slip with a Customer copy and a Shop copy. */
    suspend fun exportSlip(order: Order): File
}
