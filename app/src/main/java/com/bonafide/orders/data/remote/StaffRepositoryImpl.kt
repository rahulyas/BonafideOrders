package com.bonafide.orders.data.remote

import com.bonafide.orders.data.remote.api.ApiService
import com.bonafide.orders.data.remote.dto.ActiveRequest
import com.bonafide.orders.data.remote.dto.CreateStaffRequest
import com.bonafide.orders.domain.model.AppError
import com.bonafide.orders.domain.model.Permissions
import com.bonafide.orders.domain.model.Resource
import com.bonafide.orders.domain.model.User
import com.bonafide.orders.domain.repository.StaffRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeoutOrNull
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StaffRepositoryImpl @Inject constructor(
    private val api: ApiService,
) : StaffRepository {

    private val refresh = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** Loads the list, then reloads every 15 seconds and right after any change made on this phone. */
    override fun observeStaff(): Flow<List<User>> = flow {
        while (true) {
            runCatching { api.staff().staff.mapNotNull { it.toDomain() }.sortedBy { it.name } }
                .onSuccess { emit(it) }
                .onFailure { if (it is CancellationException) throw it }
            withTimeoutOrNull(POLL_MS) { refresh.first() }
        }
    }

    override suspend fun createStaff(
        name: String,
        email: String,
        password: String,
        permissions: Permissions,
    ): Resource<Unit> = try {
        api.createStaff(CreateStaffRequest(name.trim(), email.trim(), password, permissions.toDto()))
        refresh.tryEmit(Unit)
        Resource.Success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Resource.Error(
            when (e.code()) {
                409 -> AppError.Unknown("EMAIL_IN_USE")
                else -> AppError.Unknown("Server error ${e.code()}")
            }
        )
    } catch (e: IOException) {
        Resource.Error(AppError.Network)
    } catch (e: Exception) {
        Resource.Error(AppError.Unknown(e.message))
    }

    // These need the server (staff accounts live there). When offline nothing changes and the list simply
    // keeps showing the old value, instead of crashing.
    override suspend fun updatePermissions(uid: String, permissions: Permissions) {
        try {
            api.updatePermissions(uid, permissions.toDto())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // ignored on purpose
        }
        refresh.tryEmit(Unit)
    }

    override suspend fun setActive(uid: String, active: Boolean) {
        try {
            api.setActive(uid, ActiveRequest(active))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // ignored on purpose
        }
        refresh.tryEmit(Unit)
    }

    private companion object {
        const val POLL_MS = 15_000L
    }
}
