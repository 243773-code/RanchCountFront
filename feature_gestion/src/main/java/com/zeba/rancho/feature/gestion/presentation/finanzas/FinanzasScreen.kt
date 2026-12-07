package com.zeba.rancho.feature.gestion.presentation.finanzas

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.ui.components.ConfirmDeleteDialog
import com.zeba.rancho.core.ui.components.DateField
import com.zeba.rancho.core.ui.components.DonutChart
import com.zeba.rancho.core.ui.components.DonutSegment
import com.zeba.rancho.core.ui.components.DropdownField
import com.zeba.rancho.core.ui.components.ErrorState
import com.zeba.rancho.core.ui.components.FilterChipRow
import com.zeba.rancho.core.ui.components.FormSheet
import com.zeba.rancho.core.ui.components.GradientCard
import com.zeba.rancho.core.ui.components.KeyValueRow
import com.zeba.rancho.core.ui.components.LegendBar
import com.zeba.rancho.core.ui.components.RanchEmptyState
import com.zeba.rancho.core.ui.components.RanchoButton
import com.zeba.rancho.core.ui.components.RanchoCard
import com.zeba.rancho.core.ui.components.RanchoOutlinedButton
import com.zeba.rancho.core.ui.components.RanchoTextField
import com.zeba.rancho.core.ui.components.SectionTitle
import com.zeba.rancho.core.ui.theme.RanchGreen
import com.zeba.rancho.core.ui.theme.RanchGreenDark
import com.zeba.rancho.core.ui.theme.RanchRed
import com.zeba.rancho.core.ui.theme.RanchoTheme
import com.zeba.rancho.core.util.Formatters
import com.zeba.rancho.core.util.Validators
import com.zeba.rancho.feature.gestion.data.CategoriaTransaccion
import com.zeba.rancho.feature.gestion.data.ResumenFinancieroResponse
import com.zeba.rancho.feature.gestion.data.TipoTransaccion
import com.zeba.rancho.feature.gestion.data.TransaccionRequest
import com.zeba.rancho.feature.gestion.data.TransaccionResponse
import com.zeba.rancho.feature.gestion.presentation.GestionViewModel
import com.zeba.rancho.feature.operaciones.data.BovinoResponse
import com.zeba.rancho.feature.operaciones.data.LoteSiembraResponse
import java.time.LocalDate

private enum class DateRangePreset(val label: String) {
    ALL("Todo"),
    THIS_MONTH("Este mes"),
    LAST_30("Últimos 30 días"),
    CUSTOM("Rango")
}

