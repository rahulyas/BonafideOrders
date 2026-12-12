package com.bonafide.orders.data.remote.api

import com.bonafide.orders.data.remote.dto.ActiveRequest
import com.bonafide.orders.data.remote.dto.BatchDto
import com.bonafide.orders.data.remote.dto.CreateStaffRequest
import com.bonafide.orders.data.remote.dto.EmailsDto
import com.bonafide.orders.data.remote.dto.LoginRequest
import com.bonafide.orders.data.remote.dto.LoginResponse
import com.bonafide.orders.data.remote.dto.OrderDto
import com.bonafide.orders.data.remote.dto.PermissionsDto
import com.bonafide.orders.data.remote.dto.PullResponse
import com.bonafide.orders.data.remote.dto.StaffListResponse
import com.bonafide.orders.data.remote.dto.UpsertResponse
import com.bonafide.orders.data.remote.dto.UserEnvelope
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("api/v1/auth/login") suspend fun login(@Body body: LoginRequest): LoginResponse
    @GET("api/v1/auth/me") suspend fun me(): UserEnvelope

    @GET("api/v1/staff") suspend fun staff(): StaffListResponse
    @POST("api/v1/staff") suspend fun createStaff(@Body body: CreateStaffRequest): UserEnvelope
    @PATCH("api/v1/staff/{id}/permissions")
    suspend fun updatePermissions(@Path("id") id: String, @Body body: PermissionsDto): UserEnvelope
    @PATCH("api/v1/staff/{id}/active")
    suspend fun setActive(@Path("id") id: String, @Body body: ActiveRequest): UserEnvelope

    @PUT("api/v1/orders/{id}") suspend fun putOrder(@Path("id") id: String, @Body body: OrderDto): UpsertResponse
    @PUT("api/v1/bowl-batches/{id}") suspend fun putBatch(@Path("id") id: String, @Body body: BatchDto): UpsertResponse
    @GET("api/v1/sync/pull")
    suspend fun pull(@Query("since") since: Long, @Query("limit") limit: Int = 300): PullResponse

    @GET("api/v1/settings/report-emails") suspend fun reportEmails(): EmailsDto
    @PUT("api/v1/settings/report-emails") suspend fun putReportEmails(@Body body: EmailsDto): EmailsDto
}
