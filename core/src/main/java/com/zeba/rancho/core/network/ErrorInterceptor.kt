package com.zeba.rancho.core.network

import com.zeba.rancho.core.security.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * 401 (fuera del login) -> borra la sesión y avisa a la UI para redirigir al Login.
 * Los 403 se traducen a un mensaje amigable en [ApiCall].
 */
class ErrorInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        val isLogin = request.url.encodedPath.endsWith("/auth/login")
        if (response.code == 401 && !isLogin && sessionManager.isLoggedIn()) {
            sessionManager.clearSession()
            SessionEvents.notifyExpired()
        }
        return response
    }
}
