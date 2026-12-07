package com.zeba.rancho.feature.gestion.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.feature.gestion.data.AlertaPartoResultadoResponse
import com.zeba.rancho.feature.gestion.data.CambiarPasswordRequest
import com.zeba.rancho.feature.gestion.data.DashboardResumenResponse
import com.zeba.rancho.feature.gestion.data.GestionRepository
import com.zeba.rancho.feature.gestion.data.ResumenFinancieroResponse
import com.zeba.rancho.feature.gestion.data.TipoTransaccion
import com.zeba.rancho.feature.gestion.data.TransaccionRequest
import com.zeba.rancho.feature.gestion.data.TransaccionResponse
import com.zeba.rancho.feature.gestion.data.UsuarioCreateRequest
import com.zeba.rancho.feature.gestion.data.UsuarioResponse
import com.zeba.rancho.feature.gestion.data.UsuarioUpdateRequest
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface GestionEvent {
    data class Success(val message: String) : GestionEvent
    data class Error(val message: String) : GestionEvent
}

class GestionViewModel(
    private val repository: GestionRepository
) : ViewModel() {

    private val _resumenState = MutableStateFlow<Resource<ResumenFinancieroResponse>>(Resource.Loading)
    val resumenState: StateFlow<Resource<ResumenFinancieroResponse>> = _resumenState.asStateFlow()

    private val _transaccionesState = MutableStateFlow<Resource<List<TransaccionResponse>>>(Resource.Loading)
    val transaccionesState: StateFlow<Resource<List<TransaccionResponse>>> = _transaccionesState.asStateFlow()

    private val _usuariosState = MutableStateFlow<Resource<List<UsuarioResponse>>>(Resource.Loading)
    val usuariosState: StateFlow<Resource<List<UsuarioResponse>>> = _usuariosState.asStateFlow()

    private val _alertaState = MutableStateFlow<Resource<AlertaPartoResultadoResponse>?>(null)
    val alertaState: StateFlow<Resource<AlertaPartoResultadoResponse>?> = _alertaState.asStateFlow()

    private val _dashboardResumenState = MutableStateFlow<Resource<DashboardResumenResponse>?>(null)
    val dashboardResumenState: StateFlow<Resource<DashboardResumenResponse>?> = _dashboardResumenState.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _eventFlow = MutableSharedFlow<GestionEvent>()
    val eventFlow: SharedFlow<GestionEvent> = _eventFlow.asSharedFlow()

    val filtroTipo = MutableStateFlow<TipoTransaccion?>(null)
    val filtroDesde = MutableStateFlow<String?>(null)
    val filtroHasta = MutableStateFlow<String?>(null)

    val selectedTransaccion = MutableStateFlow<TransaccionResponse?>(null)
    val selectedUsuario = MutableStateFlow<UsuarioResponse?>(null)

    private var activeSyncCalls = 0

    init {
        refreshAll()
    }

    private inline fun trackSync(crossinline block: suspend () -> Unit) {
        viewModelScope.launch {
            activeSyncCalls++
            _isSyncing.value = true
            try {
                block()
            } finally {
                activeSyncCalls = (activeSyncCalls - 1).coerceAtLeast(0)
                _isSyncing.value = activeSyncCalls > 0
            }
        }
    }

    fun refreshAll() {
        cargarResumen()
        cargarTransacciones()
        cargarUsuarios()
        cargarDashboardResumen()
    }

    fun cargarDashboardResumen() {
        trackSync {
            _dashboardResumenState.value = repository.obtenerDashboardResumen()
        }
    }

    fun cargarResumen(desde: String? = filtroDesde.value, hasta: String? = filtroHasta.value) {
        trackSync {
            _resumenState.value = Resource.Loading
            _resumenState.value = repository.obtenerResumen(desde, hasta)
        }
    }

    fun cargarTransacciones(
        tipo: TipoTransaccion? = filtroTipo.value,
        desde: String? = filtroDesde.value,
        hasta: String? = filtroHasta.value
    ) {
        trackSync {
            _transaccionesState.value = Resource.Loading
            _transaccionesState.value = repository.listarTransacciones(tipo, desde, hasta)
        }
    }

    fun setFiltroTipo(tipo: TipoTransaccion?) {
        filtroTipo.value = tipo
        cargarTransacciones(tipo, filtroDesde.value, filtroHasta.value)
    }

    fun setRangoFechas(desde: String?, hasta: String?) {
        filtroDesde.value = desde
        filtroHasta.value = hasta
        cargarResumen(desde, hasta)
        cargarTransacciones(filtroTipo.value, desde, hasta)
    }

    fun cargarTransaccionDetalle(id: Long) {
        viewModelScope.launch {
            when (val res = repository.obtenerTransaccionPorId(id)) {
                is Resource.Success -> selectedTransaccion.value = res.data
                is Resource.Error -> _eventFlow.emit(GestionEvent.Error(res.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun crearTransaccion(request: TransaccionRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.crearTransaccion(request)) {
                is Resource.Success -> {
                    _eventFlow.emit(GestionEvent.Success("Movimiento contable registrado"))
                    cargarResumen()
                    cargarTransacciones()
                    cargarDashboardResumen()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(GestionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun actualizarTransaccion(id: Long, request: TransaccionRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.actualizarTransaccion(id, request)) {
                is Resource.Success -> {
                    _eventFlow.emit(GestionEvent.Success("Movimiento actualizado"))
                    selectedTransaccion.value = result.data
                    cargarResumen()
                    cargarTransacciones()
                    cargarDashboardResumen()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(GestionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun eliminarTransaccion(id: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            when (val result = repository.eliminarTransaccion(id)) {
                is Resource.Success -> {
                    _eventFlow.emit(GestionEvent.Success("Transacción eliminada"))
                    selectedTransaccion.value = null
                    cargarResumen()
                    cargarTransacciones()
                    cargarDashboardResumen()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(GestionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun cargarUsuarios() {
        trackSync {
            _usuariosState.value = Resource.Loading
            _usuariosState.value = repository.listarUsuarios()
        }
    }

    fun cargarUsuarioDetalle(id: Long) {
        viewModelScope.launch {
            when (val res = repository.obtenerUsuarioPorId(id)) {
                is Resource.Success -> selectedUsuario.value = res.data
                is Resource.Error -> _eventFlow.emit(GestionEvent.Error(res.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun crearUsuario(request: UsuarioCreateRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.crearUsuario(request)) {
                is Resource.Success -> {
                    _eventFlow.emit(GestionEvent.Success("Usuario ${result.data.username} creado"))
                    cargarUsuarios()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(GestionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun actualizarUsuario(id: Long, request: UsuarioUpdateRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.actualizarUsuario(id, request)) {
                is Resource.Success -> {
                    _eventFlow.emit(GestionEvent.Success("Perfil de ${result.data.username} actualizado"))
                    selectedUsuario.value = result.data
                    cargarUsuarios()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(GestionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun cambiarPassword(id: Long, request: CambiarPasswordRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.cambiarPassword(id, request)) {
                is Resource.Success -> {
                    _eventFlow.emit(GestionEvent.Success("Contraseña actualizada correctamente"))
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(GestionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun toggleEstadoUsuario(id: Long, nuevoEstado: Boolean) {
        viewModelScope.launch {
            when (val result = repository.cambiarEstadoUsuario(id, nuevoEstado)) {
                is Resource.Success -> {
                    val statusText = if (result.data.activo) "activado" else "desactivado"
                    _eventFlow.emit(GestionEvent.Success("Usuario ${result.data.username} $statusText"))
                    if (selectedUsuario.value?.id == id) selectedUsuario.value = result.data
                    cargarUsuarios()
                }
                is Resource.Error -> _eventFlow.emit(GestionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun verificarPartosTelegram(forzarReenvioHoy: Boolean = true) {
        viewModelScope.launch {
            _alertaState.value = Resource.Loading
            val result = repository.verificarPartosTelegram(forzarReenvioHoy)
            _alertaState.value = result
            if (result is Resource.Success) {
                _eventFlow.emit(GestionEvent.Success("Alertas verificadas. Enviadas: ${result.data.alertasEnviadasExitosamente}"))
            } else if (result is Resource.Error) {
                _eventFlow.emit(GestionEvent.Error(result.message))
            }
        }
    }
}
