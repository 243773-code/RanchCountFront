package com.zeba.rancho.core.network

import com.zeba.rancho.core.model.LoginRequest
import com.zeba.rancho.core.model.LoginResponse
import com.zeba.rancho.core.model.ProfileResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/v1/auth/me")
    suspend fun me(): Response<ProfileResponse>

    /** Endpoint público en SecurityConfig para verificar conectividad real con el backend. */
    @GET("v3/api-docs")
    suspend fun checkServer(): Response<ResponseBody>
}
