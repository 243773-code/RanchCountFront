package com.zeba.rancho.core.network

import com.zeba.rancho.core.security.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/** Inyecta automáticamente `Authorization: Bearer <token>` en cada petición. */
class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = sessionManager.getToken()
        val builder = original.newBuilder().header("Accept", "application/json")
        if (!token.isNullOrBlank() && original.header("Authorization") == null) {
            builder.header("Authorization", "Bearer $token")
        }
        return chain.proceed(builder.build())
    }
}
