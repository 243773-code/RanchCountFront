package com.zeba.rancho.feature.gestion.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Cabin
import androidx.compose.material.icons.filled.ChildFriendly
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zeba.rancho.core.model.EstadoBovino
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.model.Sexo
import com.zeba.rancho.core.prefs.RanchConfig
import com.zeba.rancho.core.ui.components.FormSheet
import com.zeba.rancho.core.ui.components.RanchKpiCard
import com.zeba.rancho.core.ui.components.RanchoButton
import com.zeba.rancho.core.ui.components.RanchoCard
import com.zeba.rancho.core.ui.components.RanchoOutlinedButton
import com.zeba.rancho.core.ui.components.RanchoTextField
import com.zeba.rancho.core.ui.theme.RanchGreen
import com.zeba.rancho.core.ui.theme.RanchRed
import com.zeba.rancho.core.ui.theme.RanchoTheme
import com.zeba.rancho.core.util.Formatters
import com.zeba.rancho.core.util.Validators
import com.zeba.rancho.feature.operaciones.data.EstadoCultivo
import com.zeba.rancho.feature.operaciones.presentation.OperacionesViewModel
import com.zeba.rancho.feature.operaciones.presentation.clima.ClimaCard

/**
 * Pantalla Principal "El Rancho" estilo RanchCount:
 * Tarjeta de identidad del rancho (editable por el propietario), clima compacto expandible,
 * resumen financiero (solo propietario) y rejilla 2x4 de KPIs reales calculados del backend.
 */
