package com.zeba.rancho.feature.operaciones.data

import com.zeba.rancho.core.model.EstadoBovino
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.model.Sexo
import com.zeba.rancho.core.network.ApiCall

interface OperacionesRepository {
    suspend fun listarBovinos(estado: EstadoBovino? = null, sexo: Sexo? = null): Resource<List<BovinoResponse>>
    suspend fun listarHembras(estado: EstadoBovino? = null): Resource<List<BovinoResponse>>
    suspend fun listarMachos(estado: EstadoBovino? = null): Resource<List<BovinoResponse>>
    suspend fun obtenerBovinoPorId(id: Long): Resource<BovinoResponse>
    suspend fun listarProximosPartos(dias: Int = 7): Resource<List<BovinoResponse>>
    suspend fun crearBovino(request: BovinoCreateRequest): Resource<BovinoResponse>
    suspend fun crearHembra(request: BovinoHembraCreateRequest): Resource<BovinoResponse>
    suspend fun crearMacho(request: BovinoMachoCreateRequest): Resource<BovinoResponse>
    suspend fun registrarMonta(id: Long, request: MontaRequest): Resource<BovinoResponse>
    suspend fun registrarParto(id: Long, request: PartoRequest): Resource<BovinoResponse>
    suspend fun actualizarBovino(id: Long, request: BovinoUpdateRequest): Resource<BovinoResponse>
    suspend fun eliminarBovino(id: Long): Resource<Unit>

    suspend fun listarLotes(estado: EstadoCultivo? = null): Resource<List<LoteSiembraResponse>>
    suspend fun obtenerLotePorId(id: Long): Resource<LoteSiembraResponse>
    suspend fun obtenerDiagnosticoAgro(id: Long): Resource<DiagnosticoAgroResponse>
    suspend fun crearLote(request: LoteSiembraRequest): Resource<LoteSiembraResponse>
    suspend fun actualizarLote(id: Long, request: LoteSiembraRequest): Resource<LoteSiembraResponse>
    suspend fun eliminarLote(id: Long): Resource<Unit>

    suspend fun consultarClimaActual(lat: Double? = null, lon: Double? = null): Resource<ClimaResponse>

    suspend fun reverseGeocode(lat: Double, lon: Double): Resource<GeoUbicacionResponse>
    suspend fun buscarUbicacion(query: String, limite: Int = 5): Resource<List<GeoUbicacionResponse>>

    suspend fun obtenerRancho(): Resource<RanchoConfigResponse>
    suspend fun actualizarRancho(request: RanchoConfigRequest): Resource<RanchoConfigResponse>
}

class OperacionesRepositoryImpl(
    private val api: OperacionesApiService
) : OperacionesRepository {

    override suspend fun listarBovinos(estado: EstadoBovino?, sexo: Sexo?): Resource<List<BovinoResponse>> =
        ApiCall.call { api.listarBovinos(estado, sexo) }

    override suspend fun listarHembras(estado: EstadoBovino?): Resource<List<BovinoResponse>> =
        ApiCall.call { api.listarHembras(estado) }

    override suspend fun listarMachos(estado: EstadoBovino?): Resource<List<BovinoResponse>> =
        ApiCall.call { api.listarMachos(estado) }

    override suspend fun obtenerBovinoPorId(id: Long): Resource<BovinoResponse> =
        ApiCall.call { api.obtenerBovinoPorId(id) }

    override suspend fun listarProximosPartos(dias: Int): Resource<List<BovinoResponse>> =
        ApiCall.call { api.listarProximosPartos(dias) }

    override suspend fun crearBovino(request: BovinoCreateRequest): Resource<BovinoResponse> =
        ApiCall.call { api.crearBovino(request) }

    override suspend fun crearHembra(request: BovinoHembraCreateRequest): Resource<BovinoResponse> =
        ApiCall.call { api.crearHembra(request) }

    override suspend fun crearMacho(request: BovinoMachoCreateRequest): Resource<BovinoResponse> =
        ApiCall.call { api.crearMacho(request) }

    override suspend fun registrarMonta(id: Long, request: MontaRequest): Resource<BovinoResponse> =
        ApiCall.call { api.registrarMonta(id, request) }

    override suspend fun registrarParto(id: Long, request: PartoRequest): Resource<BovinoResponse> =
        ApiCall.call { api.registrarParto(id, request) }

    override suspend fun actualizarBovino(id: Long, request: BovinoUpdateRequest): Resource<BovinoResponse> =
        ApiCall.call { api.actualizarBovino(id, request) }

    override suspend fun eliminarBovino(id: Long): Resource<Unit> =
        ApiCall.callUnit { api.eliminarBovino(id) }

    override suspend fun listarLotes(estado: EstadoCultivo?): Resource<List<LoteSiembraResponse>> =
        ApiCall.call { api.listarLotes(estado) }

    override suspend fun obtenerLotePorId(id: Long): Resource<LoteSiembraResponse> =
        ApiCall.call { api.obtenerLotePorId(id) }

    override suspend fun obtenerDiagnosticoAgro(id: Long): Resource<DiagnosticoAgroResponse> =
        ApiCall.call { api.obtenerDiagnosticoAgro(id) }

    override suspend fun crearLote(request: LoteSiembraRequest): Resource<LoteSiembraResponse> =
        ApiCall.call { api.crearLote(request) }

    override suspend fun actualizarLote(id: Long, request: LoteSiembraRequest): Resource<LoteSiembraResponse> =
        ApiCall.call { api.actualizarLote(id, request) }

    override suspend fun eliminarLote(id: Long): Resource<Unit> =
        ApiCall.callUnit { api.eliminarLote(id) }

    override suspend fun consultarClimaActual(lat: Double?, lon: Double?): Resource<ClimaResponse> =
        ApiCall.call { api.consultarClimaActual(lat, lon) }

    override suspend fun reverseGeocode(lat: Double, lon: Double): Resource<GeoUbicacionResponse> =
        ApiCall.call { api.reverseGeocode(lat, lon) }

    override suspend fun buscarUbicacion(query: String, limite: Int): Resource<List<GeoUbicacionResponse>> =
        ApiCall.call { api.buscarUbicacion(query, limite) }

    override suspend fun obtenerRancho(): Resource<RanchoConfigResponse> =
        ApiCall.call { api.obtenerRancho() }

    override suspend fun actualizarRancho(request: RanchoConfigRequest): Resource<RanchoConfigResponse> =
        ApiCall.call { api.actualizarRancho(request) }
}
