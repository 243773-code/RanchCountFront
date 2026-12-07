package com.zeba.rancho.feature.operaciones.presentation.bovinos

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.zeba.rancho.core.model.Sexo
import com.zeba.rancho.core.ui.components.ConfirmDeleteDialog
import com.zeba.rancho.core.ui.components.DateField
import com.zeba.rancho.core.ui.components.DropdownField
import com.zeba.rancho.core.ui.components.FormSheet
import com.zeba.rancho.core.ui.components.KeyValueRow
import com.zeba.rancho.core.ui.components.RanchoButton
import com.zeba.rancho.core.ui.components.RanchoCard
import com.zeba.rancho.core.ui.components.RanchoOutlinedButton
import com.zeba.rancho.core.ui.components.RanchoProgressBar
import com.zeba.rancho.core.ui.components.RanchoTextField
import com.zeba.rancho.core.ui.components.StatusBadge
import com.zeba.rancho.core.ui.theme.RanchoTheme
import com.zeba.rancho.core.util.Formatters
import com.zeba.rancho.core.util.Validators
import com.zeba.rancho.feature.operaciones.data.BovinoCreateRequest
import com.zeba.rancho.feature.operaciones.data.BovinoHembraCreateRequest
import com.zeba.rancho.feature.operaciones.data.BovinoMachoCreateRequest
import com.zeba.rancho.feature.operaciones.data.BovinoResponse
import com.zeba.rancho.feature.operaciones.data.BovinoUpdateRequest
import com.zeba.rancho.feature.operaciones.data.MontaRequest
import com.zeba.rancho.feature.operaciones.data.PartoRequest
import java.time.LocalDate

enum class BovinoCreateMode(val label: String) {
    GENERAL("General"),
    HEMBRA("Hembra"),
    MACHO("Macho")
}

