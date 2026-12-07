package com.zeba.rancho.feature.operaciones.presentation.lotes

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zeba.rancho.core.location.DeviceLocationProvider
import com.zeba.rancho.core.location.DeviceLocationResult
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.ui.components.ConfirmDeleteDialog
import com.zeba.rancho.core.ui.components.DateField
import com.zeba.rancho.core.ui.components.DropdownField
import com.zeba.rancho.core.ui.components.ErrorState
import com.zeba.rancho.core.ui.components.FilterChipRow
import com.zeba.rancho.core.ui.components.FormSheet
import com.zeba.rancho.core.ui.components.KeyValueRow
import com.zeba.rancho.core.ui.components.RanchEmptyState
import com.zeba.rancho.core.ui.components.RanchoButton
import com.zeba.rancho.core.ui.components.RanchoCard
import com.zeba.rancho.core.ui.components.RanchoOutlinedButton
import com.zeba.rancho.core.ui.components.RanchoProgressBar
import com.zeba.rancho.core.ui.components.RanchoTextField
import com.zeba.rancho.core.ui.components.SearchField
import com.zeba.rancho.core.ui.theme.RanchGreen
import com.zeba.rancho.core.ui.theme.RanchRed
import com.zeba.rancho.core.ui.theme.RanchoTheme
import com.zeba.rancho.core.util.Formatters
import com.zeba.rancho.core.util.Validators
import com.zeba.rancho.feature.operaciones.data.DiagnosticoAgroResponse
import com.zeba.rancho.feature.operaciones.data.EstadoCultivo
import com.zeba.rancho.feature.operaciones.data.LoteSiembraRequest
import com.zeba.rancho.feature.operaciones.data.LoteSiembraResponse
import com.zeba.rancho.feature.operaciones.presentation.OperacionesViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.util.Locale

