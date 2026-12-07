package com.zeba.rancho.core.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.zeba.rancho.core.model.LoginResponse
import com.zeba.rancho.core.model.Rol
import com.zeba.rancho.core.model.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Guarda token JWT y rol en EncryptedSharedPreferences (AES-256, clave en Android Keystore).
 * Si el usuario no marca "Recordar sesión", la sesión vive solo en memoria.
 */
class SessionManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences? = createPrefs()

    private val _sessionState = MutableStateFlow<UserSession?>(null)
    val sessionState: StateFlow<UserSession?> = _sessionState.asStateFlow()

    init {
        restoreSession()
    }

    fun saveSession(response: LoginResponse, rememberMe: Boolean): UserSession {
        val session = UserSession(
            token = response.accessToken,
            usuarioId = response.usuarioId,
            username = response.username,
            nombreCompleto = response.nombreCompleto,
            rol = response.rol,
            expiresAtMs = System.currentTimeMillis() + response.expiresInMs.coerceAtLeast(0L)
        )
        if (rememberMe) {
            prefs?.edit()
                ?.putString(KEY_TOKEN, session.token)
                ?.putLong(KEY_USER_ID, session.usuarioId)
                ?.putString(KEY_USERNAME, session.username)
                ?.putString(KEY_NAME, session.nombreCompleto)
                ?.putString(KEY_ROL, session.rol.name)
                ?.putLong(KEY_EXPIRES_AT, session.expiresAtMs)
                ?.apply()
        } else {
            prefs?.edit()?.clear()?.apply()
        }
        _sessionState.value = session
        return session
    }

    fun getToken(): String? = _sessionState.value?.token

    fun isLoggedIn(): Boolean = _sessionState.value != null

    fun clearSession() {
        prefs?.edit()?.clear()?.apply()
        _sessionState.value = null
    }

    private fun restoreSession() {
        val p = prefs ?: return
        val token = p.getString(KEY_TOKEN, null)
        val rol = p.getString(KEY_ROL, null)?.let { runCatching { Rol.valueOf(it) }.getOrNull() }
        val expiresAt = p.getLong(KEY_EXPIRES_AT, 0L)
        if (token.isNullOrBlank() || rol == null || expiresAt <= System.currentTimeMillis()) {
            p.edit().clear().apply()
            return
        }
        _sessionState.value = UserSession(
            token = token,
            usuarioId = p.getLong(KEY_USER_ID, -1L),
            username = p.getString(KEY_USERNAME, "").orEmpty(),
            nombreCompleto = p.getString(KEY_NAME, "").orEmpty(),
            rol = rol,
            expiresAtMs = expiresAt
        )
    }

    private fun createPrefs(): SharedPreferences? {
        fun build(): SharedPreferences {
            val masterKey = MasterKey.Builder(appContext)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            return EncryptedSharedPreferences.create(
                appContext,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }
        return try {
            build()
        } catch (e: Exception) {
            // Keystore o archivo corrupto (restauración de backup, cambio de huella...): se reinicia.
            runCatching {
                appContext.deleteSharedPreferences(PREFS_NAME)
                build()
            }.getOrNull()
        }
    }

    private companion object {
        const val PREFS_NAME = "rancho_secure_session"
        const val KEY_TOKEN = "jwt_access_token"
        const val KEY_USER_ID = "user_id"
        const val KEY_USERNAME = "username"
        const val KEY_NAME = "full_name"
        const val KEY_ROL = "role"
        const val KEY_EXPIRES_AT = "expires_at"
    }
}
