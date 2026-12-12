package com.bonafide.orders.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.bonafide.orders.domain.model.BowlSize
import com.bonafide.orders.domain.model.MenuCategory
import com.bonafide.orders.domain.model.OrderStatus

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val category: MenuCategory,
    val price: Int,
    val bowlSize: BowlSize?,
    val isAvailable: Boolean,
)

@Entity(tableName = "orders", indices = [Index("createdAt"), Index("isSynced")])
data class OrderEntity(
    @PrimaryKey val id: String,
    val orderNumber: Int,
    val customerName: String,
    val status: OrderStatus,
    val createdBy: String,
    val createdByName: String,
    val createdAt: Long,
    val updatedAt: Long,
    /** false = local change not yet confirmed by the server. */
    val isSynced: Boolean = false,
)

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("orderId"), Index("menuItemId")],
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Long = 0,
    val orderId: String,
    val menuItemId: Int,
    val name: String,
    val unitPrice: Int,
    val quantity: Int,
    val bowlSize: BowlSize?,
)

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(parentColumn = "id", entityColumn = "orderId")
    val items: List<OrderItemEntity>,
)

@Entity(tableName = "bowl_batches", indices = [Index("isSynced")])
data class BowlBatchEntity(
    @PrimaryKey val id: String,
    val bigTotal: Int,
    val smallTotal: Int,
    val createdAt: Long,
    val closedAt: Long?,
    val createdBy: String,
    val updatedAt: Long,
    val isSynced: Boolean = false,
)
