package com.bonafide.orders.domain.model

enum class Role { ADMIN, STAFF }

enum class OrderStatus { PENDING, PROCESSING, COMPLETED, CANCELLED }

enum class BowlSize { BIG, SMALL }

enum class MenuCategory { MINI_STICK_WAFFLE, SPECIAL_BROWNIE, SPECIAL_CAKE_BOWL }

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class ReportPeriod { DAILY, MONTHLY, YEARLY }

enum class ExportFormat { EXCEL, PDF, IMAGE }

/** What a support-staff account may do. Admin decides these per staff member. */
data class Permissions(
    val createOrders: Boolean = true,
    val editOrders: Boolean = true,
    val changeStatus: Boolean = true,
    val cancelOrders: Boolean = false,
    val viewBowlStock: Boolean = true,
    val viewReports: Boolean = false,
) {
    companion object {
        val ALL = Permissions(true, true, true, true, true, true)
    }
}

data class User(
    val uid: String,
    val email: String,
    val name: String,
    val role: Role,
    val permissions: Permissions = Permissions(),
    val isActive: Boolean = true,
) {
    val isAdmin: Boolean get() = role == Role.ADMIN

    /** Admin always has everything. */
    val can: Permissions get() = if (isAdmin) Permissions.ALL else permissions
}

data class MenuItem(
    val id: Int,
    val name: String,
    val category: MenuCategory,
    val price: Int,
    /** Which bowl this item uses. null = no bowl tracked. */
    val bowlSize: BowlSize?,
    val isAvailable: Boolean = true,
)

data class OrderItem(
    val menuItemId: Int,
    val name: String,
    val unitPrice: Int,
    val quantity: Int,
    val bowlSize: BowlSize?,
) {
    val total: Int get() = unitPrice * quantity
}

data class Order(
    val id: String,
    /** Running number for the day, shown to staff and on the slip. */
    val orderNumber: Int,
    val customerName: String,
    val items: List<OrderItem>,
    val status: OrderStatus,
    val createdBy: String,
    val createdByName: String,
    val createdAt: Long,
    val updatedAt: Long,
) {
    val total: Int get() = items.sumOf { it.total }
}

/** A batch of bowls the admin entered, e.g. 150 big + 150 small. */
data class BowlBatch(
    val id: String,
    val bigTotal: Int,
    val smallTotal: Int,
    val createdAt: Long,
    /** null while the batch is the active one. */
    val closedAt: Long?,
    val createdBy: String,
    val updatedAt: Long,
)

/** Used bowls are always derived from orders (never stored), so devices can't disagree. */
data class BatchSummary(
    val batch: BowlBatch,
    val bigUsed: Int,
    val smallUsed: Int,
) {
    val bigRemaining: Int get() = (batch.bigTotal - bigUsed).coerceAtLeast(0)
    val smallRemaining: Int get() = (batch.smallTotal - smallUsed).coerceAtLeast(0)
    val isActive: Boolean get() = batch.closedAt == null
}

// ---- Reports ----

data class ItemSale(val name: String, val quantity: Int, val revenue: Int)

data class BreakdownRow(val label: String, val orders: Int, val revenue: Int)

data class SalesReport(
    val period: ReportPeriod,
    val label: String,
    val from: Long,
    val to: Long,
    /** All orders in range, including cancelled ones. */
    val orders: List<Order>,
    val validOrderCount: Int,
    val totalRevenue: Int,
    val totalItems: Int,
    /** Every menu item, most sold first (unsold items included with 0). */
    val itemSales: List<ItemSale>,
    val topItem: ItemSale?,
    val lowestItem: ItemSale?,
    val bigBowlsSold: Int,
    val smallBowlsSold: Int,
    val statusCounts: Map<OrderStatus, Int>,
    val breakdown: List<BreakdownRow>,
    /** Active bowl batch at the time the report was generated. */
    val bowlStock: BatchSummary?,
) {
    val averageOrder: Int get() = if (validOrderCount == 0) 0 else totalRevenue / validOrderCount
}

sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val error: AppError) : Resource<Nothing>()
}

sealed class AppError {
    data class BowlShortage(val size: BowlSize, val available: Int) : AppError()
    data object InvalidCredentials : AppError()
    data object AccountDisabled : AppError()
    data object Network : AppError()
    data object EmptyOrder : AppError()
    data class Unknown(val message: String?) : AppError()
}
