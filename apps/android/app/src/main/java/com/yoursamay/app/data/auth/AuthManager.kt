package com.yoursamay.app.data.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.yoursamay.app.data.remote.LoginRequest
import com.yoursamay.app.data.remote.YourSamayApi
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.authDataStore by preferencesDataStore("auth")

data class AuthState(
    val accessToken: String,
    val refreshToken: String,
    val email: String,
    val userId: String
)

@Singleton
class AuthManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: YourSamayApi
) {
    private val accessTokenKey = stringPreferencesKey("access_token")
    private val refreshTokenKey = stringPreferencesKey("refresh_token")
    private val emailKey = stringPreferencesKey("email")
    private val userIdKey = stringPreferencesKey("user_id")

    fun observeAuth(): Flow<AuthState?> = context.authDataStore.data.map { prefs ->
        val access = prefs[accessTokenKey] ?: return@map null
        val refresh = prefs[refreshTokenKey] ?: return@map null
        val email = prefs[emailKey] ?: return@map null
        val userId = prefs[userIdKey] ?: return@map null
        AuthState(access, refresh, email, userId)
    }

    suspend fun getAccessToken(): String? =
        context.authDataStore.data.first()[accessTokenKey]

    suspend fun login(email: String, password: String) {
        val response = api.login(LoginRequest(email, password))
        context.authDataStore.edit { prefs ->
            prefs[accessTokenKey] = response.accessToken
            prefs[refreshTokenKey] = response.refreshToken
            prefs[emailKey] = response.user.email
            prefs[userIdKey] = response.user.id
        }
    }

    suspend fun logout() {
        context.authDataStore.edit { it.clear() }
    }
}
