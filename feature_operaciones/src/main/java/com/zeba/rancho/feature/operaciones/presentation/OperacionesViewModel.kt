package com.zeba.rancho.feature.operaciones.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeba.rancho.core.model.EstadoBovino
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.model.Sexo
import com.zeba.rancho.core.util.Validators
import com.zeba.rancho.feature.operaciones.data.BovinoCreateRequest
import com.zeba.rancho.feature.operaciones.data.BovinoHembraCreateRequest
import com.zeba.rancho.feature.operaciones.data.BovinoMachoCreateRequest
import com.zeba.rancho.feature.operaciones.data.BovinoResponse
import com.zeba.rancho.feature.operaciones.data.BovinoUpdateRequest
import com.zeba.rancho.feature.operaciones.data.ClimaResponse
import com.zeba.rancho.feature.operaciones.data.DiagnosticoAgroResponse
import com.zeba.rancho.feature.operaciones.data.EstadoCultivo
import com.zeba.rancho.feature.operaciones.data.GeoUbicacionResponse
import com.zeba.rancho.feature.operaciones.data.LoteSiembraRequest
import com.zeba.rancho.feature.operaciones.data.LoteSiembraResponse
import com.zeba.rancho.feature.operaciones.data.MontaRequest
import com.zeba.rancho.feature.operaciones.data.OperacionesRepository
import com.zeba.rancho.feature.operaciones.data.PartoRequest
import com.zeba.rancho.feature.operaciones.data.RanchoConfigRequest
import com.zeba.rancho.feature.operaciones.data.RanchoConfigResponse
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface OperacionEvent {
    data class Success(val message: String) : OperacionEvent
    data class Error(val message: String) : OperacionEvent
}

