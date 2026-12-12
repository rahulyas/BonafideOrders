package com.bonafide.orders.data.remote

import com.bonafide.orders.data.local.entity.BowlBatchEntity
import com.bonafide.orders.data.local.entity.OrderEntity
import com.bonafide.orders.data.local.entity.OrderItemEntity
import com.bonafide.orders.data.remote.dto.BatchDto
import com.bonafide.orders.data.remote.dto.OrderDto
import com.bonafide.orders.data.remote.dto.OrderItemDto
import com.bonafide.orders.data.remote.dto.PermissionsDto
import com.bonafide.orders.data.remote.dto.UserDto
import com.bonafide.orders.domain.model.BowlSize
import com.bonafide.orders.domain.model.OrderStatus
import com.bonafide.orders.domain.model.Permissions
import com.bonafide.orders.domain.model.Role
import com.bonafide.orders.domain.model.User

// ---- Orders ----

fun OrderEntity.toDto(items: List<OrderItemEntity>) = OrderDto(
    id = id,
    orderNumber = orderNumber,
    customerName = customerName,
    status = status.name,
    createdBy = createdBy,
    createdByName = createdByName,
    createdAt = createdAt,
    updatedAt = updatedAt,
    items = items.map {
        OrderItemDto(
            menuItemId = it.menuItemId,
            name = it.name,
            unitPrice = it.unitPrice,
            quantity = it.quantity,
            bowlSize = it.bowlSize?.name,
        )
    },
)

/** null = the record is malformed and is skipped rather than crashing the sync. */
fun OrderDto.toEntities(): Pair<OrderEntity, List<OrderItemEntity>>? = runCatching {
    val order = OrderEntity(
        id = id,
        orderNumber = orderNumber,
        customerName = customerName.orEmpty(),
        status = OrderStatus.valueOf(status),
        createdBy = createdBy.orEmpty(),
        createdByName = createdByName.orEmpty(),
        createdAt = createdAt,
        updatedAt = updatedAt,
        isSynced = true,
    )
    val rows = items.orEmpty().map {
        OrderItemEntity(
            orderId = id,
            menuItemId = it.menuItemId,
            name = it.name,
            unitPrice = it.unitPrice,
            quantity = it.quantity,
            bowlSize = it.bowlSize?.let { s -> BowlSize.valueOf(s) },
        )
    }
    order to rows
}.getOrNull()

// ---- Bowl batches ----

fun BowlBatchEntity.toDto() = BatchDto(
    id = id,
    bigTotal = bigTotal,
    smallTotal = smallTotal,
    createdAt = createdAt,
    closedAt = closedAt,
    createdBy = createdBy,
    updatedAt = updatedAt,
)

fun BatchDto.toEntity() = BowlBatchEntity(
    id = id,
    bigTotal = bigTotal,
    smallTotal = smallTotal,
    createdAt = createdAt,
    closedAt = closedAt,
    createdBy = createdBy.orEmpty(),
    updatedAt = updatedAt,
    isSynced = true,
)

// ---- Users ----

fun Permissions.toDto() = PermissionsDto(
    createOrders = createOrders,
    editOrders = editOrders,
    changeStatus = changeStatus,
    cancelOrders = cancelOrders,
    viewBowlStock = viewBowlStock,
    viewReports = viewReports,
)

fun UserDto.toDomain(): User? = runCatching {
    User(
        uid = id,
        email = email,
        name = name,
        role = Role.valueOf(role),
        permissions = Permissions(
            createOrders = permissions.createOrders,
            editOrders = permissions.editOrders,
            changeStatus = permissions.changeStatus,
            cancelOrders = permissions.cancelOrders,
            viewBowlStock = permissions.viewBowlStock,
            viewReports = permissions.viewReports,
        ),
        isActive = active,
    )
}.getOrNull()