@Composable
fun FinanzasScreen(
    viewModel: GestionViewModel,
    bovinos: List<BovinoResponse> = emptyList(),
    lotes: List<LoteSiembraResponse> = emptyList(),
    openCreateTrigger: Int = 0,
    presetTipo: TipoTransaccion? = null,
    modifier: Modifier = Modifier
) {
    val resumenState by viewModel.resumenState.collectAsState()
    val transaccionesState by viewModel.transaccionesState.collectAsState()
    val transaccionDetalle by viewModel.selectedTransaccion.collectAsState()
    val filtroTipo by viewModel.filtroTipo.collectAsState()
    val filtroDesde by viewModel.filtroDesde.collectAsState()
    val filtroHasta by viewModel.filtroHasta.collectAsState()

    var showFormSheet by rememberSaveable { mutableStateOf(false) }
    var transaccionParaEditar by remember { mutableStateOf<TransaccionResponse?>(null) }
    var transaccionToDelete by remember { mutableStateOf<TransaccionResponse?>(null) }
    var initialTipoForSheet by rememberSaveable { mutableStateOf(TipoTransaccion.INGRESO) }
    var selectedPreset by rememberSaveable { mutableStateOf(DateRangePreset.ALL) }
    var showCustomRangeSheet by rememberSaveable { mutableStateOf(false) }
    var buscarIdText by rememberSaveable { mutableStateOf("") }

    val parsedTransaccionId = buscarIdText.trim().toLongOrNull()?.takeIf { it > 0L }

    LaunchedEffect(openCreateTrigger) {
        if (openCreateTrigger > 0) {
            transaccionParaEditar = null
            initialTipoForSheet = presetTipo ?: TipoTransaccion.INGRESO
            showFormSheet = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    transaccionParaEditar = null
                    initialTipoForSheet = TipoTransaccion.INGRESO
                    showFormSheet = true
                },
                containerColor = RanchRed,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo Movimiento")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Selector de rango de fechas (usa ?desde=&hasta= en /resumen y /transacciones)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChipRow(
                        items = DateRangePreset.values().toList(),
                        selectedItem = selectedPreset,
                        onSelect = { preset ->
                            val picked = preset ?: DateRangePreset.ALL
                            val today = LocalDate.now()
                            when (picked) {
                                DateRangePreset.ALL -> {
                                    selectedPreset = DateRangePreset.ALL
                                    viewModel.setRangoFechas(null, null)
                                }
                                DateRangePreset.THIS_MONTH -> {
                                    selectedPreset = DateRangePreset.THIS_MONTH
                                    viewModel.setRangoFechas(today.withDayOfMonth(1).toString(), today.toString())
                                }
                                DateRangePreset.LAST_30 -> {
                                    selectedPreset = DateRangePreset.LAST_30
                                    viewModel.setRangoFechas(today.minusDays(30).toString(), today.toString())
                                }
                                DateRangePreset.CUSTOM -> {
                                    showCustomRangeSheet = true
                                }
                            }
                        },
                        label = { it.label },
                        allLabel = null
                    )
                    if (filtroDesde != null && filtroHasta != null) {
                        Text(
                            text = "Período: ${Formatters.shortDate(filtroDesde)} — ${Formatters.shortDate(filtroHasta)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }

            // 2. Tarjeta Hero de Balance Neto
            item {
                when (val res = resumenState) {
                    is Resource.Loading -> {
                        RanchoCard(modifier = Modifier.fillMaxWidth()) {
                            Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is Resource.Error -> {
                        ErrorState(message = res.message, onRetry = { viewModel.cargarResumen() })
                    }
                    is Resource.Success -> {
                        BalanceHeroCard(resumen = res.data)
                    }
                }
            }

            // 3. Gráfica circular por categoría
            if (transaccionesState is Resource.Success) {
                val list = (transaccionesState as Resource.Success<List<TransaccionResponse>>).data
                if (list.isNotEmpty()) {
                    item {
                        RanchoCard(modifier = Modifier.fillMaxWidth()) {
                            SectionTitle(title = "Distribución por Categorías")
                            Spacer(Modifier.height(14.dp))
                            val segments = prepareDonutSegments(list)
                            val totalSum = segments.sumOf { it.value }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DonutChart(
                                    segments = segments,
                                    diameter = 160.dp,
                                    strokeWidth = 22.dp
                                )
                            }

                            Spacer(Modifier.height(16.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                segments.take(5).forEach { seg ->
                                    val frac = if (totalSum > 0.0) (seg.value / totalSum).toFloat() else 0f
                                    LegendBar(
                                        label = seg.label,
                                        amountText = Formatters.currency(seg.value),
                                        fraction = frac,
                                        color = seg.color
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Filtro Tipo (Ingreso / Egreso / Todos) y búsqueda directa por ID
            item {
                SectionTitle(title = "Historial de Movimientos")
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RanchoTextField(
                        value = buscarIdText,
                        onValueChange = { input -> buscarIdText = input.filter { it.isDigit() } },
                        label = "Consultar transacción por ID",
                        placeholder = "Ej. 1",
                        leadingIcon = Icons.Default.Numbers,
                        trailing = if (buscarIdText.isNotEmpty()) {
                            {
                                IconButton(onClick = { buscarIdText = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Limpiar ID")
                                }
                            }
                        } else null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                parsedTransaccionId?.let { viewModel.cargarTransaccionDetalle(it) }
                            }
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    RanchoButton(
                        text = "Buscar",
                        onClick = {
                            parsedTransaccionId?.let { viewModel.cargarTransaccionDetalle(it) }
                        },
                        enabled = parsedTransaccionId != null,
                        icon = Icons.Default.Search,
                        height = 52.dp,
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .width(138.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                FilterChipRow(
                    items = listOf(TipoTransaccion.INGRESO, TipoTransaccion.EGRESO),
                    selectedItem = filtroTipo,
                    onSelect = { viewModel.setFiltroTipo(it) },
                    label = { it.displayName }
                )
            }

            // 5. Lista de transacciones
            when (val state = transaccionesState) {
                is Resource.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is Resource.Error -> {
                    item {
                        ErrorState(message = state.message, onRetry = { viewModel.cargarTransacciones() })
                    }
                }
                is Resource.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            RanchEmptyState(
                                icon = Icons.Default.AttachMoney,
                                title = "Sin movimientos registrados",
                                subtitle = "Registra ingresos o egresos para monitorear el flujo de caja.",
                                actionLabel = "Registrar movimiento",
                                onAction = {
                                    transaccionParaEditar = null
                                    initialTipoForSheet = TipoTransaccion.INGRESO
                                    showFormSheet = true
                                }
                            )
                        }
                    } else {
                        items(state.data, key = { it.id }) { t ->
                            TransaccionItemCard(
                                transaccion = t,
                                onClick = {
                                    viewModel.selectedTransaccion.value = t
                                    viewModel.cargarTransaccionDetalle(t.id)
                                },
                                onDelete = { transaccionToDelete = t }
                            )
                        }
                    }
                }
            }
        }
    }

    transaccionDetalle?.let { t ->
        TransaccionDetailSheet(
            transaccion = t,
            onDismiss = { viewModel.selectedTransaccion.value = null },
            onEditar = {
                viewModel.selectedTransaccion.value = null
                transaccionParaEditar = t
                showFormSheet = true
            },
            onEliminar = {
                viewModel.selectedTransaccion.value = null
                transaccionToDelete = t
            }
        )
    }

    transaccionToDelete?.let { t ->
        ConfirmDeleteDialog(
            title = "Eliminar movimiento",
            message = "¿Deseas eliminar \"${t.concepto}\" por ${Formatters.currency(t.monto)}?",
            onConfirm = {
                val id = t.id
                transaccionToDelete = null
                viewModel.eliminarTransaccion(id)
            },
            onDismiss = { transaccionToDelete = null }
        )
    }

    if (showFormSheet) {
        TransaccionFormSheet(
            initialTransaccion = transaccionParaEditar,
            initialTipo = transaccionParaEditar?.tipo ?: initialTipoForSheet,
            bovinos = bovinos,
            lotes = lotes,
            onDismiss = {
                showFormSheet = false
                transaccionParaEditar = null
            },
            onSubmit = { req ->
                val editing = transaccionParaEditar
                if (editing != null) {
                    viewModel.actualizarTransaccion(editing.id, req) {
                        showFormSheet = false
                        transaccionParaEditar = null
                    }
                } else {
                    viewModel.crearTransaccion(req) {
                        showFormSheet = false
                    }
                }
            }
        )
    }

    if (showCustomRangeSheet) {
        DateRangeSheet(
            initialDesde = filtroDesde ?: LocalDate.now().withDayOfMonth(1).toString(),
            initialHasta = filtroHasta ?: LocalDate.now().toString(),
            onDismiss = { showCustomRangeSheet = false },
            onApply = { desde, hasta ->
                selectedPreset = DateRangePreset.CUSTOM
                showCustomRangeSheet = false
                viewModel.setRangoFechas(desde, hasta)
            }
        )
    }
}

@Composable
fun BalanceHeroCard(resumen: ResumenFinancieroResponse) {
    GradientCard(
        colors = listOf(RanchGreenDark, RanchGreen, Color(0xFF399A4E)),
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(20.dp)
    ) {
        Text(
            text = "BALANCE NETO DEL RANCHO",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.8f),
            letterSpacing = 1.2.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = Formatters.currency(resumen.balanceNeto),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black.copy(alpha = 0.16f))
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF34D399).copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = Color(0xFFA7F3D0), modifier = Modifier.size(14.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Ingresos", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                }
                Spacer(Modifier.height(4.dp))
                Text(Formatters.currency(resumen.totalIngresos), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFCA5A5).copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = Color(0xFFFECACA), modifier = Modifier.size(14.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Egresos", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                }
                Spacer(Modifier.height(4.dp))
                Text(Formatters.currency(resumen.totalEgresos), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun TransaccionItemCard(
    transaccion: TransaccionResponse,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val isIngreso = transaccion.tipo == TipoTransaccion.INGRESO
    val amountColor = if (isIngreso) Color(0xFF10B981) else RanchRed
    val amountPrefix = if (isIngreso) "+ " else "- "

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
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(amountColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isIngreso) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                        contentDescription = null,
                        tint = amountColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        text = transaccion.concepto,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "#${transaccion.id} • ${transaccion.categoria.displayName} • ${Formatters.shortDate(transaccion.fechaTransaccion)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$amountPrefix${Formatters.currency(transaccion.monto)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )

                if (transaccion.bovinoArete != null || transaccion.loteCodigo != null) {
                    Spacer(Modifier.height(2.dp))
                    val tag = transaccion.bovinoArete?.let { "Vaca $it" } ?: "Lote ${transaccion.loteCodigo}"
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 10.sp
                    )
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun TransaccionDetailSheet(
    transaccion: TransaccionResponse,
    onDismiss: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val isIngreso = transaccion.tipo == TipoTransaccion.INGRESO
    FormSheet(
        title = transaccion.concepto,
        subtitle = "ID #${transaccion.id} • ${transaccion.tipo.displayName} • ${transaccion.categoria.displayName}",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RanchoCard(modifier = Modifier.fillMaxWidth()) {
                KeyValueRow(
                    label = "Monto",
                    value = Formatters.currency(transaccion.monto),
                    valueColor = if (isIngreso) Color(0xFF10B981) else RanchRed
                )
                Spacer(Modifier.height(8.dp))
                KeyValueRow(label = "Fecha", value = Formatters.shortDate(transaccion.fechaTransaccion))
                transaccion.bovinoArete?.let { arete ->
                    Spacer(Modifier.height(8.dp))
                    KeyValueRow(label = "Bovino asociado", value = arete)
                }
                transaccion.loteCodigo?.let { codigo ->
                    Spacer(Modifier.height(8.dp))
                    KeyValueRow(label = "Lote asociado", value = codigo)
                }
                transaccion.registradoPorUsername?.let { autor ->
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = RanchoTheme.extras.outlineSoft)
                    Spacer(Modifier.height(8.dp))
                    KeyValueRow(label = "Registrado por", value = "@$autor")
                }
            }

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
                    onClick = onEliminar,
                    icon = Icons.Default.Delete,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun TransaccionFormSheet(
    initialTransaccion: TransaccionResponse? = null,
    initialTipo: TipoTransaccion = TipoTransaccion.INGRESO,
    bovinos: List<BovinoResponse> = emptyList(),
    lotes: List<LoteSiembraResponse> = emptyList(),
    onDismiss: () -> Unit,
    onSubmit: (TransaccionRequest) -> Unit
) {
    val isEditing = initialTransaccion != null
    var tipo by rememberSaveable(initialTransaccion?.id, initialTipo) {
        mutableStateOf(initialTransaccion?.tipo ?: initialTipo)
    }
    var categoria by rememberSaveable(initialTransaccion?.id, initialTipo) {
        mutableStateOf(
            initialTransaccion?.categoria ?: if ((initialTransaccion?.tipo ?: initialTipo) == TipoTransaccion.INGRESO) {
                CategoriaTransaccion.VENTA_GANADO
            } else {
                CategoriaTransaccion.ALIMENTO_GANADO
            }
        )
    }
    var monto by rememberSaveable(initialTransaccion?.id) { mutableStateOf(initialTransaccion?.monto?.toString() ?: "") }
    var concepto by rememberSaveable(initialTransaccion?.id) { mutableStateOf(initialTransaccion?.concepto ?: "") }
    var fechaTransaccion by rememberSaveable(initialTransaccion?.id) {
        mutableStateOf(initialTransaccion?.fechaTransaccion ?: LocalDate.now().toString())
    }
    var selectedBovinoId by rememberSaveable(initialTransaccion?.id) {
        mutableStateOf(initialTransaccion?.bovinoId)
    }
    var selectedLoteId by rememberSaveable(initialTransaccion?.id) {
        mutableStateOf(initialTransaccion?.loteSiembraId)
    }
    var attemptedSubmit by rememberSaveable(initialTransaccion?.id) { mutableStateOf(false) }

    val selectedBovino = bovinos.firstOrNull { it.id == selectedBovinoId }
    val selectedLote = lotes.firstOrNull { it.id == selectedLoteId }

    val montoError = Validators.validateDecimal(
        monto,
        maxIntegerDigits = 13,
        maxFractionDigits = 2,
        required = attemptedSubmit,
        allowZero = false
    )
    val conceptoError = when {
        concepto.isBlank() -> if (attemptedSubmit) "El concepto es obligatorio" else null
        concepto.trim().length > 255 -> "Máximo 255 caracteres"
        else -> null
    }
    val parsedFecha = Formatters.parseDate(fechaTransaccion)
    val fechaError = when {
        fechaTransaccion.isBlank() || parsedFecha == null -> if (attemptedSubmit) "La fecha es obligatoria" else null
        parsedFecha.isAfter(LocalDate.now()) -> "La fecha no puede ser futura"
        else -> null
    }

    val formValid = Validators.validateDecimal(monto, 13, 2, required = true, allowZero = false) == null &&
        concepto.isNotBlank() && conceptoError == null &&
        fechaTransaccion.isNotBlank() && parsedFecha != null && fechaError == null

    FormSheet(
        title = if (isEditing) "Editar Movimiento" else "Nuevo Movimiento de Caja",
        subtitle = "Registro contable oficial  •  * Campos obligatorios",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            DropdownField(
                label = "Tipo de Movimiento *",
                options = listOf(TipoTransaccion.INGRESO, TipoTransaccion.EGRESO),
                selected = tipo,
                onSelected = {
                    tipo = it
                    if (!isEditing) {
                        categoria = if (it == TipoTransaccion.INGRESO) {
                            CategoriaTransaccion.VENTA_GANADO
                        } else {
                            CategoriaTransaccion.ALIMENTO_GANADO
                        }
                    }
                },
                optionLabel = { it.displayName }
            )

            Spacer(Modifier.height(12.dp))

            DropdownField(
                label = "Categoría Contable *",
                options = CategoriaTransaccion.values().toList(),
                selected = categoria,
                onSelected = { categoria = it },
                optionLabel = { it.displayName }
            )

            Spacer(Modifier.height(12.dp))

            RanchoTextField(
                value = monto,
                onValueChange = { monto = it },
                label = "Monto ($) *",
                placeholder = "Ej. 25000.00",
                leadingIcon = Icons.Default.AttachMoney,
                error = montoError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Spacer(Modifier.height(12.dp))

            RanchoTextField(
                value = concepto,
                onValueChange = { concepto = it },
                label = "Concepto o Motivo *",
                placeholder = "Ej. Venta de becerro o Compra de pastura",
                error = conceptoError
            )

            Spacer(Modifier.height(12.dp))

            DateField(
                label = "Fecha de Operación *",
                value = fechaTransaccion,
                onValueChange = { fechaTransaccion = it },
                allowFuture = false,
                error = fechaError
            )

            if (bovinos.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                DropdownField(
                    label = "Asociar a Bovino (Opcional)",
                    options = bovinos,
                    selected = selectedBovino,
                    onSelect = { selectedBovinoId = it?.id },
                    emptyOptionLabel = "Ninguno",
                    placeholder = "Ninguno",
                    optionLabel = { b ->
                        val nom = b.nombre?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
                        "${b.areteCodigo}$nom"
                    }
                )
            }

            if (lotes.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                DropdownField(
                    label = "Asociar a Lote Agrícola (Opcional)",
                    options = lotes,
                    selected = selectedLote,
                    onSelect = { selectedLoteId = it?.id },
                    emptyOptionLabel = "Ninguno",
                    placeholder = "Ninguno",
                    optionLabel = { "${it.codigoLote} • ${it.nombre}" }
                )
            }

            Spacer(Modifier.height(24.dp))

            RanchoButton(
                text = if (isEditing) "Guardar Cambios" else "Registrar Movimiento",
                onClick = {
                    attemptedSubmit = true
                    if (!formValid) return@RanchoButton
                    val m = monto.trim().toDoubleOrNull() ?: 0.0
                    onSubmit(
                        TransaccionRequest(
                            tipo = tipo,
                            categoria = categoria,
                            monto = m,
                            concepto = concepto.trim(),
                            fechaTransaccion = fechaTransaccion,
                            bovinoId = selectedBovinoId,
                            loteSiembraId = selectedLoteId
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DateRangeSheet(
    initialDesde: String,
    initialHasta: String,
    onDismiss: () -> Unit,
    onApply: (String, String) -> Unit
) {
    var desde by rememberSaveable(initialDesde) { mutableStateOf(initialDesde) }
    var hasta by rememberSaveable(initialHasta) { mutableStateOf(initialHasta) }
    var attemptedSubmit by rememberSaveable { mutableStateOf(false) }

    val dDate = Formatters.parseDate(desde)
    val hDate = Formatters.parseDate(hasta)
    val desdeError = if (dDate == null && attemptedSubmit) "Fecha inicial obligatoria" else null
    val hastaError = when {
        hDate == null -> if (attemptedSubmit) "Fecha final obligatoria" else null
        dDate != null && dDate.isAfter(hDate) -> "Debe ser igual o posterior a 'Desde'"
        else -> null
    }
    val valid = dDate != null && hDate != null && !dDate.isAfter(hDate)

    FormSheet(
        title = "Filtrar por Rango de Fechas",
        subtitle = "Se aplicará al historial y resumen financiero  •  * Campos obligatorios",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            DateField(
                label = "Desde *",
                value = desde,
                onValueChange = { desde = it },
                allowFuture = false,
                error = desdeError
            )
            Spacer(Modifier.height(12.dp))
            DateField(
                label = "Hasta *",
                value = hasta,
                onValueChange = { hasta = it },
                allowFuture = false,
                error = hastaError
            )
            Spacer(Modifier.height(20.dp))
            RanchoButton(
                text = "Aplicar Filtro",
                onClick = {
                    attemptedSubmit = true
                    if (!valid) return@RanchoButton
                    onApply(desde, hasta)
                }
            )
        }
    }
}

private fun prepareDonutSegments(list: List<TransaccionResponse>): List<DonutSegment> {
    val grouped = list.groupBy { it.categoria }
    val colors = listOf(
        Color(0xFF2E8540), Color(0xFF3B82F6), Color(0xFFF59E0B),
        Color(0xFFD93829), Color(0xFF8B5CF6), Color(0xFFEC4899),
        Color(0xFF06B6D4), Color(0xFF14B8A6), Color(0xFFF97316)
    )

    return grouped.entries.mapIndexed { index, entry ->
        val sum = entry.value.sumOf { it.monto }
        DonutSegment(
            label = entry.key.displayName,
            value = sum,
            color = colors[index % colors.size]
        )
    }
}