class OperacionesViewModel(
    private val repository: OperacionesRepository
) : ViewModel() {

    private val _bovinosState = MutableStateFlow<Resource<List<BovinoResponse>>>(Resource.Loading)
    val bovinosState: StateFlow<Resource<List<BovinoResponse>>> = _bovinosState.asStateFlow()

    // Inventario completo sin filtros para KPIs del Dashboard y selectores transversales
    private val _hatoGlobalState = MutableStateFlow<Resource<List<BovinoResponse>>>(Resource.Loading)
    val hatoGlobalState: StateFlow<Resource<List<BovinoResponse>>> = _hatoGlobalState.asStateFlow()

    private val _proximosPartosState = MutableStateFlow<Resource<List<BovinoResponse>>>(Resource.Loading)
    val proximosPartosState: StateFlow<Resource<List<BovinoResponse>>> = _proximosPartosState.asStateFlow()

    private val _lotesState = MutableStateFlow<Resource<List<LoteSiembraResponse>>>(Resource.Loading)
    val lotesState: StateFlow<Resource<List<LoteSiembraResponse>>> = _lotesState.asStateFlow()

    private val _climaState = MutableStateFlow<Resource<ClimaResponse>>(Resource.Loading)
    val climaState: StateFlow<Resource<ClimaResponse>> = _climaState.asStateFlow()

    private val _ranchoState = MutableStateFlow<Resource<RanchoConfigResponse>>(Resource.Loading)
    val ranchoState: StateFlow<Resource<RanchoConfigResponse>> = _ranchoState.asStateFlow()

    private val _diagnosticoAgroState = MutableStateFlow<Resource<DiagnosticoAgroResponse>?>(null)
    val diagnosticoAgroState: StateFlow<Resource<DiagnosticoAgroResponse>?> = _diagnosticoAgroState.asStateFlow()

    private val _geoSearchState = MutableStateFlow<Resource<List<GeoUbicacionResponse>>?>(null)
    val geoSearchState: StateFlow<Resource<List<GeoUbicacionResponse>>?> = _geoSearchState.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _eventFlow = MutableSharedFlow<OperacionEvent>()
    val eventFlow: SharedFlow<OperacionEvent> = _eventFlow.asSharedFlow()

    // Filtros de UI
    val searchQuery = MutableStateFlow("")
    val filtroEstadoBovino = MutableStateFlow<EstadoBovino?>(null)
    val filtroSexoBovino = MutableStateFlow<Sexo?>(null)
    val filtroEstadoCultivo = MutableStateFlow<EstadoCultivo?>(null)
    val proximosPartosDias = MutableStateFlow(7)

    // Bovino y Lote seleccionado para hojas inferiores (refrescados con GET /{id})
    val selectedBovino = MutableStateFlow<BovinoResponse?>(null)
    val selectedLote = MutableStateFlow<LoteSiembraResponse?>(null)

    private var lastLat: Double? = null
    private var lastLon: Double? = null
    private var activeSyncCalls = 0

    init {
        refreshAll(includeClima = false)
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

    fun refreshAll(includeClima: Boolean = true) {
        cargarRancho()
        cargarBovinos()
        if (filtroSexoBovino.value != null || filtroEstadoBovino.value != null) {
            cargarHatoGlobal()
        }
        cargarProximosPartos()
        cargarLotes()
        if (includeClima) {
            cargarClima(lastLat, lastLon)
        }
    }

    fun cargarRancho() {
        trackSync {
            _ranchoState.value = repository.obtenerRancho()
        }
    }

    fun actualizarRancho(request: RanchoConfigRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.actualizarRancho(request)) {
                is Resource.Success -> {
                    _ranchoState.value = result
                    cargarLotes()
                    _eventFlow.emit(OperacionEvent.Success("Datos de ${result.data.nombreRancho} guardados en el servidor"))
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(OperacionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun cargarDiagnosticoAgro(loteId: Long) {
        viewModelScope.launch {
            _diagnosticoAgroState.value = Resource.Loading
            _diagnosticoAgroState.value = repository.obtenerDiagnosticoAgro(loteId)
        }
    }

    fun limpiarDiagnosticoAgro() {
        _diagnosticoAgroState.value = null
    }

    fun buscarUbicacion(query: String) {
        val clean = query.trim()
        if (clean.length < 2) {
            _geoSearchState.value = null
            return
        }
        viewModelScope.launch {
            _geoSearchState.value = Resource.Loading
            _geoSearchState.value = repository.buscarUbicacion(clean, limite = 5)
        }
    }

    fun limpiarBusquedaGeo() {
        _geoSearchState.value = null
    }

    fun reverseGeocode(lat: Double, lon: Double, onResult: (GeoUbicacionResponse?) -> Unit) {
        viewModelScope.launch {
            when (val res = repository.reverseGeocode(lat, lon)) {
                is Resource.Success -> onResult(res.data)
                is Resource.Error -> {
                    _eventFlow.emit(OperacionEvent.Error(res.message))
                    onResult(null)
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun cargarHatoGlobal() {
        trackSync {
            val result = repository.listarBovinos(estado = null, sexo = null)
            _hatoGlobalState.value = result
        }
    }

    fun cargarBovinos() {
        trackSync {
            _bovinosState.value = Resource.Loading
            val estado = filtroEstadoBovino.value
            val sexo = filtroSexoBovino.value
            val result = when (sexo) {
                Sexo.HEMBRA -> repository.listarHembras(estado = estado)
                Sexo.MACHO -> repository.listarMachos(estado = estado)
                null -> repository.listarBovinos(estado = estado, sexo = null)
            }
            _bovinosState.value = result
            if (sexo == null && estado == null) {
                _hatoGlobalState.value = result
            }
        }
    }

    private fun refreshBovinosAndGlobal() {
        cargarBovinos()
        if (filtroSexoBovino.value != null || filtroEstadoBovino.value != null) {
            cargarHatoGlobal()
        }
    }

    fun refrescarBovinoDetalle(id: Long) {
        viewModelScope.launch {
            when (val res = repository.obtenerBovinoPorId(id)) {
                is Resource.Success -> selectedBovino.value = res.data
                is Resource.Error -> _eventFlow.emit(OperacionEvent.Error(res.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun cargarProximosPartos(dias: Int = proximosPartosDias.value) {
        proximosPartosDias.value = dias
        trackSync {
            _proximosPartosState.value = Resource.Loading
            _proximosPartosState.value = repository.listarProximosPartos(dias)
        }
    }

    fun setProximosPartosDias(dias: Int) {
        cargarProximosPartos(dias)
    }

    fun cargarLotes() {
        trackSync {
            _lotesState.value = Resource.Loading
            _lotesState.value = repository.listarLotes(estado = filtroEstadoCultivo.value)
        }
    }

    fun refrescarLoteDetalle(id: Long) {
        viewModelScope.launch {
            when (val res = repository.obtenerLotePorId(id)) {
                is Resource.Success -> selectedLote.value = res.data
                is Resource.Error -> _eventFlow.emit(OperacionEvent.Error(res.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun cargarClima(lat: Double? = lastLat, lon: Double? = lastLon) {
        lastLat = lat
        lastLon = lon
        trackSync {
            _climaState.value = Resource.Loading
            _climaState.value = repository.consultarClimaActual(lat, lon)
        }
    }

    fun setFiltroEstadoBovino(estado: EstadoBovino?) {
        filtroEstadoBovino.value = estado
        cargarBovinos()
    }

    fun setFiltroSexoBovino(sexo: Sexo?) {
        filtroSexoBovino.value = sexo
        val currentEstado = filtroEstadoBovino.value
        if (sexo != null && currentEstado != null && currentEstado !in Validators.allowedEstadosFor(sexo)) {
            filtroEstadoBovino.value = null
        }
        cargarBovinos()
    }

    fun setFiltroEstadoCultivo(estado: EstadoCultivo?) {
        filtroEstadoCultivo.value = estado
        cargarLotes()
    }

    fun crearBovino(request: BovinoCreateRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.crearBovino(request)) {
                is Resource.Success -> {
                    _eventFlow.emit(OperacionEvent.Success("Bovino ${result.data.areteCodigo} registrado exitosamente"))
                    refreshBovinosAndGlobal()
                    if (request.estado == EstadoBovino.CARGADA) cargarProximosPartos()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(OperacionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun crearHembra(request: BovinoHembraCreateRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.crearHembra(request)) {
                is Resource.Success -> {
                    _eventFlow.emit(OperacionEvent.Success("Hembra ${result.data.areteCodigo} registrada exitosamente"))
                    refreshBovinosAndGlobal()
                    if (request.estado == EstadoBovino.CARGADA) cargarProximosPartos()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(OperacionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun crearMacho(request: BovinoMachoCreateRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.crearMacho(request)) {
                is Resource.Success -> {
                    _eventFlow.emit(OperacionEvent.Success("Macho ${result.data.areteCodigo} registrado exitosamente"))
                    refreshBovinosAndGlobal()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(OperacionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun actualizarBovino(id: Long, request: BovinoUpdateRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.actualizarBovino(id, request)) {
                is Resource.Success -> {
                    _eventFlow.emit(OperacionEvent.Success("Bovino ${result.data.areteCodigo} actualizado"))
                    selectedBovino.value = result.data
                    refreshBovinosAndGlobal()
                    cargarProximosPartos()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(OperacionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun registrarMonta(id: Long, request: MontaRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.registrarMonta(id, request)) {
                is Resource.Success -> {
                    _eventFlow.emit(
                        OperacionEvent.Success(
                            "Monta registrada para ${result.data.areteCodigo}. Parto estimado: ${result.data.fechaEstimadaParto ?: "+283 días"}"
                        )
                    )
                    if (selectedBovino.value?.id == id) selectedBovino.value = result.data
                    refreshBovinosAndGlobal()
                    cargarProximosPartos()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(OperacionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun registrarParto(id: Long, request: PartoRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.registrarParto(id, request)) {
                is Resource.Success -> {
                    val criaMsg = if (request.areteCria != null) " Cría ${request.areteCria} dada de alta." else ""
                    _eventFlow.emit(OperacionEvent.Success("Parto reportado con éxito.$criaMsg"))
                    if (selectedBovino.value?.id == id) selectedBovino.value = result.data
                    refreshBovinosAndGlobal()
                    cargarProximosPartos()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(OperacionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun eliminarBovino(id: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.eliminarBovino(id)) {
                is Resource.Success -> {
                    _eventFlow.emit(OperacionEvent.Success("Bovino eliminado correctamente"))
                    selectedBovino.value = null
                    refreshBovinosAndGlobal()
                    cargarProximosPartos()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(OperacionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun crearLote(request: LoteSiembraRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.crearLote(request)) {
                is Resource.Success -> {
                    _eventFlow.emit(OperacionEvent.Success("Lote ${result.data.codigoLote} registrado"))
                    cargarLotes()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(OperacionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun actualizarLote(id: Long, request: LoteSiembraRequest, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.actualizarLote(id, request)) {
                is Resource.Success -> {
                    _eventFlow.emit(OperacionEvent.Success("Lote ${result.data.codigoLote} actualizado"))
                    selectedLote.value = result.data
                    cargarLotes()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(OperacionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }

    fun eliminarLote(id: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.eliminarLote(id)) {
                is Resource.Success -> {
                    _eventFlow.emit(OperacionEvent.Success("Lote eliminado"))
                    selectedLote.value = null
                    cargarLotes()
                    onDone()
                }
                is Resource.Error -> _eventFlow.emit(OperacionEvent.Error(result.message))
                Resource.Loading -> Unit
            }
        }
    }
}