@Composable
fun OwnerDashboardScreen(
    isOwner: Boolean,
    ranchConfig: RanchConfig,
    onUpdateRanchConfig: (nombre: String, proposito: String, hectareasRancho: Double?, ubicacionTexto: String?, onDone: () -> Unit) -> Unit,
    gestionViewModel: GestionViewModel?,
    operacionesViewModel: OperacionesViewModel,
    gpsStatusLabel: String? = null,
    onRefreshClimaGps: () -> Unit = { operacionesViewModel.cargarClima() },
    onNavigateToGanado: () -> Unit,
    onNavigateToFinanzas: () -> Unit,
    onNavigateToLotes: () -> Unit,
    onNavigateToAlertas: () -> Unit,
    onNavigateToMapa: () -> Unit = {},
    onAutocompletarUbicacionGps: ((String) -> Unit) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val climaState by operacionesViewModel.climaState.collectAsState()
    val hatoGlobalState by operacionesViewModel.hatoGlobalState.collectAsState()
    val proximosPartosState by operacionesViewModel.proximosPartosState.collectAsState()
    val lotesState by operacionesViewModel.lotesState.collectAsState()
    val resumenState = gestionViewModel?.resumenState?.collectAsState()?.value

    var showEditRanchSheet by rememberSaveable { mutableStateOf(false) }

    val bovinos = (hatoGlobalState as? Resource.Success)?.data.orEmpty()
    val lotes = (lotesState as? Resource.Success)?.data.orEmpty()
    val proximosPartos = (proximosPartosState as? Resource.Success)?.data.orEmpty()

    val activos = remember(bovinos) { bovinos.filter { it.estado.isActivo } }
    val machos = remember(activos) { activos.count { it.sexo == Sexo.MACHO } }
    val hembras = remember(activos) { activos.count { it.sexo == Sexo.HEMBRA } }
    val cargadas = remember(activos) { activos.count { it.estado == EstadoBovino.CARGADA } }
    val lactando = remember(activos) { activos.count { it.estado == EstadoBovino.LACTANDO } }
    val pesoTotalKg = remember(activos) { activos.sumOf { it.pesoKg ?: 0.0 } }
    val hectareasTotales = remember(lotes) {
        lotes.filter { it.estado != EstadoCultivo.SINIESTRADO }.sumOf { it.hectareas }
    }
    val lotesActivos = remember(lotes) {
        lotes.count { it.estado != EstadoCultivo.COSECHADO && it.estado != EstadoCultivo.SINIESTRADO }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isWide) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        RanchIdentityCard(
                            isOwner = isOwner,
                            ranchConfig = ranchConfig,
                            hectareasTotales = hectareasTotales,
                            onEditClick = { showEditRanchSheet = true },
                            onOpenMapa = onNavigateToMapa,
                            modifier = Modifier.weight(1f)
                        )
                        ClimaCard(
                            climaState = climaState,
                            onRefresh = onRefreshClimaGps,
                            compact = true,
                            gpsStatusLabel = gpsStatusLabel,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                // 1. Tarjeta de Identidad del Rancho
                item {
                    RanchIdentityCard(
                        isOwner = isOwner,
                        ranchConfig = ranchConfig,
                        hectareasTotales = hectareasTotales,
                        onEditClick = { showEditRanchSheet = true },
                        onOpenMapa = onNavigateToMapa,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 2. Clima Compacto Expandible (Open-Meteo real con GPS del dispositivo)
                item {
                    ClimaCard(
                        climaState = climaState,
                        onRefresh = onRefreshClimaGps,
                        compact = true,
                        gpsStatusLabel = gpsStatusLabel
                    )
                }
            }

            // 3. Tarjeta de Finanzas (solo ROLE_OWNER)
            if (isOwner) {
                item {
                    val resumen = (resumenState as? Resource.Success)?.data

                    RanchoCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onNavigateToFinanzas,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(RanchGreen.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Assessment,
                                    contentDescription = null,
                                    tint = RanchGreen,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Finanzas del rancho",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (resumen != null) {
                                        "Balance neto: ${Formatters.currency(resumen.balanceNeto)} MXN"
                                    } else {
                                        "Balance neto: —"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if ((resumen?.balanceNeto ?: 0.0) >= 0.0) {
                                        RanchGreen
                                    } else {
                                        RanchRed
                                    },
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (resumen != null) {
                                    Text(
                                        text = "Ingresos ${Formatters.currencyCompact(resumen.totalIngresos)} • Egresos ${Formatters.currencyCompact(resumen.totalEgresos)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isWide) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RanchKpiCard(
                            label = "Machos",
                            value = machos.toString(),
                            icon = Icons.Default.Male,
                            iconTint = Color(0xFF0284C7),
                            iconBackground = Color(0xFFE0F2FE),
                            onClick = onNavigateToGanado,
                            modifier = Modifier.weight(1f)
                        )
                        RanchKpiCard(
                            label = "Hembras",
                            value = hembras.toString(),
                            icon = Icons.Default.Female,
                            iconTint = Color(0xFF9333EA),
                            iconBackground = Color(0xFFF3E8FF),
                            onClick = onNavigateToGanado,
                            modifier = Modifier.weight(1f)
                        )
                        RanchKpiCard(
                            label = "Vacas cargadas",
                            value = cargadas.toString(),
                            icon = Icons.Default.ChildFriendly,
                            iconTint = Color(0xFFD97706),
                            iconBackground = Color(0xFFFEF3C7),
                            onClick = onNavigateToGanado,
                            modifier = Modifier.weight(1f)
                        )
                        RanchKpiCard(
                            label = "Peso total hato",
                            value = "${"%.1f".format(pesoTotalKg)} kg",
                            icon = Icons.Default.Scale,
                            iconTint = Color(0xFFDC2626),
                            iconBackground = Color(0xFFFEE2E2),
                            onClick = onNavigateToGanado,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RanchKpiCard(
                            label = "En lactancia",
                            value = lactando.toString(),
                            icon = Icons.Default.WaterDrop,
                            iconTint = Color(0xFF0EA5E9),
                            iconBackground = Color(0xFFE0F2FE),
                            onClick = onNavigateToGanado,
                            modifier = Modifier.weight(1f)
                        )
                        RanchKpiCard(
                            label = "Próximos partos",
                            value = proximosPartos.size.toString(),
                            icon = Icons.Default.NotificationsActive,
                            iconTint = Color(0xFFEA580C),
                            iconBackground = Color(0xFFFFEDD5),
                            onClick = onNavigateToAlertas,
                            modifier = Modifier.weight(1f)
                        )
                        RanchKpiCard(
                            label = "Lotes activos",
                            value = lotesActivos.toString(),
                            icon = Icons.Default.Agriculture,
                            iconTint = RanchGreen,
                            iconBackground = Color(0xFFDCFCE7),
                            onClick = onNavigateToLotes,
                            modifier = Modifier.weight(1f)
                        )
                        RanchKpiCard(
                            label = "Animales activos",
                            value = activos.size.toString(),
                            icon = Icons.Default.Pets,
                            iconTint = Color(0xFF334155),
                            iconBackground = Color(0xFFF1F5F9),
                            onClick = onNavigateToGanado,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                // 4. Fila KPI 1: Machos | Hembras
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RanchKpiCard(
                            label = "Machos",
                            value = machos.toString(),
                            icon = Icons.Default.Male,
                            iconTint = Color(0xFF0284C7),
                            iconBackground = Color(0xFFE0F2FE),
                            onClick = onNavigateToGanado,
                            modifier = Modifier.weight(1f)
                        )
                        RanchKpiCard(
                            label = "Hembras",
                            value = hembras.toString(),
                            icon = Icons.Default.Female,
                            iconTint = Color(0xFF9333EA),
                            iconBackground = Color(0xFFF3E8FF),
                            onClick = onNavigateToGanado,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 5. Fila KPI 2: Cargadas | Peso total
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RanchKpiCard(
                            label = "Vacas cargadas",
                            value = cargadas.toString(),
                            icon = Icons.Default.ChildFriendly,
                            iconTint = Color(0xFFD97706),
                            iconBackground = Color(0xFFFEF3C7),
                            onClick = onNavigateToGanado,
                            modifier = Modifier.weight(1f)
                        )
                        RanchKpiCard(
                            label = "Peso total hato",
                            value = "${"%.1f".format(pesoTotalKg)} kg",
                            icon = Icons.Default.Scale,
                            iconTint = Color(0xFFDC2626),
                            iconBackground = Color(0xFFFEE2E2),
                            onClick = onNavigateToGanado,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 6. Fila KPI 3: Lactando | Próximos partos
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RanchKpiCard(
                            label = "En lactancia",
                            value = lactando.toString(),
                            icon = Icons.Default.WaterDrop,
                            iconTint = Color(0xFF0EA5E9),
                            iconBackground = Color(0xFFE0F2FE),
                            onClick = onNavigateToGanado,
                            modifier = Modifier.weight(1f)
                        )
                        RanchKpiCard(
                            label = "Próximos partos",
                            value = proximosPartos.size.toString(),
                            icon = Icons.Default.NotificationsActive,
                            iconTint = Color(0xFFEA580C),
                            iconBackground = Color(0xFFFFEDD5),
                            onClick = onNavigateToAlertas,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 7. Fila KPI 4: Lotes activos | Ganado activo
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RanchKpiCard(
                            label = "Lotes activos",
                            value = lotesActivos.toString(),
                            icon = Icons.Default.Agriculture,
                            iconTint = RanchGreen,
                            iconBackground = Color(0xFFDCFCE7),
                            onClick = onNavigateToLotes,
                            modifier = Modifier.weight(1f)
                        )
                        RanchKpiCard(
                            label = "Animales activos",
                            value = activos.size.toString(),
                            icon = Icons.Default.Pets,
                            iconTint = Color(0xFF334155),
                            iconBackground = Color(0xFFF1F5F9),
                            onClick = onNavigateToGanado,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showEditRanchSheet && isOwner) {
        EditarRanchoSheet(
            current = ranchConfig,
            onDismiss = { showEditRanchSheet = false },
            onAutocompletarUbicacion = onAutocompletarUbicacionGps,
            onSave = { nombre, proposito, hectareas, ubicacion ->
                onUpdateRanchConfig(nombre, proposito, hectareas, ubicacion) {
                    showEditRanchSheet = false
                }
            }
        )
    }
}

@Composable
private fun RanchIdentityCard(
    isOwner: Boolean,
    ranchConfig: RanchConfig,
    hectareasTotales: Double,
    onEditClick: () -> Unit,
    onOpenMapa: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    RanchoCard(
        modifier = modifier,
        onClick = if (isOwner) onEditClick else null,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(RanchRed.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Cabin,
                        contentDescription = null,
                        tint = RanchRed,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = ranchConfig.nombreRancho,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            if (isOwner) {
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar nombre del rancho",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = RanchoTheme.extras.outlineSoft)
        Spacer(Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Propósito: ",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = ranchConfig.proposito,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(2.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Superficie del rancho: ",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = ranchConfig.hectareasRancho?.let { "${"%.1f".format(it)} ha" }
                    ?: if (isOwner) "Sin configurar (toca para agregar)" else "No especificada",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(2.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Área sembrada (lotes): ",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${"%.1f".format(hectareasTotales)} ha",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!ranchConfig.ubicacionTexto.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Ubicación: ",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = ranchConfig.ubicacionTexto.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (ranchConfig.verticesPoligono >= 3 && ranchConfig.hectareasPoligono != null) {
            Spacer(Modifier.height(2.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Perímetro GPS: ",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${"%.2f".format(ranchConfig.hectareasPoligono)} ha (${ranchConfig.verticesPoligono} vértices)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RanchGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        RanchoOutlinedButton(
            text = if (ranchConfig.verticesPoligono >= 3) "Ver mapa satelital y perímetro" else "Trazar perímetro en mapa satelital",
            onClick = onOpenMapa,
            icon = Icons.Default.Map,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun EditarRanchoSheet(
    current: RanchConfig,
    onDismiss: () -> Unit,
    onAutocompletarUbicacion: ((String) -> Unit) -> Unit = {},
    onSave: (nombre: String, proposito: String, hectareasRancho: Double?, ubicacionTexto: String?) -> Unit
) {
    var nombre by rememberSaveable(current.nombreRancho) { mutableStateOf(current.nombreRancho) }
    var proposito by rememberSaveable(current.proposito) { mutableStateOf(current.proposito) }
    var hectareasText by rememberSaveable(current.hectareasRancho) { mutableStateOf(current.hectareasRancho?.toString() ?: "") }
    var ubicacionText by rememberSaveable(current.ubicacionTexto) { mutableStateOf(current.ubicacionTexto ?: "") }
    var attemptedSubmit by rememberSaveable { mutableStateOf(false) }

    val nombreError = when {
        nombre.isBlank() -> if (attemptedSubmit) "Ingresa el nombre de tu rancho" else null
        nombre.trim().length > 100 -> "Máximo 100 caracteres"
        else -> null
    }
    val propositoError = if (proposito.trim().length > 120) "Máximo 120 caracteres" else null
    val hectareasError = Validators.validateDecimal(
        raw = hectareasText,
        maxIntegerDigits = 8,
        maxFractionDigits = 2,
        required = false,
        allowZero = false
    )
    val ubicacionError = if (ubicacionText.trim().length > 160) "Máximo 160 caracteres" else null

    val valid = nombre.isNotBlank() && nombreError == null && propositoError == null &&
        hectareasError == null && ubicacionError == null

    FormSheet(
        title = "Personalizar Rancho",
        subtitle = "Se guardará en el servidor para todo el rancho  •  * Campos obligatorios",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RanchoTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = "Nombre del Rancho *",
                placeholder = "Ej. Los Canelos",
                leadingIcon = Icons.Default.Cabin,
                error = nombreError
            )
            Spacer(Modifier.height(12.dp))
            RanchoTextField(
                value = proposito,
                onValueChange = { proposito = it },
                label = "Propósito Productivo",
                placeholder = "Ej. Doble propósito, Engorda, Lechería",
                error = propositoError
            )
            Spacer(Modifier.height(12.dp))
            RanchoTextField(
                value = hectareasText,
                onValueChange = { hectareasText = it },
                label = "Hectáreas totales del rancho (ha)",
                placeholder = "Ej. 40.0",
                leadingIcon = Icons.Default.Landscape,
                error = hectareasError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Spacer(Modifier.height(12.dp))
            RanchoTextField(
                value = ubicacionText,
                onValueChange = { ubicacionText = it },
                label = "Ubicación del rancho (Opcional)",
                placeholder = "Ej. Ciudad del Carmen, Campeche",
                leadingIcon = Icons.Default.Place,
                error = ubicacionError
            )
            Spacer(Modifier.height(8.dp))
            RanchoOutlinedButton(
                text = "Detectar municipio con GPS (Nominatim)",
                onClick = {
                    onAutocompletarUbicacion { detected ->
                        ubicacionText = detected
                    }
                },
                icon = Icons.Default.MyLocation,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "El clima local utiliza automáticamente el GPS de tu dispositivo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(24.dp))
            RanchoButton(
                text = "Guardar Rancho",
                onClick = {
                    attemptedSubmit = true
                    if (!valid) return@RanchoButton
                    val hectareas = hectareasText.trim().toDoubleOrNull()
                    onSave(
                        nombre.trim(),
                        proposito.trim(),
                        hectareas,
                        ubicacionText.trim().ifBlank { null }
                    )
                }
            )
        }
    }
}
