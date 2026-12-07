package com.zeba.rancho.feature.operaciones.presentation.clima

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.ui.components.GradientCard
import com.zeba.rancho.core.ui.components.RanchoCard
import com.zeba.rancho.core.ui.theme.RanchGreen
import com.zeba.rancho.core.ui.theme.RanchoTheme
import com.zeba.rancho.core.util.Formatters
import com.zeba.rancho.feature.operaciones.data.ClimaResponse
import com.zeba.rancho.feature.operaciones.data.PronosticoDiaItem
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToLong

/**
 * Tarjeta climática Open-Meteo:
 * Muestra el resumen actual en modo compacto expandible o estación en vivo, exponiendo todas las
 * variables devueltas por el backend (sensación, humedad, precipitación, viento, WMO, elevación,
 * zona horaria, hora de lectura, recomendación operativa y pronóstico extendido de 5 días).
 */
@Composable
fun ClimaCard(
    climaState: Resource<ClimaResponse>,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    gpsStatusLabel: String? = null
) {
    var expanded by remember(compact) { mutableStateOf(!compact) }

    when (climaState) {
        is Resource.Loading -> {
            RanchoCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Consultando clima del rancho...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        is Resource.Error -> {
            RanchoCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.errorContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WbCloudy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Clima temporalmente no disponible",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            climaState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reintentar")
                    }
                }
            }
        }
        is Resource.Success -> {
            val clima = climaState.data
            if (compact) {
                CompactClimaCard(
                    clima = clima,
                    expanded = expanded,
                    onToggleExpand = { expanded = !expanded },
                    onRefresh = onRefresh,
                    gpsStatusLabel = gpsStatusLabel,
                    modifier = modifier
                )
            } else {
                FullClimaCard(
                    clima = clima,
                    onRefresh = onRefresh,
                    gpsStatusLabel = gpsStatusLabel,
                    modifier = modifier
                )
            }
        }
    }
}

