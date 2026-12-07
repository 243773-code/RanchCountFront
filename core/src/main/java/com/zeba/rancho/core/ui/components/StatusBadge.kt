package com.zeba.rancho.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.zeba.rancho.core.model.EstadoBovino

/** Colores (contenedor, texto) por estado del bovino. CARGADA naranja, LACTANDO verde, VACIA azul. */
@Composable
fun EstadoBovino.palette(): Pair<Color, Color> {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (dark) {
        when (this) {
            EstadoBovino.CARGADA -> Color(0xFF4A2A0A) to Color(0xFFFFB74D)
            EstadoBovino.LACTANDO -> Color(0xFF14412A) to Color(0xFF7FD6A2)
            EstadoBovino.VACIA -> Color(0xFF0F3558) to Color(0xFF7CB9F2)
            EstadoBovino.ENGORDA -> Color(0xFF4A3D0A) to Color(0xFFFFD54F)
            EstadoBovino.SEMENTAL -> Color(0xFF3A1F55) to Color(0xFFCE93D8)
            EstadoBovino.VENDIDO -> Color(0xFF2B3330) to Color(0xFFB0BEC5)
            EstadoBovino.BAJA -> Color(0xFF5A1D12) to Color(0xFFFF8A75)
        }
    } else {
        when (this) {
            EstadoBovino.CARGADA -> Color(0xFFFFE8CC) to Color(0xFFC25100)
            EstadoBovino.LACTANDO -> Color(0xFFD3F2DF) to Color(0xFF16703E)
            EstadoBovino.VACIA -> Color(0xFFD6E9FB) to Color(0xFF1558A0)
            EstadoBovino.ENGORDA -> Color(0xFFFFF3C4) to Color(0xFF8A6A00)
            EstadoBovino.SEMENTAL -> Color(0xFFEBD8F3) to Color(0xFF6A2C8A)
            EstadoBovino.VENDIDO -> Color(0xFFE6EAE8) to Color(0xFF4A5550)
            EstadoBovino.BAJA -> Color(0xFFFFDAD3) to Color(0xFFA32A14)
        }
    }
}

@Composable
fun StatusBadge(estado: EstadoBovino, modifier: Modifier = Modifier) {
    val (container, content) = estado.palette()
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(container)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(content)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = estado.displayName.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = content
        )
    }
}
