package com.bonafide.orders.data.remote

import android.content.Context
import com.bonafide.orders.data.remote.dto.UserDto
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Keeps the login token, the last known profile (so the app opens offline) and the sync cursor. */
@Singleton
class SessionStore @Inject constructor(
    @ApplicationContext context: Context,
    private val gson: Gson,
) {
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    val token: String? get() = prefs.getString(KEY_TOKEN, null)
    val hasToken: Boolean get() = token != null

    /** Server-clock position up to which this phone has downloaded changes. */
    var cursor: Long
        get() = prefs.getLong(KEY_CURSOR, 0L)
        set(value) { prefs.edit().putLong(KEY_CURSOR, value).apply() }

    fun save(token: String, user: UserDto) {
        prefs.edit().putString(KEY_TOKEN, token).putString(KEY_USER, gson.toJson(user)).apply()
    }

    fun saveUser(user: UserDto) {
        prefs.edit().putString(KEY_USER, gson.toJson(user)).apply()
    }

    fun cachedUser(): UserDto? {
        if (!hasToken) return null
        return runCatching { gson.fromJson(prefs.getString(KEY_USER, null), UserDto::class.java) }.getOrNull()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_TOKEN = "token"
        const val KEY_USER = "user"
        const val KEY_CURSOR = "cursor"
    }
}