@Composable
private fun CompactClimaCard(
    clima: ClimaResponse,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onRefresh: () -> Unit,
    gpsStatusLabel: String?,
    modifier: Modifier = Modifier
) {
    val accent = climaAccentColor(clima.codigoClimaWmo)
    RanchoCard(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        onClick = onToggleExpand,
        contentPadding = PaddingValues(14.dp)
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
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = climaIcon(clima.codigoClimaWmo),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(25.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    val temp = clima.temperaturaActualC?.let { "${it.roundToLong()}°C" } ?: "--°C"
                    Text(
                        text = "$temp • ${clima.condicionActual ?: "Clima local"}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    val sensacion = clima.sensacionTermicaC?.let { "Sens. ${it.roundToLong()}°" }
                    val humedad = clima.humedadRelativaPorcentaje?.let { "Hum. $it%" }
                    val viento = clima.velocidadVientoKmh?.let { "${it.roundToLong()} km/h" }
                    val subtitle = listOfNotNull(sensacion, humedad, viento)
                        .joinToString(" • ")
                        .ifBlank { "Toca para ver pronóstico y detalle" }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onRefresh, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Actualizar clima",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = "Ver detalle clima",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                HorizontalDivider(color = RanchoTheme.extras.outlineSoft)
                Spacer(Modifier.height(12.dp))

                CurrentMetricsBar(clima = clima, onDarkGradient = false)

                if (!clima.recomendacionOperativa.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    RecommendationBox(
                        text = clima.recomendacionOperativa,
                        wmoCode = clima.codigoClimaWmo,
                        tempC = clima.temperaturaActualC,
                        precipMm = clima.precipitacionActualMm,
                        onDarkGradient = false
                    )
                }

                if (clima.pronosticoProximosDias.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    ForecastHeader(daysCount = clima.pronosticoProximosDias.size, onDarkGradient = false)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(clima.pronosticoProximosDias, key = { it.fecha }) { dia ->
                            PronosticoDiaCard(dia = dia, onDarkGradient = false)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = RanchoTheme.extras.outlineSoft)
                Spacer(Modifier.height(10.dp))
                StationMetadataFooter(
                    clima = clima,
                    gpsStatusLabel = gpsStatusLabel,
                    onDarkGradient = false
                )
            }
        }
    }
}

@Composable
private fun FullClimaCard(
    clima: ClimaResponse,
    onRefresh: () -> Unit,
    gpsStatusLabel: String?,
    modifier: Modifier = Modifier
) {
    val gradient = climaGradient(clima.codigoClimaWmo)
    GradientCard(
        colors = gradient,
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        contentPadding = PaddingValues(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF34D399))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ESTACIÓN DEL RANCHO EN VIVO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.85f),
                        letterSpacing = 1.2.sp
                    )
                }
                val coords = String.format(Locale.US, "%.4f, %.4f", clima.latitud, clima.longitud)
                Text(
                    text = gpsStatusLabel?.let { "$it ($coords)" } ?: "GPS: $coords",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.padding(start = 18.dp, top = 2.dp)
                )
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Actualizar clima",
                    tint = Color.White
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val temp = clima.temperaturaActualC?.let { "${it.roundToLong()}°C" } ?: "--°C"
                Text(
                    text = temp,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = clima.condicionActual ?: "Condiciones variables",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.95f)
                )
            }

            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = climaIcon(clima.codigoClimaWmo),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        CurrentMetricsBar(clima = clima, onDarkGradient = true)

        if (!clima.recomendacionOperativa.isNullOrBlank()) {
            Spacer(Modifier.height(14.dp))
            RecommendationBox(
                text = clima.recomendacionOperativa,
                wmoCode = clima.codigoClimaWmo,
                tempC = clima.temperaturaActualC,
                precipMm = clima.precipitacionActualMm,
                onDarkGradient = true
            )
        }

        if (clima.pronosticoProximosDias.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            ForecastHeader(daysCount = clima.pronosticoProximosDias.size, onDarkGradient = true)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(clima.pronosticoProximosDias, key = { it.fecha }) { dia ->
                    PronosticoDiaCard(dia = dia, onDarkGradient = true)
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        StationMetadataFooter(
            clima = clima,
            gpsStatusLabel = gpsStatusLabel,
            onDarkGradient = true
        )
    }
}

