package com.zeba.rancho.core.model

/** Cuerpo de POST /api/v1/auth/login. */
data class LoginRequest(
    val username: String,
    val password: String
)

/** Respuesta real de POST /api/v1/auth/login (AuthResponse del backend). */
data class LoginResponse(
    val accessToken: String,
    val tokenType: String? = null,
    val expiresInMs: Long = 0L,
    val usuarioId: Long,
    val username: String,
    val nombreCompleto: String,
    val rol: Rol
)

/** Sesión autenticada en memoria / persistida de forma cifrada. */
data class UserSession(
    val token: String,
    val usuarioId: Long,
    val username: String,
    val nombreCompleto: String,
    val rol: Rol,
    val expiresAtMs: Long
)

/** Perfil completo del usuario autenticado devuelto por GET /api/v1/auth/me. */
data class ProfileResponse(
    val id: Long,
    val nombreCompleto: String,
    val username: String,
    val telefonoWhatsapp: String?,
    val rol: Rol,
    val activo: Boolean,
    val creadoAt: String?
)
