package com.zeba.rancho.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = RanchGreen,
    onPrimary = Color.White,
    primaryContainer = Moss100,
    onPrimaryContainer = Moss900,
    secondary = Color(0xFFB7791F),
    onSecondary = Color.White,
    secondaryContainer = Sun100,
    onSecondaryContainer = Color(0xFF4A2D00),
    tertiary = Sky600,
    onTertiary = Color.White,
    tertiaryContainer = Sky100,
    onTertiaryContainer = Color(0xFF0B2F52),
    background = CreamCanvas,
    onBackground = Color(0xFF111A14),
    surface = Color.White,
    onSurface = Color(0xFF111A14),
    surfaceVariant = Color(0xFFE7ECE4),
    onSurfaceVariant = Color(0xFF4A554D),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAF6),
    surfaceContainer = Color(0xFFF1F4EE),
    surfaceContainerHigh = StatusStripBg,
    surfaceContainerHighest = Color(0xFFE2E8DF),
    outline = Color(0xFF8A958C),
    outlineVariant = Color(0xFFD5DCD2),
    error = RanchRed,
    onError = Color.White,
    errorContainer = Ember100,
    onErrorContainer = Color(0xFF5A1409)
)

private val DarkColors = darkColorScheme(
    primary = Moss400,
    onPrimary = Moss950,
    primaryContainer = Moss800,
    onPrimaryContainer = Moss100,
    secondary = Sun200,
    onSecondary = Color(0xFF3A2300),
    secondaryContainer = Color(0xFF4A3000),
    onSecondaryContainer = Sun100,
    tertiary = Color(0xFF7CB9F2),
    onTertiary = Color(0xFF0B2F52),
    tertiaryContainer = Color(0xFF0F3558),
    onTertiaryContainer = Sky100,
    background = Color(0xFF0B110D),
    onBackground = Color(0xFFE3EAE4),
    surface = Color(0xFF121A15),
    onSurface = Color(0xFFE3EAE4),
    surfaceVariant = Color(0xFF1D2A22),
    onSurfaceVariant = Color(0xFFAAB6AD),
    surfaceContainerLowest = Color(0xFF0B110D),
    surfaceContainerLow = Color(0xFF111915),
    surfaceContainer = Color(0xFF16201A),
    surfaceContainerHigh = Color(0xFF1B2720),
    surfaceContainerHighest = Color(0xFF212F27),
    outline = Color(0xFF7C897F),
    outlineVariant = Color(0xFF2B3830),
    error = Color(0xFFFF8A75),
    onError = Color(0xFF4A0E04),
    errorContainer = Color(0xFF5A1D12),
    onErrorContainer = Ember100
)

private val RanchoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

private val LocalRanchoExtras = staticCompositionLocalOf { LightExtras }

@Composable
fun RanchoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalRanchoExtras provides if (darkTheme) DarkExtras else LightExtras) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = RanchoTypography,
            shapes = RanchoShapes,
            content = content
        )
    }
}

object RanchoTheme {
    val extras: RanchoExtras
        @Composable
        @ReadOnlyComposable
        get() = LocalRanchoExtras.current
}

/** Espacio que ocupa la barra de navegación flotante, para que el contenido no quede tapado. */
object Dimens {
    val FloatingBarHeight: Dp = 84.dp

    @Composable
    fun bottomClearance(): Dp =
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + FloatingBarHeight + 28.dp
}
