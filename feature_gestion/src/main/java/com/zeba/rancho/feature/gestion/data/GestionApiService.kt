package com.zeba.rancho.feature.gestion.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface GestionApiService {

    // --- Flujo de Caja / Transacciones ---
    @GET("api/v1/transacciones")
    suspend fun listarTransacciones(
        @Query("tipo") tipo: TipoTransaccion? = null,
        @Query("desde") desde: String? = null,
        @Query("hasta") hasta: String? = null
    ): Response<List<TransaccionResponse>>

    @GET("api/v1/transacciones/resumen")
    suspend fun obtenerResumen(
        @Query("desde") desde: String? = null,
        @Query("hasta") hasta: String? = null
    ): Response<ResumenFinancieroResponse>

    @GET("api/v1/transacciones/{id}")
    suspend fun obtenerTransaccionPorId(
        @Path("id") id: Long
    ): Response<TransaccionResponse>

    @POST("api/v1/transacciones")
    suspend fun crearTransaccion(
        @Body request: TransaccionRequest
    ): Response<TransaccionResponse>

    @PUT("api/v1/transacciones/{id}")
    suspend fun actualizarTransaccion(
        @Path("id") id: Long,
        @Body request: TransaccionRequest
    ): Response<TransaccionResponse>

    @DELETE("api/v1/transacciones/{id}")
    suspend fun eliminarTransaccion(
        @Path("id") id: Long
    ): Response<Unit>

    // --- Usuarios y Colaboradores ---
    @GET("api/v1/usuarios")
    suspend fun listarUsuarios(): Response<List<UsuarioResponse>>

    @GET("api/v1/usuarios/{id}")
    suspend fun obtenerUsuarioPorId(
        @Path("id") id: Long
    ): Response<UsuarioResponse>

    @POST("api/v1/usuarios")
    suspend fun crearUsuario(
        @Body request: UsuarioCreateRequest
    ): Response<UsuarioResponse>

    @PUT("api/v1/usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Long,
        @Body request: UsuarioUpdateRequest
    ): Response<UsuarioResponse>

    @PATCH("api/v1/usuarios/{id}/password")
    suspend fun cambiarPassword(
        @Path("id") id: Long,
        @Body request: CambiarPasswordRequest
    ): Response<Unit>

    @PATCH("api/v1/usuarios/{id}/estado")
    suspend fun cambiarEstadoUsuario(
        @Path("id") id: Long,
        @Body request: UsuarioEstadoRequest
    ): Response<UsuarioResponse>

    // --- Alertas Telegram ---
    @POST("api/v1/alertas/verificar-partos")
    suspend fun verificarPartosTelegram(
        @Query("forzarReenvioHoy") forzarReenvioHoy: Boolean = false
    ): Response<AlertaPartoResultadoResponse>

    // --- Dashboard BFF ---
    @GET("api/v1/dashboard/resumen")
    suspend fun obtenerDashboardResumen(): Response<DashboardResumenResponse>
}