@Composable
fun LotesScreen(
    viewModel: OperacionesViewModel,
    isOwner: Boolean,
    showSearchBar: Boolean = false,
    openCreateTrigger: Int = 0,
    deviceLocationProvider: DeviceLocationProvider? = null,
    onOpenMap: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val lotesState by viewModel.lotesState.collectAsState()
    val loteDetalle by viewModel.selectedLote.collectAsState()
    val diagnosticoAgroState by viewModel.diagnosticoAgroState.collectAsState()
    val estadoFilter by viewModel.filtroEstadoCultivo.collectAsState()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var loteParaEditar by remember { mutableStateOf<LoteSiembraResponse?>(null) }
    var showFormNuevo by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(openCreateTrigger) {
        if (openCreateTrigger > 0 && isOwner) {
            showFormNuevo = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (isOwner) {
                FloatingActionButton(
                    onClick = { showFormNuevo = true },
                    containerColor = RanchRed,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Nuevo Lote")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                AnimatedVisibility(visible = showSearchBar) {
                    Column {
                        SearchField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = "Buscar por código, nombre o cultivo..."
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
                FilterChipRow(
                    items = EstadoCultivo.values().toList(),
                    selectedItem = estadoFilter,
                    onSelect = { viewModel.setFiltroEstadoCultivo(it) },
                    label = { it.displayName }
                )
                Spacer(Modifier.height(6.dp))
                RanchoOutlinedButton(
                    text = "Ver mapa satelital y perímetro del rancho",
                    onClick = onOpenMap,
                    icon = Icons.Default.Map,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            when (val state = lotesState) {
                is Resource.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is Resource.Error -> {
                    ErrorState(message = state.message, onRetry = { viewModel.cargarLotes() })
                }
                is Resource.Success -> {
                    val filtered = state.data.filter { l ->
                        searchQuery.isBlank() ||
                            l.codigoLote.contains(searchQuery, ignoreCase = true) ||
                            l.nombre.contains(searchQuery, ignoreCase = true) ||
                            l.tipoCultivo.contains(searchQuery, ignoreCase = true)
                    }
                    if (filtered.isEmpty()) {
                        RanchEmptyState(
                            icon = Icons.Default.Agriculture,
                            title = "No hay parcelas registradas",
                            subtitle = if (isOwner) {
                                "Registra tus lotes agrícolas para monitorear cosechas e inversiones."
                            } else {
                                "No hay parcelas registradas en este momento."
                            },
                            actionLabel = if (isOwner) "Nuevo lote" else null,
                            onAction = if (isOwner) { { showFormNuevo = true } } else null
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.id }) { lote ->
                                LoteCardItem(
                                    lote = lote,
                                    isOwner = isOwner,
                                    onClick = {
                                        viewModel.selectedLote.value = lote
                                        viewModel.refrescarLoteDetalle(lote.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    loteDetalle?.let { lote ->
        LoteDetailSheet(
            lote = lote,
            isOwner = isOwner,
            diagnosticoAgroState = diagnosticoAgroState,
            onLoadDiagnosticoAgro = { viewModel.cargarDiagnosticoAgro(lote.id) },
            onDismiss = {
                viewModel.selectedLote.value = null
                viewModel.limpiarDiagnosticoAgro()
            },
            onEditar = {
                viewModel.selectedLote.value = null
                viewModel.limpiarDiagnosticoAgro()
                loteParaEditar = lote
            },
            onEliminar = {
                viewModel.eliminarLote(lote.id) {
                    viewModel.selectedLote.value = null
                    viewModel.limpiarDiagnosticoAgro()
                }
            }
        )
    }

    if (showFormNuevo) {
        LoteFormSheet(
            deviceLocationProvider = deviceLocationProvider,
            onDismiss = { showFormNuevo = false },
            onSubmit = { req ->
                viewModel.crearLote(req) { showFormNuevo = false }
            }
        )
    }

    loteParaEditar?.let { lote ->
        LoteFormSheet(
            initialLote = lote,
            deviceLocationProvider = deviceLocationProvider,
            onDismiss = { loteParaEditar = null },
            onSubmit = { req ->
                viewModel.actualizarLote(lote.id, req) { loteParaEditar = null }
            }
        )
    }
}

@Composable
fun LoteCardItem(
    lote: LoteSiembraResponse,
    isOwner: Boolean,
    onClick: () -> Unit
) {
    RanchoCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lote.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${lote.codigoLote} • ${lote.tipoCultivo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            CultivoBadge(estado = lote.estado)
        }

        Spacer(Modifier.height(12.dp))

        if (lote.estado != EstadoCultivo.COSECHADO && lote.estado != EstadoCultivo.SINIESTRADO) {
            val dias = lote.diasRestantesCosecha
            val progress = dias?.let { ((150 - it).coerceIn(0L, 150L) / 150f) } ?: 0.5f

            RanchoProgressBar(progress = progress, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Cosecha: ${Formatters.shortDate(lote.fechaEstimadaCosecha)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    dias?.let { if (it >= 0) "Faltan $it días" else "Cosecha vencida" } ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${lote.hectareas} Hectáreas",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (isOwner) {
                Text(
                    "Inversión: ${Formatters.currency(lote.inversionTotal)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        if (lote.latitud != null && lote.longitud != null) {
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "GPS: ${String.format(Locale.US, "%.5f", lote.latitud)}, ${String.format(Locale.US, "%.5f", lote.longitud)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (lote.dentroDelRancho != null) {
                    val inRanch = lote.dentroDelRancho
                    val bg = if (inRanch) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                    val fg = if (inRanch) Color(0xFF166534) else Color(0xFFB45309)
                    val distText = lote.distanciaAlCentroKm?.let { " • ${String.format(Locale.US, "%.1f", it)} km" } ?: ""
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(bg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = (if (inRanch) "Dentro del rancho" else "Fuera de límites") + distText,
                            style = MaterialTheme.typography.labelSmall,
                            color = fg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CultivoBadge(estado: EstadoCultivo) {
    val (bg, fg) = when (estado) {
        EstadoCultivo.PREPARACION -> Color(0xFFF1F5F9) to Color(0xFF475569)
        EstadoCultivo.SEMBRADO -> Color(0xFFEFF6FF) to Color(0xFF2563EB)
        EstadoCultivo.EN_CRECIMIENTO -> Color(0xFFECFDF5) to Color(0xFF059669)
        EstadoCultivo.COSECHADO -> Color(0xFFFEF3C7) to Color(0xFFD97706)
        EstadoCultivo.SINIESTRADO -> Color(0xFFFEE2E2) to Color(0xFFDC2626)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = estado.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LoteDetailSheet(
    lote: LoteSiembraResponse,
    isOwner: Boolean,
    diagnosticoAgroState: Resource<DiagnosticoAgroResponse>? = null,
    onLoadDiagnosticoAgro: () -> Unit = {},
    onDismiss: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    var showConfirmDelete by remember { mutableStateOf(false) }
    var copiedCoords by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(lote.id, lote.latitud, lote.longitud) {
        if (lote.latitud != null && lote.longitud != null) {
            onLoadDiagnosticoAgro()
        }
    }

    LaunchedEffect(copiedCoords) {
        if (copiedCoords) {
            delay(2_000)
            copiedCoords = false
        }
    }

    FormSheet(
        title = lote.nombre,
        subtitle = "Código: ${lote.codigoLote}",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RanchoCard(modifier = Modifier.fillMaxWidth()) {
                KeyValueRow(label = "Tipo de Cultivo", value = lote.tipoCultivo)
                Spacer(Modifier.height(8.dp))
                KeyValueRow(label = "Superficie", value = "${lote.hectareas} ha")
                Spacer(Modifier.height(8.dp))
                KeyValueRow(label = "Fecha de Siembra", value = Formatters.shortDate(lote.fechaSiembra))
                Spacer(Modifier.height(8.dp))
                KeyValueRow(label = "Fecha Estimada Cosecha", value = Formatters.shortDate(lote.fechaEstimadaCosecha))

                if (isOwner) {
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = RanchoTheme.extras.outlineSoft)
                    Spacer(Modifier.height(8.dp))
                    KeyValueRow(label = "Inversión Total", value = Formatters.currency(lote.inversionTotal))
                    Spacer(Modifier.height(8.dp))
                    KeyValueRow(
                        label = "Costo por Hectárea",
                        value = lote.inversionPorHectarea?.let { Formatters.currency(it) } ?: "—"
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            RanchoCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Ubicación GPS de la parcela",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (lote.latitud != null && lote.longitud != null) {
                    val latText = String.format(Locale.US, "%.6f", lote.latitud)
                    val lonText = String.format(Locale.US, "%.6f", lote.longitud)
                    KeyValueRow(label = "Latitud", value = latText)
                    Spacer(Modifier.height(6.dp))
                    KeyValueRow(label = "Longitud", value = lonText)
                    if (lote.dentroDelRancho != null) {
                        Spacer(Modifier.height(6.dp))
                        KeyValueRow(
                            label = "Geocerca del rancho",
                            value = if (lote.dentroDelRancho) "Dentro del perímetro" else "Fuera de límites"
                        )
                    }
                    if (lote.distanciaAlCentroKm != null) {
                        Spacer(Modifier.height(6.dp))
                        KeyValueRow(
                            label = "Distancia al centro",
                            value = "${String.format(Locale.US, "%.2f", lote.distanciaAlCentroKm)} km"
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RanchoOutlinedButton(
                            text = "Ver en mapa",
                            onClick = {
                                val geoUri = Uri.parse(
                                    "geo:$latText,$lonText?q=$latText,$lonText(${Uri.encode(lote.nombre)})"
                                )
                                val openedGeo = runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
                                }.isSuccess
                                if (!openedGeo) {
                                    val webUri = Uri.parse(
                                        "https://www.google.com/maps/search/?api=1&query=$latText,$lonText"
                                    )
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                                    }
                                }
                            },
                            icon = Icons.Default.Map,
                            modifier = Modifier.weight(1f)
                        )
                        RanchoOutlinedButton(
                            text = if (copiedCoords) "Copiado" else "Copiar",
                            onClick = {
                                clipboardManager.setText(AnnotatedString("$latText, $lonText"))
                                copiedCoords = true
                            },
                            icon = Icons.Default.ContentCopy,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Text(
                        text = "Sin coordenadas GPS registradas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isOwner) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Edita este lote para capturar las coordenadas desde tu dispositivo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (lote.latitud != null && lote.longitud != null) {
                Spacer(Modifier.height(14.dp))
                DiagnosticoAgroCard(
                    state = diagnosticoAgroState,
                    onRefresh = onLoadDiagnosticoAgro
                )
            }

            if (!lote.observaciones.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                RanchoCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Observaciones agronómicas", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Text(lote.observaciones, style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (isOwner) {
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RanchoOutlinedButton(
                        text = "Editar",
                        onClick = onEditar,
                        icon = Icons.Default.Edit,
                        modifier = Modifier.weight(1f)
                    )
                    RanchoOutlinedButton(
                        text = "Eliminar",
                        onClick = { showConfirmDelete = true },
                        icon = Icons.Default.Delete,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showConfirmDelete) {
        ConfirmDeleteDialog(
            title = "Eliminar lote",
            message = "¿Seguro que deseas eliminar la parcela ${lote.codigoLote}?",
            onConfirm = {
                showConfirmDelete = false
                onEliminar()
            },
            onDismiss = { showConfirmDelete = false }
        )
    }
}

@Composable
private fun DiagnosticoAgroCard(
    state: Resource<DiagnosticoAgroResponse>?,
    onRefresh: () -> Unit
) {
    RanchoCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Salud del Suelo y Riego (Open-Meteo Agro)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRefresh) {
                Text("Actualizar", style = MaterialTheme.typography.labelSmall)
            }
        }

        when (state) {
            null, is Resource.Loading -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Consultando humedad de suelo y evapotranspiración...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is Resource.Error -> {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            is Resource.Success -> {
                val d = state.data
                val (bg, fg, label) = when (d.estadoSemaforo) {
                    "RIEGO_RECOMENDADO" -> Triple(Color(0xFFFFEDD5), Color(0xFFC2410C), "Riego recomendado")
                    "POSPONER_RIEGO_LLUVIA" -> Triple(Color(0xFFDBEAFE), Color(0xFF1D4ED8), "Posponer riego por lluvia")
                    "ALERTA_HELADA" -> Triple(Color(0xFFFEE2E2), Color(0xFFB91C1C), "Alerta de helada")
                    else -> Triple(Color(0xFFDCFCE7), RanchGreen, "Humedad óptima")
                }

                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(bg)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = fg,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = d.recomendacionAgronomica,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = RanchoTheme.extras.outlineSoft)
                Spacer(Modifier.height(8.dp))

                d.humedadSueloPorcentaje?.let {
                    KeyValueRow(label = "Humedad de suelo (0-7 cm)", value = "${String.format(Locale.US, "%.1f", it)}%")
                    Spacer(Modifier.height(4.dp))
                }
                d.temperaturaSueloC?.let {
                    KeyValueRow(label = "Temperatura del suelo", value = "${String.format(Locale.US, "%.1f", it)} °C")
                    Spacer(Modifier.height(4.dp))
                }
                d.evapotranspiracionMmDia?.let {
                    KeyValueRow(label = "Evapotranspiración ET0", value = "${String.format(Locale.US, "%.2f", it)} mm/día")
                    Spacer(Modifier.height(4.dp))
                }
                d.probabilidadLluviaPorcentaje?.let {
                    KeyValueRow(label = "Probabilidad lluvia (24h)", value = "$it%")
                    Spacer(Modifier.height(4.dp))
                }
                d.lluviaEsperada3DiasMm?.let {
                    KeyValueRow(label = "Lluvia acumulada (3 días)", value = "${String.format(Locale.US, "%.1f", it)} mm")
                    Spacer(Modifier.height(4.dp))
                }
                if (d.temperaturaMinC != null && d.temperaturaMaxC != null) {
                    KeyValueRow(
                        label = "Rango térmico hoy",
                        value = "${String.format(Locale.US, "%.1f", d.temperaturaMinC)}°C / ${String.format(Locale.US, "%.1f", d.temperaturaMaxC)}°C"
                    )
                }
                d.indiceUvMax?.let {
                    Spacer(Modifier.height(4.dp))
                    KeyValueRow(label = "Índice UV máximo", value = String.format(Locale.US, "%.1f", it))
                }
            }
        }
    }
}

@Composable
fun LoteFormSheet(
    initialLote: LoteSiembraResponse? = null,
    deviceLocationProvider: DeviceLocationProvider? = null,
    onDismiss: () -> Unit,
    onSubmit: (LoteSiembraRequest) -> Unit
) {
    val isEditing = initialLote != null
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locationProvider = deviceLocationProvider ?: remember(context) { DeviceLocationProvider(context) }

    var codigoLote by rememberSaveable(initialLote?.id) { mutableStateOf(initialLote?.codigoLote ?: "") }
    var nombre by rememberSaveable(initialLote?.id) { mutableStateOf(initialLote?.nombre ?: "") }
    var tipoCultivo by rememberSaveable(initialLote?.id) { mutableStateOf(initialLote?.tipoCultivo ?: "") }
    var hectareas by rememberSaveable(initialLote?.id) { mutableStateOf(initialLote?.hectareas?.toString() ?: "") }
    var inversionTotal by rememberSaveable(initialLote?.id) { mutableStateOf(initialLote?.inversionTotal?.toString() ?: "") }
    var fechaSiembra by rememberSaveable(initialLote?.id) { mutableStateOf(initialLote?.fechaSiembra ?: LocalDate.now().toString()) }
    var fechaEstimadaCosecha by rememberSaveable(initialLote?.id) {
        mutableStateOf(initialLote?.fechaEstimadaCosecha ?: LocalDate.now().plusMonths(4).toString())
    }
    var estado by rememberSaveable(initialLote?.id) { mutableStateOf(initialLote?.estado ?: EstadoCultivo.SEMBRADO) }
    var latitud by rememberSaveable(initialLote?.id) {
        mutableStateOf(initialLote?.latitud?.let { String.format(Locale.US, "%.6f", it) } ?: "")
    }
    var longitud by rememberSaveable(initialLote?.id) {
        mutableStateOf(initialLote?.longitud?.let { String.format(Locale.US, "%.6f", it) } ?: "")
    }
    var gpsCaptureInfo by rememberSaveable(initialLote?.id) { mutableStateOf<String?>(null) }
    var isCapturingGps by rememberSaveable(initialLote?.id) { mutableStateOf(false) }
    var hasAutoCaptured by rememberSaveable(initialLote?.id) { mutableStateOf(false) }
    var observaciones by rememberSaveable(initialLote?.id) { mutableStateOf(initialLote?.observaciones ?: "") }
    var attemptedSubmit by rememberSaveable(initialLote?.id) { mutableStateOf(false) }

    fun capturarUbicacionGps() {
        if (isCapturingGps) return
        scope.launch {
            isCapturingGps = true
            gpsCaptureInfo = "Obteniendo coordenadas GPS..."
            try {
                when (val res = locationProvider.getCurrentLocation()) {
                    is DeviceLocationResult.Success -> {
                        latitud = String.format(Locale.US, "%.6f", res.latitude)
                        longitud = String.format(Locale.US, "%.6f", res.longitude)
                        gpsCaptureInfo = "Capturado: ${res.sourceLabel}"
                    }
                    DeviceLocationResult.PermissionDenied -> {
                        gpsCaptureInfo = "Sin permiso de ubicación. Concede permiso GPS o ingrésalas manualmente."
                    }
                    DeviceLocationResult.Unavailable -> {
                        gpsCaptureInfo = "No se pudo obtener señal GPS ni de red. Puedes ingresarlas manualmente."
                    }
                }
            } finally {
                isCapturingGps = false
            }
        }
    }

    LaunchedEffect(initialLote?.id) {
        if (!isEditing && !hasAutoCaptured && latitud.isBlank() && longitud.isBlank()) {
            hasAutoCaptured = true
            capturarUbicacionGps()
        }
    }

    val codigoError = when {
        codigoLote.isBlank() -> if (attemptedSubmit) "El código del lote es obligatorio" else null
        codigoLote.trim().length > 40 -> "Máximo 40 caracteres"
        else -> null
    }
    val nombreError = when {
        nombre.isBlank() -> if (attemptedSubmit) "El nombre del lote es obligatorio" else null
        nombre.trim().length > 100 -> "Máximo 100 caracteres"
        else -> null
    }
    val cultivoError = when {
        tipoCultivo.isBlank() -> if (attemptedSubmit) "El tipo de cultivo es obligatorio" else null
        tipoCultivo.trim().length > 80 -> "Máximo 80 caracteres"
        else -> null
    }
    val hectareasError = Validators.validateDecimal(
        hectareas,
        maxIntegerDigits = 8,
        maxFractionDigits = 2,
        required = attemptedSubmit,
        allowZero = false
    )
    val inversionError = Validators.validateDecimal(
        inversionTotal,
        maxIntegerDigits = 13,
        maxFractionDigits = 2,
        required = attemptedSubmit,
        allowZero = true
    )
    val siembraDate = Formatters.parseDate(fechaSiembra)
    val cosechaDate = Formatters.parseDate(fechaEstimadaCosecha)
    val siembraError = if (siembraDate == null) "La fecha de siembra es obligatoria" else null
    val cosechaError = when {
        cosechaDate == null -> "La fecha estimada de cosecha es obligatoria"
        siembraDate != null && !cosechaDate.isAfter(siembraDate) -> "Debe ser posterior a la fecha de siembra"
        else -> null
    }
    val hasLat = latitud.isNotBlank()
    val hasLon = longitud.isNotBlank()
    val latError = when {
        hasLon && !hasLat -> "Captura también la latitud"
        else -> Validators.validateCoordinate(
            latitud,
            min = -90.0,
            max = 90.0,
            maxIntegerDigits = 2,
            maxFractionDigits = 6,
            required = false
        )
    }
    val lonError = when {
        hasLat && !hasLon -> "Captura también la longitud"
        else -> Validators.validateCoordinate(
            longitud,
            min = -180.0,
            max = 180.0,
            maxIntegerDigits = 3,
            maxFractionDigits = 6,
            required = false
        )
    }
    val obsError = if (observaciones.length > 500) "Máximo 500 caracteres (${observaciones.length}/500)" else null

    val formValid = codigoLote.isNotBlank() && nombre.isNotBlank() && tipoCultivo.isNotBlank() &&
        hectareas.isNotBlank() && inversionTotal.isNotBlank() &&
        codigoError == null && nombreError == null && cultivoError == null &&
        Validators.validateDecimal(hectareas, 8, 2, required = true, allowZero = false) == null &&
        Validators.validateDecimal(inversionTotal, 13, 2, required = true, allowZero = true) == null &&
        siembraError == null && cosechaError == null &&
        latError == null && lonError == null && obsError == null

    FormSheet(
        title = if (isEditing) "Editar Lote" else "Nuevo Lote Agrícola",
        subtitle = "Gestión de parcelas y fechas de siembra  •  * Campos obligatorios",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RanchoTextField(
                value = codigoLote,
                onValueChange = { codigoLote = it },
                label = "Código del Lote *",
                placeholder = "Ej. LOTE-NORTE-01",
                error = codigoError
            )

            Spacer(Modifier.height(12.dp))

            RanchoTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = "Nombre descriptivo de la parcela *",
                placeholder = "Ej. Parcela El Mirador",
                error = nombreError
            )

            Spacer(Modifier.height(12.dp))

            RanchoTextField(
                value = tipoCultivo,
                onValueChange = { tipoCultivo = it },
                label = "Tipo de Cultivo *",
                placeholder = "Ej. Maíz Forrajero, Alfalfa, Sorgo",
                error = cultivoError
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RanchoTextField(
                    value = hectareas,
                    onValueChange = { hectareas = it },
                    label = "Hectáreas *",
                    placeholder = "12.50",
                    error = hectareasError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                RanchoTextField(
                    value = inversionTotal,
                    onValueChange = { inversionTotal = it },
                    label = "Inversión ($) *",
                    placeholder = "85000",
                    error = inversionError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            DateField(
                label = "Fecha de Siembra *",
                value = fechaSiembra,
                onValueChange = { fechaSiembra = it },
                error = siembraError
            )

            Spacer(Modifier.height(12.dp))

            DateField(
                label = "Fecha Estimada de Cosecha *",
                value = fechaEstimadaCosecha,
                onValueChange = { fechaEstimadaCosecha = it },
                error = cosechaError
            )

            Spacer(Modifier.height(12.dp))

            DropdownField(
                label = "Estado del Cultivo *",
                options = EstadoCultivo.values().toList(),
                selected = estado,
                onSelected = { estado = it },
                optionLabel = { it.displayName }
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Ubicación GPS de la parcela",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RanchoOutlinedButton(
                    text = if (isCapturingGps) "Obteniendo GPS..." else "Capturar GPS actual",
                    onClick = { capturarUbicacionGps() },
                    icon = Icons.Default.MyLocation,
                    enabled = !isCapturingGps,
                    modifier = Modifier.weight(1f)
                )
                if (hasLat || hasLon) {
                    TextButton(
                        onClick = {
                            latitud = ""
                            longitud = ""
                            gpsCaptureInfo = null
                        },
                        enabled = !isCapturingGps
                    ) {
                        Text("Limpiar")
                    }
                }
            }
            if (!gpsCaptureInfo.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = gpsCaptureInfo!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RanchoTextField(
                    value = latitud,
                    onValueChange = { latitud = it },
                    label = "Latitud",
                    placeholder = "20.659700",
                    error = latError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier.weight(1f)
                )
                RanchoTextField(
                    value = longitud,
                    onValueChange = { longitud = it },
                    label = "Longitud",
                    placeholder = "-103.349600",
                    error = lonError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            RanchoTextField(
                value = observaciones,
                onValueChange = { observaciones = it },
                label = "Observaciones agronómicas",
                placeholder = "Riego por goteo, fertilizantes aplicados...",
                error = obsError,
                singleLine = false,
                maxLines = 3
            )

            Spacer(Modifier.height(24.dp))

            RanchoButton(
                text = if (isEditing) "Actualizar Parcela" else "Guardar Lote",
                onClick = {
                    attemptedSubmit = true
                    if (!formValid) return@RanchoButton
                    val parsedLat = if (hasLat && hasLon) {
                        BigDecimal(latitud.trim()).setScale(6, RoundingMode.HALF_UP).toDouble()
                    } else {
                        null
                    }
                    val parsedLon = if (hasLat && hasLon) {
                        BigDecimal(longitud.trim()).setScale(6, RoundingMode.HALF_UP).toDouble()
                    } else {
                        null
                    }
                    val req = LoteSiembraRequest(
                        codigoLote = codigoLote.trim(),
                        nombre = nombre.trim(),
                        tipoCultivo = tipoCultivo.trim(),
                        hectareas = hectareas.trim().toDoubleOrNull() ?: 0.0,
                        inversionTotal = inversionTotal.trim().toDoubleOrNull() ?: 0.0,
                        fechaSiembra = fechaSiembra,
                        fechaEstimadaCosecha = fechaEstimadaCosecha,
                        estado = estado,
                        observaciones = observaciones.trim().ifBlank { null },
                        latitud = parsedLat,
                        longitud = parsedLon
                    )
                    onSubmit(req)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