@Composable
fun BovinoDetailSheet(
    bovino: BovinoResponse,
    isOwner: Boolean,
    onDismiss: () -> Unit,
    onRegistrarMonta: () -> Unit,
    onReportarParto: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    var showConfirmDelete by remember { mutableStateOf(false) }

    FormSheet(
        title = "Detalle del Bovino",
        subtitle = "Arete: ${bovino.areteCodigo}",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header del animal
            RanchoCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = bovino.nombre ?: "Sin nombre asignado",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${bovino.raza ?: "Raza no esp."} • ${bovino.sexo.displayName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadge(estado = bovino.estado)
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = RanchoTheme.extras.outlineSoft)
                Spacer(Modifier.height(14.dp))

                KeyValueRow(label = "Peso actual", value = Formatters.weight(bovino.pesoKg))
                Spacer(Modifier.height(8.dp))
                KeyValueRow(label = "Nacimiento", value = Formatters.shortDate(bovino.fechaNacimiento))
                Spacer(Modifier.height(8.dp))
                KeyValueRow(label = "Último parto", value = Formatters.shortDate(bovino.fechaUltimoParto))
            }

            // Tarjeta de gestación si está cargada
            if (bovino.estado == EstadoBovino.CARGADA) {
                Spacer(Modifier.height(14.dp))
                RanchoCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = RanchoTheme.extras.warning.copy(alpha = 0.12f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(RanchoTheme.extras.warning),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "Gestación Activa (+283 días)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Monta: ${Formatters.shortDate(bovino.fechaMonta)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    val dias = bovino.diasRestantesParto
                    val progress = dias?.let { ((283 - it).coerceIn(0L, 283L) / 283f) } ?: 0.5f

                    RanchoProgressBar(progress = progress, color = RanchoTheme.extras.warning)
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Parto estimado: ${Formatters.shortDate(bovino.fechaEstimadaParto)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = dias?.let { if (it >= 0) "Faltan $it días" else "Vencido hace ${-it} días" } ?: "",
                            style = MaterialTheme.typography.labelMedium,
                            color = if ((dias ?: 99) <= 7) MaterialTheme.colorScheme.error else RanchoTheme.extras.warning,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Notas
            if (!bovino.notas.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                RanchoCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Notas veterinarias / manejo", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Text(bovino.notas, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(Modifier.height(20.dp))

            // Botones de acción operativa: el backend rechaza Monta/Parto en VENDIDO o BAJA
            if (bovino.sexo == Sexo.HEMBRA && bovino.estado.isActivo) {
                if (bovino.estado == EstadoBovino.CARGADA) {
                    RanchoButton(
                        text = "Reportar Parto",
                        onClick = onReportarParto,
                        icon = Icons.Default.Favorite,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                } else {
                    RanchoButton(
                        text = "Registrar Monta / Inseminación",
                        onClick = onRegistrarMonta,
                        icon = Icons.Default.CalendarToday,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }

            // Acciones del Propietario (Editar / Eliminar)
            if (isOwner) {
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
            title = "Eliminar bovino",
            message = "¿Seguro que deseas eliminar permanentemente el registro ${bovino.areteCodigo}?",
            onConfirm = {
                showConfirmDelete = false
                onEliminar()
            },
            onDismiss = { showConfirmDelete = false }
        )
    }
}

@Composable
fun RegistrarMontaSheet(
    areteCodigo: String,
    fechaNacimiento: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (MontaRequest) -> Unit
) {
    var useApproxDays by rememberSaveable { mutableStateOf(false) }
    var fechaMonta by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var diasAproxText by rememberSaveable { mutableStateOf("") }
    var notas by rememberSaveable { mutableStateOf("") }
    var attemptedSubmit by rememberSaveable { mutableStateOf(false) }

    val birthDate = remember(fechaNacimiento) { Formatters.parseDate(fechaNacimiento) }
    val montaDate = Formatters.parseDate(fechaMonta)
    val diasInt = diasAproxText.trim().toIntOrNull()
    val estimatedMontaDate = if (useApproxDays && diasInt != null && diasInt in 1..283) {
        LocalDate.now().minusDays(diasInt.toLong())
    } else null

    val fechaError = if (!useApproxDays) {
        when {
            fechaMonta.isBlank() || montaDate == null -> if (attemptedSubmit) "La fecha de monta es obligatoria" else null
            montaDate.isAfter(LocalDate.now()) -> "La fecha de monta no puede ser futura"
            birthDate != null && montaDate.isBefore(birthDate) ->
                "No puede ser anterior al nacimiento (${Formatters.shortDate(birthDate)})"
            else -> null
        }
    } else null

    val diasError = if (useApproxDays) {
        when {
            diasAproxText.isBlank() -> if (attemptedSubmit) "Ingresa los días aproximados de gestación" else null
            diasInt == null -> "Ingresa un número entero válido"
            diasInt < 1 -> "Mínimo 1 día de gestación"
            diasInt > 283 -> "Máximo 283 días de gestación"
            birthDate != null && estimatedMontaDate != null && estimatedMontaDate.isBefore(birthDate) ->
                "La monta estimada (${Formatters.shortDate(estimatedMontaDate)}) sería anterior al nacimiento (${Formatters.shortDate(birthDate)})"
            else -> null
        }
    } else null

    val notasError = if (notas.length > 500) "Máximo 500 caracteres (${notas.length}/500)" else null
    val formValid = (if (useApproxDays) {
        diasInt != null && diasError == null
    } else {
        fechaMonta.isNotBlank() && montaDate != null && fechaError == null
    }) && notasError == null

    FormSheet(
        title = "Registrar Monta",
        subtitle = "Arete: $areteCodigo  •  * Campos obligatorios",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RanchoTheme.extras.warning.copy(alpha = 0.12f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = RanchoTheme.extras.warning)
                Spacer(Modifier.width(10.dp))
                Text(
                    "Al registrar la monta, la vaca pasa al estado CARGADA y el sistema calcula automáticamente +283 días para el parto estimado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !useApproxDays,
                    onClick = { useApproxDays = false },
                    label = { Text("Fecha exacta") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = useApproxDays,
                    onClick = { useApproxDays = true },
                    label = { Text("Días aprox. (natural)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            if (!useApproxDays) {
                DateField(
                    label = "Fecha de Monta o Inseminación *",
                    value = fechaMonta,
                    onValueChange = { fechaMonta = it },
                    allowFuture = false,
                    error = fechaError
                )
            } else {
                RanchoTextField(
                    value = diasAproxText,
                    onValueChange = { diasAproxText = it.filter { ch -> ch.isDigit() } },
                    label = "Días aproximados de gestación (1 a 283) *",
                    placeholder = "Ej. 90",
                    leadingIcon = Icons.Default.Numbers,
                    error = diasError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (diasError == null && estimatedMontaDate != null) {
                    Spacer(Modifier.height(6.dp))
                    val partoEst = estimatedMontaDate.plusDays(283)
                    Text(
                        text = "Monta estimada: ${Formatters.shortDate(estimatedMontaDate)} • Parto estimado: ${Formatters.shortDate(partoEst)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            RanchoTextField(
                value = notas,
                onValueChange = { notas = it },
                label = "Semental o notas de pajilla (opcional)",
                placeholder = "Ej. Monta natural con Brahman #45",
                error = notasError,
                singleLine = false,
                maxLines = 3
            )

            Spacer(Modifier.height(24.dp))

            RanchoButton(
                text = "Confirmar Monta (+283 días)",
                onClick = {
                    attemptedSubmit = true
                    if (!formValid) return@RanchoButton
                    val cleanNotes = notas.trim().ifBlank { null }
                    val req = if (useApproxDays) {
                        MontaRequest(
                            fechaMonta = null,
                            diasGestacionAproximados = diasInt,
                            notas = cleanNotes
                        )
                    } else {
                        MontaRequest(
                            fechaMonta = fechaMonta,
                            diasGestacionAproximados = null,
                            notas = cleanNotes
                        )
                    }
                    onConfirm(req)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ReportarPartoSheet(
    areteCodigo: String,
    fechaMontaMadre: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (PartoRequest) -> Unit
) {
    var fechaParto by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var partoExitoso by rememberSaveable { mutableStateOf(true) }
    var registrarCria by rememberSaveable { mutableStateOf(true) }

    // Datos cría
    var areteCria by rememberSaveable { mutableStateOf("") }
    var sexoCria by rememberSaveable { mutableStateOf(Sexo.HEMBRA) }
    var nombreCria by rememberSaveable { mutableStateOf("") }
    var pesoCriaKg by rememberSaveable { mutableStateOf("") }
    var notas by rememberSaveable { mutableStateOf("") }
    var attemptedSubmit by rememberSaveable { mutableStateOf(false) }

    val montaDate = remember(fechaMontaMadre) { Formatters.parseDate(fechaMontaMadre) }
    val partoDate = Formatters.parseDate(fechaParto)
    val fechaError = when {
        fechaParto.isBlank() || partoDate == null -> if (attemptedSubmit) "La fecha de parto es obligatoria" else null
        partoDate.isAfter(LocalDate.now()) -> "La fecha de parto no puede ser futura"
        montaDate != null && partoDate.isBefore(montaDate) ->
            "No puede ser anterior a la monta (${Formatters.shortDate(montaDate)})"
        else -> null
    }
    val areteCriaError = if (partoExitoso && registrarCria) {
        val trimmed = areteCria.trim()
        when {
            trimmed.isEmpty() -> if (attemptedSubmit) "El código de arete de la cría es obligatorio" else null
            trimmed.length > 40 -> "Máximo 40 caracteres"
            else -> null
        }
    } else null
    val nombreCriaError = if (partoExitoso && registrarCria && nombreCria.trim().length > 80) {
        "Máximo 80 caracteres"
    } else null
    val pesoCriaError = if (partoExitoso && registrarCria) {
        Validators.validateDecimal(pesoCriaKg, maxIntegerDigits = 6, maxFractionDigits = 2, required = false)
    } else null
    val notasError = if (notas.length > 500) "Máximo 500 caracteres (${notas.length}/500)" else null

    val formValid = fechaParto.isNotBlank() && partoDate != null && fechaError == null &&
        (!partoExitoso || !registrarCria || areteCria.trim().isNotEmpty()) &&
        areteCriaError == null && nombreCriaError == null && pesoCriaError == null && notasError == null

    FormSheet(
        title = "Reportar Parto",
        subtitle = "Madre: $areteCodigo  •  * Campos obligatorios",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            DateField(
                label = "Fecha del Parto *",
                value = fechaParto,
                onValueChange = { fechaParto = it },
                allowFuture = false,
                error = fechaError
            )

            Spacer(Modifier.height(16.dp))

            RanchoCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "¿Parto Exitoso (Cría viva)?",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (partoExitoso) "La madre pasará a LACTANDO" else "La madre pasará a VACÍA",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = partoExitoso,
                        onCheckedChange = {
                            partoExitoso = it
                            if (!it) registrarCria = false
                        }
                    )
                }
            }

            AnimatedVisibility(visible = partoExitoso) {
                Column {
                    Spacer(Modifier.height(16.dp))
                    RanchoCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Registrar cría en catálogo",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Crea automáticamente la ficha de la cría en el sistema",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = registrarCria, onCheckedChange = { registrarCria = it })
                        }

                        AnimatedVisibility(visible = registrarCria) {
                            Column {
                                Spacer(Modifier.height(14.dp))
                                HorizontalDivider(color = RanchoTheme.extras.outlineSoft)
                                Spacer(Modifier.height(14.dp))

                                RanchoTextField(
                                    value = areteCria,
                                    onValueChange = { areteCria = it },
                                    label = "Código de Arete de la Cría *",
                                    placeholder = "Ej. MX-JAL-0205",
                                    leadingIcon = Icons.Default.Numbers,
                                    error = areteCriaError
                                )

                                Spacer(Modifier.height(12.dp))

                                DropdownField(
                                    label = "Sexo de la Cría *",
                                    options = Sexo.values().toList(),
                                    selected = sexoCria,
                                    onSelected = { sexoCria = it },
                                    optionLabel = { it.displayName }
                                )

                                Spacer(Modifier.height(12.dp))

                                RanchoTextField(
                                    value = nombreCria,
                                    onValueChange = { nombreCria = it },
                                    label = "Nombre de la Cría (Opcional)",
                                    placeholder = "Ej. Lucero",
                                    error = nombreCriaError
                                )

                                Spacer(Modifier.height(12.dp))

                                RanchoTextField(
                                    value = pesoCriaKg,
                                    onValueChange = { pesoCriaKg = it },
                                    label = "Peso al nacer (kg)",
                                    placeholder = "Ej. 34.5",
                                    leadingIcon = Icons.Default.Scale,
                                    error = pesoCriaError,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            RanchoTextField(
                value = notas,
                onValueChange = { notas = it },
                label = "Observaciones del parto",
                placeholder = "Ej. Parto natural sin complicaciones en potrero norte",
                error = notasError,
                singleLine = false,
                maxLines = 3
            )

            Spacer(Modifier.height(24.dp))

            RanchoButton(
                text = "Guardar Reporte de Parto",
                onClick = {
                    attemptedSubmit = true
                    if (!formValid) return@RanchoButton
                    val req = PartoRequest(
                        fechaParto = fechaParto,
                        partoExitoso = partoExitoso,
                        areteCria = if (partoExitoso && registrarCria) areteCria.trim().ifBlank { null } else null,
                        sexoCria = if (partoExitoso && registrarCria && areteCria.isNotBlank()) sexoCria else null,
                        nombreCria = if (partoExitoso && registrarCria) nombreCria.trim().ifBlank { null } else null,
                        pesoCriaKg = if (partoExitoso && registrarCria) pesoCriaKg.trim().toDoubleOrNull() else null,
                        notas = notas.trim().ifBlank { null }
                    )
                    onConfirm(req)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun BovinoFormSheet(
    initialBovino: BovinoResponse? = null,
    initialCreateMode: BovinoCreateMode = BovinoCreateMode.GENERAL,
    onDismiss: () -> Unit,
    onSubmitCreate: (BovinoCreateRequest) -> Unit,
    onSubmitCreateHembra: ((BovinoHembraCreateRequest) -> Unit)? = null,
    onSubmitCreateMacho: ((BovinoMachoCreateRequest) -> Unit)? = null,
    onSubmitUpdate: (Long, BovinoUpdateRequest) -> Unit
) {
    val isEditing = initialBovino != null
    var createMode by rememberSaveable(initialBovino?.id, initialCreateMode) {
        mutableStateOf(if (isEditing) BovinoCreateMode.GENERAL else initialCreateMode)
    }

    val initialSexo = when {
        initialBovino != null -> initialBovino.sexo
        createMode == BovinoCreateMode.HEMBRA -> Sexo.HEMBRA
        createMode == BovinoCreateMode.MACHO -> Sexo.MACHO
        else -> Sexo.HEMBRA
    }

    var areteCodigo by rememberSaveable(initialBovino?.id) { mutableStateOf(initialBovino?.areteCodigo ?: "") }
    var nombre by rememberSaveable(initialBovino?.id) { mutableStateOf(initialBovino?.nombre ?: "") }
    var raza by rememberSaveable(initialBovino?.id) { mutableStateOf(initialBovino?.raza ?: "") }
    var sexo by rememberSaveable(initialBovino?.id, initialCreateMode) { mutableStateOf(initialSexo) }
    var estado by rememberSaveable(initialBovino?.id, initialCreateMode) {
        mutableStateOf(initialBovino?.estado ?: Validators.defaultEstadoFor(initialSexo))
    }
    var pesoKg by rememberSaveable(initialBovino?.id) { mutableStateOf(initialBovino?.pesoKg?.toString() ?: "") }
    var fechaNacimiento by rememberSaveable(initialBovino?.id) { mutableStateOf(initialBovino?.fechaNacimiento ?: "") }
    var fechaMonta by rememberSaveable(initialBovino?.id) { mutableStateOf(initialBovino?.fechaMonta ?: "") }
    var notas by rememberSaveable(initialBovino?.id) { mutableStateOf(initialBovino?.notas ?: "") }
    var attemptedSubmit by rememberSaveable(initialBovino?.id) { mutableStateOf(false) }

    val allowedEstados = remember(sexo) { Validators.allowedEstadosFor(sexo) }

    val areteError = when {
        areteCodigo.isBlank() -> if (attemptedSubmit) "El código de arete es obligatorio" else null
        areteCodigo.trim().length > 40 -> "Máximo 40 caracteres"
        else -> null
    }
    val nombreError = if (nombre.trim().length > 80) "Máximo 80 caracteres" else null
    val razaError = when {
        raza.isBlank() -> if (attemptedSubmit) "La raza es obligatoria" else null
        raza.trim().length > 80 -> "Máximo 80 caracteres"
        else -> null
    }
    val pesoError = Validators.validateDecimal(pesoKg, maxIntegerDigits = 6, maxFractionDigits = 2, required = false)
    val birthDate = Formatters.parseDate(fechaNacimiento)
    val montaDate = Formatters.parseDate(fechaMonta)
    val fechaNacimientoError = if (birthDate != null && birthDate.isAfter(LocalDate.now())) {
        "La fecha de nacimiento no puede ser futura"
    } else null
    val fechaMontaError = if (estado == EstadoBovino.CARGADA) {
        when {
            montaDate != null && montaDate.isAfter(LocalDate.now()) -> "La fecha de monta no puede ser futura"
            birthDate != null && montaDate != null && montaDate.isBefore(birthDate) ->
                "La fecha de monta no puede ser anterior al nacimiento"
            else -> null
        }
    } else null
    val notasError = if (notas.length > 500) "Máximo 500 caracteres (${notas.length}/500)" else null

    val formValid = areteCodigo.isNotBlank() && raza.isNotBlank() &&
        areteError == null && nombreError == null && razaError == null &&
        pesoError == null && fechaNacimientoError == null && fechaMontaError == null && notasError == null

    val titleText = when {
        isEditing -> "Editar Bovino"
        createMode == BovinoCreateMode.HEMBRA -> "Registrar Hembra"
        createMode == BovinoCreateMode.MACHO -> "Registrar Macho"
        else -> "Nuevo Bovino"
    }

    FormSheet(
        title = titleText,
        subtitle = if (isEditing) "Arete: ${initialBovino?.areteCodigo}  •  * Campos obligatorios"
        else "Registro oficial en el rancho  •  * Campos obligatorios",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (!isEditing && (onSubmitCreateHembra != null || onSubmitCreateMacho != null)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BovinoCreateMode.values().forEach { mode ->
                        val enabledMode = when (mode) {
                            BovinoCreateMode.GENERAL -> true
                            BovinoCreateMode.HEMBRA -> onSubmitCreateHembra != null
                            BovinoCreateMode.MACHO -> onSubmitCreateMacho != null
                        }
                        if (enabledMode) {
                            FilterChip(
                                selected = createMode == mode,
                                onClick = {
                                    createMode = mode
                                    val targetSexo = when (mode) {
                                        BovinoCreateMode.HEMBRA -> Sexo.HEMBRA
                                        BovinoCreateMode.MACHO -> Sexo.MACHO
                                        BovinoCreateMode.GENERAL -> sexo
                                    }
                                    sexo = targetSexo
                                    if (estado !in Validators.allowedEstadosFor(targetSexo)) {
                                        estado = Validators.defaultEstadoFor(targetSexo)
                                    }
                                },
                                label = { Text(mode.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            RanchoTextField(
                value = areteCodigo,
                onValueChange = { areteCodigo = it },
                label = "Código de Arete SINIIGA / Interno *",
                placeholder = "Ej. MX-JAL-0042",
                leadingIcon = Icons.Default.Numbers,
                error = areteError
            )

            Spacer(Modifier.height(12.dp))

            RanchoTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = "Nombre identificativo (Opcional)",
                placeholder = "Ej. Mariposa",
                error = nombreError
            )

            Spacer(Modifier.height(12.dp))

            RanchoTextField(
                value = raza,
                onValueChange = { raza = it },
                label = "Raza ganadera *",
                placeholder = "Ej. Angus, Charolais, Brahman",
                error = razaError
            )

            if (isEditing || createMode == BovinoCreateMode.GENERAL) {
                Spacer(Modifier.height(12.dp))

                DropdownField(
                    label = "Sexo *",
                    options = Sexo.values().toList(),
                    selected = sexo,
                    onSelected = { newSexo ->
                        sexo = newSexo
                        if (estado !in Validators.allowedEstadosFor(newSexo)) {
                            estado = Validators.defaultEstadoFor(newSexo)
                        }
                    },
                    optionLabel = { it.displayName }
                )
            }

            Spacer(Modifier.height(12.dp))

            DropdownField(
                label = "Estado productivo *",
                options = allowedEstados,
                selected = estado,
                onSelected = { estado = it },
                optionLabel = { it.displayName }
            )

            AnimatedVisibility(visible = estado == EstadoBovino.CARGADA && sexo == Sexo.HEMBRA) {
                Column {
                    Spacer(Modifier.height(12.dp))
                    DateField(
                        label = "Fecha de Monta (Opcional, hoy por defecto; +283 días)",
                        value = fechaMonta,
                        onValueChange = { fechaMonta = it },
                        allowFuture = false,
                        clearable = true,
                        error = fechaMontaError
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            RanchoTextField(
                value = pesoKg,
                onValueChange = { pesoKg = it },
                label = "Peso actual en kg",
                placeholder = "Ej. 450.00",
                leadingIcon = Icons.Default.Scale,
                error = pesoError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Spacer(Modifier.height(12.dp))

            DateField(
                label = "Fecha de Nacimiento",
                value = fechaNacimiento,
                onValueChange = { fechaNacimiento = it },
                allowFuture = false,
                clearable = true,
                error = fechaNacimientoError
            )

            Spacer(Modifier.height(12.dp))

            RanchoTextField(
                value = notas,
                onValueChange = { notas = it },
                label = "Observaciones",
                placeholder = "Historial médico, procedencia, etc.",
                error = notasError,
                singleLine = false,
                maxLines = 3
            )

            Spacer(Modifier.height(24.dp))

            RanchoButton(
                text = when {
                    isEditing -> "Actualizar Bovino"
                    createMode == BovinoCreateMode.HEMBRA -> "Registrar Hembra"
                    createMode == BovinoCreateMode.MACHO -> "Registrar Macho"
                    else -> "Dar de Alta Bovino"
                },
                onClick = {
                    attemptedSubmit = true
                    if (!formValid) return@RanchoButton
                    val cleanArete = areteCodigo.trim()
                    val cleanNombre = nombre.trim().ifBlank { null }
                    val cleanRaza = raza.trim()
                    val cleanBirth = fechaNacimiento.ifBlank { null }
                    val cleanPeso = pesoKg.trim().toDoubleOrNull()
                    val cleanMonta = if (estado == EstadoBovino.CARGADA) fechaMonta.ifBlank { null } else null
                    val cleanNotas = notas.trim().ifBlank { null }

                    if (initialBovino != null) {
                        onSubmitUpdate(
                            initialBovino.id,
                            BovinoUpdateRequest(
                                areteCodigo = cleanArete,
                                nombre = cleanNombre,
                                raza = cleanRaza,
                                sexo = sexo,
                                fechaNacimiento = cleanBirth,
                                pesoKg = cleanPeso,
                                estado = estado,
                                fechaMonta = cleanMonta,
                                notas = cleanNotas
                            )
                        )
                    } else if (createMode == BovinoCreateMode.HEMBRA && onSubmitCreateHembra != null) {
                        onSubmitCreateHembra(
                            BovinoHembraCreateRequest(
                                areteCodigo = cleanArete,
                                nombre = cleanNombre,
                                raza = cleanRaza,
                                fechaNacimiento = cleanBirth,
                                pesoKg = cleanPeso,
                                estado = estado,
                                fechaMonta = cleanMonta,
                                notas = cleanNotas
                            )
                        )
                    } else if (createMode == BovinoCreateMode.MACHO && onSubmitCreateMacho != null) {
                        onSubmitCreateMacho(
                            BovinoMachoCreateRequest(
                                areteCodigo = cleanArete,
                                nombre = cleanNombre,
                                raza = cleanRaza,
                                fechaNacimiento = cleanBirth,
                                pesoKg = cleanPeso,
                                estado = estado,
                                notas = cleanNotas
                            )
                        )
                    } else {
                        onSubmitCreate(
                            BovinoCreateRequest(
                                areteCodigo = cleanArete,
                                nombre = cleanNombre,
                                raza = cleanRaza,
                                sexo = sexo,
                                fechaNacimiento = cleanBirth,
                                pesoKg = cleanPeso,
                                estado = estado,
                                fechaMonta = cleanMonta,
                                notas = cleanNotas
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
