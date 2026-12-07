package com.zeba.rancho.feature.operaciones.presentation.bovinos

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeba.rancho.core.model.EstadoBovino
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.model.Sexo
import com.zeba.rancho.core.ui.components.ErrorState
import com.zeba.rancho.core.ui.components.FilterChipRow
import com.zeba.rancho.core.ui.components.RanchEmptyState
import com.zeba.rancho.core.ui.components.RanchoButton
import com.zeba.rancho.core.ui.components.RanchoCard
import com.zeba.rancho.core.ui.components.SearchField
import com.zeba.rancho.core.ui.components.StatusBadge
import com.zeba.rancho.core.ui.theme.RanchRed
import com.zeba.rancho.core.ui.theme.RanchoTheme
import com.zeba.rancho.core.util.Formatters
import com.zeba.rancho.core.util.Validators
import com.zeba.rancho.feature.operaciones.data.BovinoResponse
import com.zeba.rancho.feature.operaciones.presentation.OperacionesViewModel

@Composable
fun BovinosScreen(
    viewModel: OperacionesViewModel,
    isOwner: Boolean,
    showSearchBar: Boolean = true,
    initialTab: Int = 0,
    openCreateTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    val bovinosState by viewModel.bovinosState.collectAsState()
    val proximosPartosState by viewModel.proximosPartosState.collectAsState()
    val bovinoDetalle by viewModel.selectedBovino.collectAsState()
    val estadoFilter by viewModel.filtroEstadoBovino.collectAsState()
    val sexoFilter by viewModel.filtroSexoBovino.collectAsState()
    val diasVentana by viewModel.proximosPartosDias.collectAsState()

    var selectedTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    var bovinoParaMonta by remember { mutableStateOf<BovinoResponse?>(null) }
    var bovinoParaParto by remember { mutableStateOf<BovinoResponse?>(null) }
    var bovinoParaEditar by remember { mutableStateOf<BovinoResponse?>(null) }
    var showFormNuevo by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(openCreateTrigger) {
        if (openCreateTrigger > 0) {
            showFormNuevo = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showFormNuevo = true },
                containerColor = RanchRed,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Crear animal")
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
                            placeholder = "Buscar por arete, nombre o raza..."
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                "Todo el Ganado",
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Próximos Partos",
                                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                                )
                                Spacer(Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(RanchoTheme.extras.warning)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    val count = (proximosPartosState as? Resource.Success)?.data?.size ?: 0
                                    Text(
                                        "$count",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    )
                }

                if (selectedTab == 0) {
                    Spacer(Modifier.height(8.dp))
                    FilterChipRow(
                        items = Sexo.values().toList(),
                        selectedItem = sexoFilter,
                        onSelect = { viewModel.setFiltroSexoBovino(it) },
                        label = { if (it == Sexo.MACHO) "Machos" else "Hembras" },
                        allLabel = "Ambos sexos"
                    )
                    Spacer(Modifier.height(4.dp))
                    val allowedEstados = remember(sexoFilter) {
                        sexoFilter?.let { Validators.allowedEstadosFor(it) } ?: EstadoBovino.values().toList()
                    }
                    FilterChipRow(
                        items = allowedEstados,
                        selectedItem = estadoFilter,
                        onSelect = { viewModel.setFiltroEstadoBovino(it) },
                        label = { it.displayName }
                    )
                } else {
                    Spacer(Modifier.height(8.dp))
                    FilterChipRow(
                        items = listOf(7, 14, 30),
                        selectedItem = diasVentana,
                        onSelect = { viewModel.setProximosPartosDias(it ?: 7) },
                        label = { "$it días" },
                        allLabel = null
                    )
                }
            }

            if (selectedTab == 0) {
                when (val state = bovinosState) {
                    is Resource.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is Resource.Error -> {
                        ErrorState(message = state.message, onRetry = { viewModel.cargarBovinos() })
                    }
                    is Resource.Success -> {
                        val filteredList = state.data.filter { b ->
                            searchQuery.isBlank() ||
                                b.areteCodigo.contains(searchQuery, ignoreCase = true) ||
                                (b.nombre?.contains(searchQuery, ignoreCase = true) == true) ||
                                (b.raza?.contains(searchQuery, ignoreCase = true) == true)
                        }

                        if (filteredList.isEmpty()) {
                            RanchEmptyState(
                                icon = Icons.Default.Pets,
                                title = "Para empezar, registre su primer animal",
                                subtitle = if (searchQuery.isNotBlank() || estadoFilter != null || sexoFilter != null) {
                                    "No hay coincidencias con los filtros actuales."
                                } else null,
                                actionLabel = "Crear animal",
                                onAction = { showFormNuevo = true }
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filteredList, key = { it.id }) { bovino ->
                                    BovinoCardItem(
                                        bovino = bovino,
                                        onClick = {
                                            viewModel.selectedBovino.value = bovino
                                            viewModel.refrescarBovinoDetalle(bovino.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                when (val state = proximosPartosState) {
                    is Resource.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is Resource.Error -> {
                        ErrorState(message = state.message, onRetry = { viewModel.cargarProximosPartos() })
                    }
                    is Resource.Success -> {
                        if (state.data.isEmpty()) {
                            RanchEmptyState(
                                icon = Icons.Default.Favorite,
                                title = "Sin partos próximos",
                                subtitle = "No hay vacas cargadas con parto estimado en los próximos $diasVentana días."
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(state.data, key = { it.id }) { bovino ->
                                    BovinoPartoCardItem(
                                        bovino = bovino,
                                        onClick = {
                                            viewModel.selectedBovino.value = bovino
                                            viewModel.refrescarBovinoDetalle(bovino.id)
                                        },
                                        onReportarParto = { bovinoParaParto = bovino }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    bovinoDetalle?.let { b ->
        BovinoDetailSheet(
            bovino = b,
            isOwner = isOwner,
            onDismiss = { viewModel.selectedBovino.value = null },
            onRegistrarMonta = {
                viewModel.selectedBovino.value = null
                bovinoParaMonta = b
            },
            onReportarParto = {
                viewModel.selectedBovino.value = null
                bovinoParaParto = b
            },
            onEditar = {
                viewModel.selectedBovino.value = null
                bovinoParaEditar = b
            },
            onEliminar = {
                viewModel.eliminarBovino(b.id) { viewModel.selectedBovino.value = null }
            }
        )
    }

    bovinoParaMonta?.let { b ->
        RegistrarMontaSheet(
            areteCodigo = b.areteCodigo,
            fechaNacimiento = b.fechaNacimiento,
            onDismiss = { bovinoParaMonta = null },
            onConfirm = { req ->
                viewModel.registrarMonta(b.id, req) { bovinoParaMonta = null }
            }
        )
    }

    bovinoParaParto?.let { b ->
        ReportarPartoSheet(
            areteCodigo = b.areteCodigo,
            fechaMontaMadre = b.fechaMonta,
            onDismiss = { bovinoParaParto = null },
            onConfirm = { req ->
                viewModel.registrarParto(b.id, req) { bovinoParaParto = null }
            }
        )
    }

    if (showFormNuevo) {
        val defaultMode = when (sexoFilter) {
            Sexo.HEMBRA -> BovinoCreateMode.HEMBRA
            Sexo.MACHO -> BovinoCreateMode.MACHO
            null -> BovinoCreateMode.GENERAL
        }
        BovinoFormSheet(
            initialCreateMode = defaultMode,
            onDismiss = { showFormNuevo = false },
            onSubmitCreate = { req ->
                viewModel.crearBovino(req) { showFormNuevo = false }
            },
            onSubmitCreateHembra = { req ->
                viewModel.crearHembra(req) { showFormNuevo = false }
            },
            onSubmitCreateMacho = { req ->
                viewModel.crearMacho(req) { showFormNuevo = false }
            },
            onSubmitUpdate = { _, _ -> }
        )
    }

    bovinoParaEditar?.let { b ->
        BovinoFormSheet(
            initialBovino = b,
            onDismiss = { bovinoParaEditar = null },
            onSubmitCreate = { },
            onSubmitUpdate = { id, req ->
                viewModel.actualizarBovino(id, req) { bovinoParaEditar = null }
            }
        )
    }
}

@Composable
fun BovinoCardItem(
    bovino: BovinoResponse,
    onClick: () -> Unit
) {
    RanchoCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = bovino.areteCodigo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (!bovino.nombre.isNullOrBlank()) {
                        Text(
                            text = " • ${bovino.nombre}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${bovino.raza ?: "Raza no esp."} • ${bovino.sexo.displayName} • ${Formatters.weight(bovino.pesoKg)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusBadge(estado = bovino.estado)
        }

        if (bovino.estado == EstadoBovino.CARGADA && bovino.diasRestantesParto != null) {
            Spacer(Modifier.height(10.dp))
            val dias = bovino.diasRestantesParto
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Parto estimado: ${Formatters.shortDate(bovino.fechaEstimadaParto)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    if (dias >= 0) "Faltan $dias días" else "Vencido hace ${-dias} días",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (dias <= 7) MaterialTheme.colorScheme.error else RanchoTheme.extras.warning
                )
            }
        }
    }
}

@Composable
fun BovinoPartoCardItem(
    bovino: BovinoResponse,
    onClick: () -> Unit,
    onReportarParto: () -> Unit
) {
    RanchoCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(16.dp),
        containerColor = RanchoTheme.extras.warning.copy(alpha = 0.08f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bovino.areteCodigo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (!bovino.nombre.isNullOrBlank()) {
                    Text(
                        text = bovino.nombre,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val dias = bovino.diasRestantesParto ?: 0L
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (dias <= 3) MaterialTheme.colorScheme.error else RanchoTheme.extras.warning)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (dias >= 0) "Faltan $dias días" else "Urgente",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = "Monta registrada: ${Formatters.shortDate(bovino.fechaMonta)} → Parto: ${Formatters.shortDate(bovino.fechaEstimadaParto)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        RanchoButton(
            text = "Reportar Parto",
            onClick = onReportarParto,
            icon = Icons.Default.Favorite,
            height = 44.dp
        )
    }
}