@Composable
private fun CurrentMetricsBar(
    clima: ClimaResponse,
    onDarkGradient: Boolean
) {
    val containerColor = if (onDarkGradient) {
        Color.Black.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        MetricaItem(
            icon = Icons.Default.Thermostat,
            label = "Sensación",
            value = clima.sensacionTermicaC?.let { "${it.roundToLong()}°C" } ?: "—",
            onDarkGradient = onDarkGradient,
            modifier = Modifier.weight(1f)
        )
        MetricaItem(
            icon = Icons.Default.WaterDrop,
            label = "Humedad",
            value = clima.humedadRelativaPorcentaje?.let { "$it%" } ?: "—",
            onDarkGradient = onDarkGradient,
            modifier = Modifier.weight(1f)
        )
        MetricaItem(
            icon = Icons.Default.Grain,
            label = "Lluvia",
            value = clima.precipitacionActualMm?.let { String.format(Locale.US, "%.1f mm", it) } ?: "—",
            onDarkGradient = onDarkGradient,
            modifier = Modifier.weight(1f)
        )
        MetricaItem(
            icon = Icons.Default.Air,
            label = "Viento",
            value = clima.velocidadVientoKmh?.let { "${it.roundToLong()} km/h" } ?: "—",
            onDarkGradient = onDarkGradient,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MetricaItem(
    icon: ImageVector,
    label: String,
    value: String,
    onDarkGradient: Boolean,
    modifier: Modifier = Modifier
) {
    val iconColor = if (onDarkGradient) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.primary
    val labelColor = if (onDarkGradient) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
    val valueColor = if (onDarkGradient) Color.White else MaterialTheme.colorScheme.onSurface

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = labelColor, fontSize = 10.sp)
        Text(
            value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1
        )
    }
}

@Composable
private fun RecommendationBox(
    text: String,
    wmoCode: Int?,
    tempC: Double?,
    precipMm: Double?,
    onDarkGradient: Boolean
) {
    val isAlert = (wmoCode != null && wmoCode >= 95) ||
        (precipMm != null && precipMm > 5.0) ||
        (tempC != null && tempC >= 35.0)

    val bgColor = if (onDarkGradient) {
        Color.White.copy(alpha = 0.16f)
    } else if (isAlert) {
        RanchoTheme.extras.warning.copy(alpha = 0.12f)
    } else {
        RanchGreen.copy(alpha = 0.10f)
    }

    val tint = when {
        onDarkGradient -> Color.White
        isAlert -> RanchoTheme.extras.warning
        else -> RanchGreen
    }
    val textColor = if (onDarkGradient) Color.White else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = "Recomendación de campo",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = tint
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = textColor,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun ForecastHeader(
    daysCount: Int,
    onDarkGradient: Boolean
) {
    Text(
        text = "PRONÓSTICO EXTENDIDO ($daysCount DÍAS)",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = if (onDarkGradient) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 0.9.sp
    )
}

@Composable
private fun PronosticoDiaCard(
    dia: PronosticoDiaItem,
    onDarkGradient: Boolean
) {
    val bgColor = if (onDarkGradient) {
        Color.White.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val primaryText = if (onDarkGradient) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryText = if (onDarkGradient) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
    val rainTint = if (onDarkGradient) Color(0xFF93C5FD) else Color(0xFF0284C7)

    Column(
        modifier = Modifier
            .width(108.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = Formatters.weekday(dia.fecha),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = primaryText
        )
        Text(
            text = Formatters.dayMonth(dia.fecha),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = secondaryText
        )
        Spacer(Modifier.height(6.dp))
        Icon(
            imageVector = conditionIcon(dia.condicion),
            contentDescription = null,
            tint = if (onDarkGradient) Color.White else conditionAccentColor(dia.condicion),
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(6.dp))
        val maxT = dia.temperaturaMaxC?.let { "${it.roundToLong()}°" } ?: "--"
        val minT = dia.temperaturaMinC?.let { "${it.roundToLong()}°" } ?: "--"
        Text(
            text = "$maxT / $minT",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = primaryText
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = dia.condicion ?: "Variable",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            color = secondaryText,
            textAlign = TextAlign.Center,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.WaterDrop,
                contentDescription = null,
                tint = rainTint,
                modifier = Modifier.size(11.dp)
            )
            Spacer(Modifier.width(3.dp))
            val rainText = dia.precipitacionTotalMm?.let {
                String.format(Locale.US, "%.1f mm", it)
            } ?: "0.0 mm"
            Text(
                text = rainText,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = rainTint
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StationMetadataFooter(
    clima: ClimaResponse,
    gpsStatusLabel: String?,
    onDarkGradient: Boolean
) {
    val iconTint = if (onDarkGradient) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.primary
    val textColor = if (onDarkGradient) Color.White.copy(alpha = 0.82f) else MaterialTheme.colorScheme.onSurfaceVariant

    val coords = String.format(Locale.US, "%.4f, %.4f", clima.latitud, clima.longitud)
    val locationText = gpsStatusLabel?.let { "$it • $coords" } ?: "GPS: $coords"
    val readingText = formatReadingTime(clima.fechaHoraLectura)

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        MetadataTag(icon = Icons.Default.MyLocation, text = locationText, iconTint = iconTint, textColor = textColor)
        clima.elevacionMetros?.let { elev ->
            MetadataTag(
                icon = Icons.Default.Terrain,
                text = "Elevación ${elev.roundToLong()} m",
                iconTint = iconTint,
                textColor = textColor
            )
        }
        readingText?.let { lectura ->
            MetadataTag(
                icon = Icons.Default.Schedule,
                text = "Lectura $lectura",
                iconTint = iconTint,
                textColor = textColor
            )
        }
        clima.zonaHoraria?.takeIf { it.isNotBlank() }?.let { tz ->
            MetadataTag(
                icon = Icons.Default.Info,
                text = tz,
                iconTint = iconTint,
                textColor = textColor
            )
        }
        clima.codigoClimaWmo?.let { wmo ->
            MetadataTag(
                icon = Icons.Default.WbCloudy,
                text = "WMO #$wmo",
                iconTint = iconTint,
                textColor = textColor
            )
        }
    }
}

@Composable
private fun MetadataTag(
    icon: ImageVector,
    text: String,
    iconTint: Color,
    textColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            color = textColor
        )
    }
}

private fun formatReadingTime(iso: String?): String? {
    val clean = iso?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val outFormatter = DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.forLanguageTag("es-MX"))
    return runCatching { LocalDateTime.parse(clean).format(outFormatter) }.getOrElse { clean }
}

private fun climaGradient(wmo: Int?): List<Color> {
    return when (wmo ?: 0) {
        0 -> listOf(Color(0xFFF59E0B), Color(0xFFD97706), Color(0xFFB45309))
        1, 2 -> listOf(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0369A1))
        3, 45, 48 -> listOf(Color(0xFF64748B), Color(0xFF475569), Color(0xFF334155))
        in 51..77, in 80..82 -> listOf(Color(0xFF2563EB), Color(0xFF1D4ED8), Color(0xFF1E3A8A))
        in 95..99 -> listOf(Color(0xFF4C1D95), Color(0xFF312E81), Color(0xFF1E1B4B))
        else -> listOf(Color(0xFF0EA5E9), Color(0xFF0284C7), Color(0xFF0369A1))
    }
}

private fun climaAccentColor(wmo: Int?): Color {
    return when (wmo ?: 0) {
        0 -> Color(0xFFD97706)
        1, 2 -> Color(0xFF0284C7)
        3, 45, 48 -> Color(0xFF64748B)
        in 51..77, in 80..82 -> Color(0xFF2563EB)
        in 95..99 -> Color(0xFF7C3AED)
        else -> Color(0xFFD97706)
    }
}

private fun climaIcon(wmo: Int?): ImageVector {
    return when (wmo ?: 0) {
        0 -> Icons.Default.WbSunny
        1, 2, 3, 45, 48 -> Icons.Default.WbCloudy
        in 51..67, in 80..82 -> Icons.Default.WaterDrop
        in 71..75 -> Icons.Default.AcUnit
        in 95..99 -> Icons.Default.Thunderstorm
        else -> Icons.Default.WbSunny
    }
}

private fun conditionIcon(condicion: String?): ImageVector {
    val text = condicion?.lowercase(Locale.ROOT).orEmpty()
    return when {
        "tormenta" in text -> Icons.Default.Thunderstorm
        "nieve" in text || "granizo" in text -> Icons.Default.AcUnit
        "lluvia" in text || "llovizna" in text || "chubasco" in text -> Icons.Default.WaterDrop
        "nublado" in text || "niebla" in text -> Icons.Default.WbCloudy
        else -> Icons.Default.WbSunny
    }
}

private fun conditionAccentColor(condicion: String?): Color {
    val text = condicion?.lowercase(Locale.ROOT).orEmpty()
    return when {
        "tormenta" in text -> Color(0xFF7C3AED)
        "nieve" in text || "granizo" in text -> Color(0xFF0284C7)
        "lluvia" in text || "llovizna" in text || "chubasco" in text -> Color(0xFF2563EB)
        "nublado" in text || "niebla" in text -> Color(0xFF64748B)
        else -> Color(0xFFD97706)
    }
}
