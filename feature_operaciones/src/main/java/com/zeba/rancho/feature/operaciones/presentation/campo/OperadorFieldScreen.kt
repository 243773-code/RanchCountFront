package com.zeba.rancho.feature.operaciones.presentation.campo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zeba.rancho.core.model.EstadoBovino
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.model.Sexo
import com.zeba.rancho.core.ui.components.ActionTile
import com.zeba.rancho.core.ui.components.EmptyState
import com.zeba.rancho.core.ui.components.FormSheet
import com.zeba.rancho.core.ui.components.RanchoCard
import com.zeba.rancho.core.ui.components.SearchField
import com.zeba.rancho.core.ui.components.SectionTitle
import com.zeba.rancho.core.ui.components.StatusBadge
import com.zeba.rancho.feature.operaciones.data.BovinoResponse
import com.zeba.rancho.feature.operaciones.presentation.OperacionesViewModel
import com.zeba.rancho.feature.operaciones.presentation.bovinos.BovinoDetailSheet
import com.zeba.rancho.feature.operaciones.presentation.bovinos.BovinoPartoCardItem
import com.zeba.rancho.feature.operaciones.presentation.bovinos.RegistrarMontaSheet
import com.zeba.rancho.feature.operaciones.presentation.bovinos.ReportarPartoSheet
import com.zeba.rancho.feature.operaciones.presentation.clima.ClimaCard

/**
 * Pantalla de Campo para el OPERADOR (ROLE_OPERATOR):
 * Diseñada para trabajo rudo en corral/potrero: alto contraste, botones táctiles grandes,
 * tarjeta de clima con recomendaciones agronómicas y aviso de partos inminentes.
 */
@Composable
fun OperadorFieldScreen(
    viewModel: OperacionesViewModel,
    onNavigateToGanado: () -> Unit,
    modifier: Modifier = Modifier
) {
    val climaState by viewModel.climaState.collectAsState()
    val proximosPartosState by viewModel.proximosPartosState.collectAsState()
    val bovinosState by viewModel.bovinosState.collectAsState()

    var bovinoSeleccionado by remember { mutableStateOf<BovinoResponse?>(null) }
    var bovinoParaMonta by remember { mutableStateOf<BovinoResponse?>(null) }
    var bovinoParaParto by remember { mutableStateOf<BovinoResponse?>(null) }
    var pickerMode by remember { mutableStateOf<String?>(null) } // "MONTA" o "PARTO"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Clima en vivo del rancho
        item {
            ClimaCard(
                climaState = climaState,
                onRefresh = { viewModel.cargarClima() }
            )
        }

        // 2. Botones de acción rápida de alto impacto (pensados para guantes / sol directo)
        item {
            SectionTitle(title = "Acciones en Campo")
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionTile(
                    title = "Registrar Monta",
                    subtitle = "+283 días auto",
                    icon = Icons.Default.CalendarToday,
                    colors = listOf(Color(0xFF0D9488), Color(0xFF0F766E)),
                    onClick = { pickerMode = "MONTA" },
                    modifier = Modifier.weight(1f)
                )

                ActionTile(
                    title = "Reportar Parto",
                    subtitle = "Cría y lactancia",
                    icon = Icons.Default.Favorite,
                    colors = listOf(Color(0xFFEA580C), Color(0xFFC2410C)),
                    onClick = { pickerMode = "PARTO" },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Botón para ir al catálogo completo
        item {
            ActionTile(
                title = "Consultar Catálogo de Ganado",
                subtitle = "Buscar por número de arete o estado",
                icon = Icons.Default.Pets,
                colors = listOf(Color(0xFF2563EB), Color(0xFF1D4ED8)),
                onClick = onNavigateToGanado,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 4. Próximos Partos (Atención Inmediata)
        item {
            SectionTitle(
                title = "Partos en Próximos 14 Días",
                action = "Ver todos",
                onAction = onNavigateToGanado
            )
        }

        when (val state = proximosPartosState) {
            is Resource.Loading -> {
                item {
                    Text(
                        "Cargando alertas de parto...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is Resource.Error -> {
                item {
                    Text(
                        state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            is Resource.Success -> {
                if (state.data.isEmpty()) {
                    item {
                        Text(
                            "No hay hembras con fecha de parto programada para los próximos días.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(state.data, key = { it.id }) { bovino ->
                        BovinoPartoCardItem(
                            bovino = bovino,
                            onClick = { bovinoSeleccionado = bovino },
                            onReportarParto = { bovinoParaParto = bovino }
                        )
                    }
                }
            }
        }
    }

    // Selector rápido de vaca desde los botones de campo
    pickerMode?.let { mode ->
        val isMonta = mode == "MONTA"
        val allBovinos = (bovinosState as? Resource.Success)?.data.orEmpty()
        val eligible = remember(allBovinos, mode) {
            if (isMonta) {
                allBovinos.filter { it.sexo == Sexo.HEMBRA && it.estado != EstadoBovino.CARGADA && it.estado.isActivo }
            } else {
                allBovinos.filter { it.estado == EstadoBovino.CARGADA }
            }
        }
        var search by remember { mutableStateOf("") }
        val filtered = eligible.filter {
            search.isBlank() ||
                it.areteCodigo.contains(search, ignoreCase = true) ||
                (it.nombre?.contains(search, ignoreCase = true) == true)
        }

        FormSheet(
            title = if (isMonta) "Selecciona Vaca para Monta" else "Selecciona Vaca que Parió",
            subtitle = if (isMonta) "Hembras activas sin gestación" else "Hembras en estado CARGADA",
            onDismiss = { pickerMode = null }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SearchField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = "Buscar por arete o nombre..."
                )
                if (filtered.isEmpty()) {
                    EmptyState(
                        icon = Icons.Default.Pets,
                        title = "Sin candidatas disponibles",
                        message = if (isMonta) {
                            "No hay hembras activas elegibles para monta."
                        } else {
                            "No hay vacas en estado CARGADA para reportar parto."
                        }
                    )
                } else {
                    filtered.forEach { vaca ->
                        RanchoCard(
                            onClick = {
                                pickerMode = null
                                if (isMonta) bovinoParaMonta = vaca else bovinoParaParto = vaca
                            },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = vaca.areteCodigo,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${vaca.nombre ?: "Sin nombre"} • ${vaca.raza ?: ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusBadge(estado = vaca.estado)
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal de Detalle
    bovinoSeleccionado?.let { b ->
        BovinoDetailSheet(
            bovino = b,
            isOwner = false,
            onDismiss = { bovinoSeleccionado = null },
            onRegistrarMonta = {
                bovinoSeleccionado = null
                bovinoParaMonta = b
            },
            onReportarParto = {
                bovinoSeleccionado = null
                bovinoParaParto = b
            },
            onEditar = {},
            onEliminar = {}
        )
    }

    // Sheet de Monta rápida
    bovinoParaMonta?.let { vaca ->
        RegistrarMontaSheet(
            areteCodigo = vaca.areteCodigo,
            fechaNacimiento = vaca.fechaNacimiento,
            onDismiss = { bovinoParaMonta = null },
            onConfirm = { req ->
                viewModel.registrarMonta(vaca.id, req) { bovinoParaMonta = null }
            }
        )
    }

    // Sheet de Parto rápido
    bovinoParaParto?.let { vaca ->
        ReportarPartoSheet(
            areteCodigo = vaca.areteCodigo,
            fechaMontaMadre = vaca.fechaMonta,
            onDismiss = { bovinoParaParto = null },
            onConfirm = { req ->
                viewModel.registrarParto(vaca.id, req) { bovinoParaParto = null }
            }
        )
    }
}
