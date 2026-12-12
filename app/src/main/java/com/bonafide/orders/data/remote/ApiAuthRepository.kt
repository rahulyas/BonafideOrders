package com.bonafide.orders.data.remote

import com.bonafide.orders.data.remote.api.ApiService
import com.bonafide.orders.data.remote.dto.LoginRequest
import com.bonafide.orders.domain.model.AppError
import com.bonafide.orders.domain.model.Resource
import com.bonafide.orders.domain.model.User
import com.bonafide.orders.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Email + password login against the Node.js backend (JWT).
 * The last known profile is cached, so the app opens offline; it is refreshed whenever the server is reachable,
 * which is also how role / permission changes made by the admin reach a staff phone.
 */
@Singleton
class ApiAuthRepository @Inject constructor(
    private val api: ApiService,
    private val session: SessionStore,
) : AuthRepository {

    private val _user = MutableStateFlow(session.cachedUser()?.toDomain()?.takeIf { it.isActive })
    private val _restoring = MutableStateFlow(false)

    override val currentUser: StateFlow<User?> = _user.asStateFlow()
    override val isRestoring: StateFlow<Boolean> = _restoring.asStateFlow()

    override suspend fun signIn(email: String, password: String): Resource<User> = try {
        val res = api.login(LoginRequest(email.trim(), password))
        val user = res.user.toDomain()
        if (user == null) {
            Resource.Error(AppError.Unknown("Unexpected profile from server"))
        } else {
            session.save(res.token, res.user)
            _user.value = user
            Resource.Success(user)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Resource.Error(
            when (e.code()) {
                401 -> AppError.InvalidCredentials
                403 -> AppError.AccountDisabled
                else -> AppError.Unknown("Server error ${e.code()}")
            }
        )
    } catch (e: IOException) {
        Resource.Error(AppError.Network)
    } catch (e: Exception) {
        Resource.Error(AppError.Unknown(e.message))
    }

    override suspend fun refreshProfile() {
        if (!session.hasToken) return
        try {
            val dto = api.me().user
            val user = dto.toDomain()
            if (user == null || !user.isActive) {
                signOut()
            } else {
                session.saveUser(dto)
                if (_user.value != user) _user.value = user
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            // Token rejected or account disabled/deleted by the admin.
            if (e.code() == 401 || e.code() == 403) signOut()
        } catch (e: Exception) {
            // Offline or server waking up: keep working with the cached profile.
        }
    }

    override suspend fun signOut() {
        session.clear()
        _user.value = null
    }
}
