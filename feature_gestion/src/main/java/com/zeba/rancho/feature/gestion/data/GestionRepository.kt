package com.zeba.rancho.feature.gestion.data

import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.network.ApiCall

interface GestionRepository {
    suspend fun listarTransacciones(tipo: TipoTransaccion? = null, desde: String? = null, hasta: String? = null): Resource<List<TransaccionResponse>>
    suspend fun obtenerResumen(desde: String? = null, hasta: String? = null): Resource<ResumenFinancieroResponse>
    suspend fun obtenerTransaccionPorId(id: Long): Resource<TransaccionResponse>
    suspend fun crearTransaccion(request: TransaccionRequest): Resource<TransaccionResponse>
    suspend fun actualizarTransaccion(id: Long, request: TransaccionRequest): Resource<TransaccionResponse>
    suspend fun eliminarTransaccion(id: Long): Resource<Unit>

    suspend fun listarUsuarios(): Resource<List<UsuarioResponse>>
    suspend fun obtenerUsuarioPorId(id: Long): Resource<UsuarioResponse>
    suspend fun crearUsuario(request: UsuarioCreateRequest): Resource<UsuarioResponse>
    suspend fun actualizarUsuario(id: Long, request: UsuarioUpdateRequest): Resource<UsuarioResponse>
    suspend fun cambiarPassword(id: Long, request: CambiarPasswordRequest): Resource<Unit>
    suspend fun cambiarEstadoUsuario(id: Long, activo: Boolean): Resource<UsuarioResponse>

    suspend fun verificarPartosTelegram(forzarReenvioHoy: Boolean = false): Resource<AlertaPartoResultadoResponse>

    suspend fun obtenerDashboardResumen(): Resource<DashboardResumenResponse>
}

class GestionRepositoryImpl(
    private val api: GestionApiService
) : GestionRepository {

    override suspend fun listarTransacciones(tipo: TipoTransaccion?, desde: String?, hasta: String?): Resource<List<TransaccionResponse>> =
        ApiCall.call { api.listarTransacciones(tipo, desde, hasta) }

    override suspend fun obtenerResumen(desde: String?, hasta: String?): Resource<ResumenFinancieroResponse> =
        ApiCall.call { api.obtenerResumen(desde, hasta) }

    override suspend fun obtenerTransaccionPorId(id: Long): Resource<TransaccionResponse> =
        ApiCall.call { api.obtenerTransaccionPorId(id) }

    override suspend fun crearTransaccion(request: TransaccionRequest): Resource<TransaccionResponse> =
        ApiCall.call { api.crearTransaccion(request) }

    override suspend fun actualizarTransaccion(id: Long, request: TransaccionRequest): Resource<TransaccionResponse> =
        ApiCall.call { api.actualizarTransaccion(id, request) }

    override suspend fun eliminarTransaccion(id: Long): Resource<Unit> =
        ApiCall.callUnit { api.eliminarTransaccion(id) }

    override suspend fun listarUsuarios(): Resource<List<UsuarioResponse>> =
        ApiCall.call { api.listarUsuarios() }

    override suspend fun obtenerUsuarioPorId(id: Long): Resource<UsuarioResponse> =
        ApiCall.call { api.obtenerUsuarioPorId(id) }

    override suspend fun crearUsuario(request: UsuarioCreateRequest): Resource<UsuarioResponse> =
        ApiCall.call { api.crearUsuario(request) }

    override suspend fun actualizarUsuario(id: Long, request: UsuarioUpdateRequest): Resource<UsuarioResponse> =
        ApiCall.call { api.actualizarUsuario(id, request) }

    override suspend fun cambiarPassword(id: Long, request: CambiarPasswordRequest): Resource<Unit> =
        ApiCall.callUnit { api.cambiarPassword(id, request) }

    override suspend fun cambiarEstadoUsuario(id: Long, activo: Boolean): Resource<UsuarioResponse> =
        ApiCall.call { api.cambiarEstadoUsuario(id, UsuarioEstadoRequest(activo = activo)) }

    override suspend fun verificarPartosTelegram(forzarReenvioHoy: Boolean): Resource<AlertaPartoResultadoResponse> =
        ApiCall.call { api.verificarPartosTelegram(forzarReenvioHoy) }

    override suspend fun obtenerDashboardResumen(): Resource<DashboardResumenResponse> =
        ApiCall.call { api.obtenerDashboardResumen() }
}
