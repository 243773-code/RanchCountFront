package com.zeba.rancho.feature.operaciones.data

import com.zeba.rancho.core.model.EstadoBovino
import com.zeba.rancho.core.model.Sexo
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface OperacionesApiService {

    // --- Bovinos ---
    @GET("api/v1/bovinos")
    suspend fun listarBovinos(
        @Query("estado") estado: EstadoBovino? = null,
        @Query("sexo") sexo: Sexo? = null
    ): Response<List<BovinoResponse>>

    @GET("api/v1/bovinos/hembras")
    suspend fun listarHembras(
        @Query("estado") estado: EstadoBovino? = null
    ): Response<List<BovinoResponse>>

    @GET("api/v1/bovinos/machos")
    suspend fun listarMachos(
        @Query("estado") estado: EstadoBovino? = null
    ): Response<List<BovinoResponse>>

    @GET("api/v1/bovinos/{id}")
    suspend fun obtenerBovinoPorId(
        @Path("id") id: Long
    ): Response<BovinoResponse>

    @GET("api/v1/bovinos/proximos-partos")
    suspend fun listarProximosPartos(
        @Query("dias") dias: Int = 7
    ): Response<List<BovinoResponse>>

    @POST("api/v1/bovinos")
    suspend fun crearBovino(
        @Body request: BovinoCreateRequest
    ): Response<BovinoResponse>

    @POST("api/v1/bovinos/hembras")
    suspend fun crearHembra(
        @Body request: BovinoHembraCreateRequest
    ): Response<BovinoResponse>

    @POST("api/v1/bovinos/machos")
    suspend fun crearMacho(
        @Body request: BovinoMachoCreateRequest
    ): Response<BovinoResponse>

    @PATCH("api/v1/bovinos/{id}/monta")
    suspend fun registrarMonta(
        @Path("id") id: Long,
        @Body request: MontaRequest
    ): Response<BovinoResponse>

    @PATCH("api/v1/bovinos/{id}/parto")
    suspend fun registrarParto(
        @Path("id") id: Long,
        @Body request: PartoRequest
    ): Response<BovinoResponse>

    @PUT("api/v1/bovinos/{id}")
    suspend fun actualizarBovino(
        @Path("id") id: Long,
        @Body request: BovinoUpdateRequest
    ): Response<BovinoResponse>

    @DELETE("api/v1/bovinos/{id}")
    suspend fun eliminarBovino(
        @Path("id") id: Long
    ): Response<Unit>

    // --- Lotes de Siembra ---
    @GET("api/v1/lotes")
    suspend fun listarLotes(
        @Query("estado") estado: EstadoCultivo? = null
    ): Response<List<LoteSiembraResponse>>

    @GET("api/v1/lotes/{id}")
    suspend fun obtenerLotePorId(
        @Path("id") id: Long
    ): Response<LoteSiembraResponse>

    @GET("api/v1/lotes/{id}/diagnostico-agro")
    suspend fun obtenerDiagnosticoAgro(
        @Path("id") id: Long
    ): Response<DiagnosticoAgroResponse>

    @POST("api/v1/lotes")
    suspend fun crearLote(
        @Body request: LoteSiembraRequest
    ): Response<LoteSiembraResponse>

    @PUT("api/v1/lotes/{id}")
    suspend fun actualizarLote(
        @Path("id") id: Long,
        @Body request: LoteSiembraRequest
    ): Response<LoteSiembraResponse>

    @DELETE("api/v1/lotes/{id}")
    suspend fun eliminarLote(
        @Path("id") id: Long
    ): Response<Unit>

    // --- Clima Local ---
    @GET("api/v1/clima/actual")
    suspend fun consultarClimaActual(
        @Query("lat") lat: Double? = null,
        @Query("lon") lon: Double? = null
    ): Response<ClimaResponse>

    // --- Geolocalizacion (OpenStreetMap Nominatim) ---
    @GET("api/v1/geo/reverse")
    suspend fun reverseGeocode(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double
    ): Response<GeoUbicacionResponse>

    @GET("api/v1/geo/buscar")
    suspend fun buscarUbicacion(
        @Query("q") query: String,
        @Query("limite") limite: Int = 5
    ): Response<List<GeoUbicacionResponse>>

    // --- Perfil del Rancho ---
    @GET("api/v1/rancho")
    suspend fun obtenerRancho(): Response<RanchoConfigResponse>

    @PUT("api/v1/rancho")
    suspend fun actualizarRancho(
        @Body request: RanchoConfigRequest
    ): Response<RanchoConfigResponse>
}
