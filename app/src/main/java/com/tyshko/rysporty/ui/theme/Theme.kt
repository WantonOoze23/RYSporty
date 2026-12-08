package com.tyshko.rysporty.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColors = darkColorScheme(
    primary = AccentOrange,
    onPrimary = OnAccent,
    primaryContainer = AccentOrange.soft(),
    onPrimaryContainer = AccentOrange,
    secondary = AccentBlue,
    onSecondary = Color.White,
    secondaryContainer = AccentBlue.soft(),
    onSecondaryContainer = AccentBlue,
    tertiary = AccentCyan,
    onTertiary = Background,
    tertiaryContainer = AccentCyan.soft(),
    onTertiaryContainer = AccentCyan,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = Background,
    surfaceContainerLow = Surface,
    surfaceContainer = Surface,
    surfaceContainerHigh = SurfaceCard,
    surfaceContainerHighest = SurfaceHigh,
    inverseSurface = TextPrimary,
    inverseOnSurface = Background,
    outline = Outline,
    outlineVariant = Outline,
    error = ErrorRed,
    onError = Background,
    errorContainer = ErrorRed.soft(),
    onErrorContainer = ErrorRed,
    scrim = Color.Black.copy(alpha = 0.6f)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

/** The app is dark-only by design. */
@Composable
fun RYSportyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
