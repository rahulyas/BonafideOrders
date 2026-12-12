package com.bonafide.orders.data.remote.dto

// JSON shapes of the Node.js backend (field names must match the server).

//Temporary login: admin@bonafide.com / admin123 and staff@bonafide.com / staff123.

data class LoginRequest(val email: String, val password: String)

data class PermissionsDto(
    val createOrders: Boolean,
    val editOrders: Boolean,
    val changeStatus: Boolean,
    val cancelOrders: Boolean,
    val viewBowlStock: Boolean,
    val viewReports: Boolean,
)

data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val active: Boolean,
    val permissions: PermissionsDto,
)

data class LoginResponse(val token: String, val user: UserDto)
data class UserEnvelope(val user: UserDto)
data class StaffListResponse(val staff: List<UserDto>)
data class CreateStaffRequest(val name: String, val email: String, val password: String, val permissions: PermissionsDto)
data class ActiveRequest(val active: Boolean)

data class OrderItemDto(
    val menuItemId: Int,
    val name: String,
    val unitPrice: Int,
    val quantity: Int,
    val bowlSize: String?,
)

data class OrderDto(
    val id: String,
    val orderNumber: Int,
    val customerName: String,
    val status: String,
    val createdBy: String,
    val createdByName: String,
    val createdAt: Long,
    val updatedAt: Long,
    val items: List<OrderItemDto>,
)

data class BatchDto(
    val id: String,
    val bigTotal: Int,
    val smallTotal: Int,
    val createdAt: Long,
    val closedAt: Long?,
    val createdBy: String,
    val updatedAt: Long,
)

data class PullResponse(
    val orders: List<OrderDto>,
    val batches: List<BatchDto>,
    val cursor: Long,
    val hasMore: Boolean,
)

data class UpsertResponse(val applied: Boolean)
data class EmailsDto(val emails: List<String>)
data class ApiErrorBody(val error: ApiErrorDetail?)
data class ApiErrorDetail(val code: String?, val message: String?)
