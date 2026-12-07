package com.zeba.rancho.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Paleta RanchCount: verde rancho limpio + rojo focal + lienzo crema cálido
val RanchGreen = Color(0xFF2E8540)
val RanchGreenDark = Color(0xFF1F632E)
val RanchRed = Color(0xFFD93829)
val CreamCanvas = Color(0xFFF4F5F0)
val StatusStripBg = Color(0xFFE9ECE6)

// Paleta de marca: verde musgo + ámbar sol
val Moss950 = Color(0xFF071A11)
val Moss900 = Color(0xFF0C2B1C)
val Moss800 = Color(0xFF123F29)
val Moss700 = Color(0xFF1A5C3B)
val Moss600 = Color(0xFF218049)
val Moss500 = Color(0xFF2E9D5F)
val Moss400 = Color(0xFF55BE80)
val Moss200 = Color(0xFFA9E5C2)
val Moss100 = Color(0xFFD8F4E3)
val Moss50 = Color(0xFFEFFAF3)

val Sun600 = Color(0xFFC98A0B)
val Sun500 = Color(0xFFF2A81D)
val Sun200 = Color(0xFFFFD98A)
val Sun100 = Color(0xFFFFEDC2)

val Sky600 = Color(0xFF1F6FB5)
val Sky100 = Color(0xFFD6E9FB)

val Ember600 = Color(0xFFD9482F)
val Ember100 = Color(0xFFFFDAD3)

/** Colores semánticos adicionales a los que ofrece Material 3. */
@Immutable
data class RanchoExtras(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val income: Color,
    val expense: Color,
    val outlineSoft: Color,
    val heroGradient: List<Color>,
    val isDark: Boolean
)

val LightExtras = RanchoExtras(
    success = Moss600,
    onSuccess = Color.White,
    successContainer = Moss100,
    onSuccessContainer = Moss900,
    warning = Color(0xFFB26A00),
    onWarning = Color.White,
    warningContainer = Sun100,
    onWarningContainer = Color(0xFF4A2D00),
    danger = Ember600,
    dangerContainer = Ember100,
    onDangerContainer = Color(0xFF5A1409),
    info = Sky600,
    infoContainer = Sky100,
    onInfoContainer = Color(0xFF0B2F52),
    income = Moss500,
    expense = Ember600,
    outlineSoft = Color(0xFFE1E7DE),
    heroGradient = listOf(RanchGreenDark, RanchGreen, Color(0xFF399A4E)),
    isDark = false
)

val DarkExtras = RanchoExtras(
    success = Moss400,
    onSuccess = Moss950,
    successContainer = Color(0xFF14412A),
    onSuccessContainer = Moss100,
    warning = Color(0xFFFFB74D),
    onWarning = Color(0xFF3A2300),
    warningContainer = Color(0xFF4A3000),
    onWarningContainer = Sun100,
    danger = Color(0xFFFF8A75),
    dangerContainer = Color(0xFF5A1D12),
    onDangerContainer = Ember100,
    info = Color(0xFF7CB9F2),
    infoContainer = Color(0xFF0F3558),
    onInfoContainer = Sky100,
    income = Moss400,
    expense = Color(0xFFFF8A75),
    outlineSoft = Color(0xFF26332B),
    heroGradient = listOf(Moss950, Moss900, Moss800),
    isDark = true
)
