package com.metabol.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkFitnessScheme = darkColorScheme(
    primary = MetabolColors.Primary,
    onPrimary = MetabolColors.OnPrimary,
    primaryContainer = MetabolColors.Primary.copy(alpha = 0.18f),
    onPrimaryContainer = MetabolColors.Primary,
    secondary = MetabolColors.Secondary,
    onSecondary = MetabolColors.Background,
    tertiary = MetabolColors.Tertiary,
    background = MetabolColors.Background,
    onBackground = MetabolColors.OnSurface,
    surface = MetabolColors.Surface,
    onSurface = MetabolColors.OnSurface,
    surfaceVariant = MetabolColors.SurfaceHigh,
    onSurfaceVariant = MetabolColors.OnSurfaceMuted,
    surfaceContainer = MetabolColors.Surface,
    surfaceContainerHigh = MetabolColors.SurfaceHigh,
    surfaceContainerHighest = MetabolColors.SurfaceHighest,
    outline = MetabolColors.Outline,
    outlineVariant = MetabolColors.Outline.copy(alpha = 0.6f),
    error = MetabolColors.Error,
)

private val MetabolShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

/** Tema sempre escuro — o app é pensado para uso em academia/noite. */
@Composable
fun MetabolTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkFitnessScheme,
        typography = MetabolTypography,
        shapes = MetabolShapes,
        content = content,
    )
}
