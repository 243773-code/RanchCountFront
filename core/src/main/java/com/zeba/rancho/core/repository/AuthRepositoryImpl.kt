package com.zeba.rancho.core.repository

import com.zeba.rancho.core.model.LoginRequest
import com.zeba.rancho.core.model.ProfileResponse
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.model.UserSession
import com.zeba.rancho.core.network.ApiCall
import com.zeba.rancho.core.network.AuthApiService
import com.zeba.rancho.core.security.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow
import java.io.IOException

interface AuthRepository {
    val session: StateFlow<UserSession?>
    suspend fun login(username: String, password: String, rememberMe: Boolean): Resource<UserSession>
    suspend fun fetchProfile(): Resource<ProfileResponse>
    suspend fun checkConnection(): Resource<Unit>
    fun logout()
}

class AuthRepositoryImpl(
    private val api: AuthApiService,
    private val sessionManager: SessionManager
) : AuthRepository {

    override val session: StateFlow<UserSession?> = sessionManager.sessionState

    override suspend fun login(
        username: String,
        password: String,
        rememberMe: Boolean
    ): Resource<UserSession> =
        when (val result = ApiCall.call { api.login(LoginRequest(username.trim(), password)) }) {
            is Resource.Loading -> Resource.Loading
            is Resource.Success -> Resource.Success(sessionManager.saveSession(result.data, rememberMe))
            is Resource.Error -> result
        }

    override suspend fun fetchProfile(): Resource<ProfileResponse> =
        ApiCall.call { api.me() }

    override suspend fun checkConnection(): Resource<Unit> {
        return try {
            val res = api.checkServer()
            if (res.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error("El servidor respondió con código ${res.code()}")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Resource.Error("Sin conexión con el servidor. Verifica que el backend esté encendido y la IP/puerto sean correctos.")
        } catch (e: Exception) {
            Resource.Error("Error al conectar: ${e.localizedMessage ?: "desconocido"}")
        }
    }

    override fun logout() = sessionManager.clearSession()
}
