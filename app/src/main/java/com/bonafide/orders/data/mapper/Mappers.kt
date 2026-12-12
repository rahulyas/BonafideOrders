package com.bonafide.orders.data.mapper

import com.bonafide.orders.data.local.entity.BowlBatchEntity
import com.bonafide.orders.data.local.entity.MenuItemEntity
import com.bonafide.orders.data.local.entity.OrderItemEntity
import com.bonafide.orders.data.local.entity.OrderWithItems
import com.bonafide.orders.domain.model.BowlBatch
import com.bonafide.orders.domain.model.MenuItem
import com.bonafide.orders.domain.model.Order
import com.bonafide.orders.domain.model.OrderItem

fun MenuItemEntity.toDomain() = MenuItem(id, name, category, price, bowlSize, isAvailable)

fun OrderItemEntity.toDomain() = OrderItem(menuItemId, name, unitPrice, quantity, bowlSize)

fun OrderItem.toEntity(orderId: String) = OrderItemEntity(
    orderId = orderId,
    menuItemId = menuItemId,
    name = name,
    unitPrice = unitPrice,
    quantity = quantity,
    bowlSize = bowlSize,
)

fun OrderWithItems.toDomain() = Order(
    id = order.id,
    orderNumber = order.orderNumber,
    customerName = order.customerName,
    items = items.map { it.toDomain() },
    status = order.status,
    createdBy = order.createdBy,
    createdByName = order.createdByName,
    createdAt = order.createdAt,
    updatedAt = order.updatedAt,
)

fun BowlBatchEntity.toDomain() = BowlBatch(id, bigTotal, smallTotal, createdAt, closedAt, createdBy, updatedAt)
