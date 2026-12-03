package com.metabol.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private fun MetabolPalette.toMaterial() = if (isDark) {
    darkColorScheme(
        primary = accent, onPrimary = onAccent,
        primaryContainer = accent.copy(alpha = 0.18f), onPrimaryContainer = accent,
        secondary = blue, onSecondary = Color.White,
        tertiary = indigo,
        background = background, onBackground = label,
        surface = groupedSurface, onSurface = label,
        surfaceVariant = groupedSurface, onSurfaceVariant = secondaryLabel,
        surfaceContainerLowest = background,
        surfaceContainerLow = groupedSurface,
        surfaceContainer = groupedSurface,
        surfaceContainerHigh = Color(0xFF2C2C2E),
        surfaceContainerHighest = Color(0xFF3A3A3C),
        inverseSurface = Color(0xFFF2F2F7), inverseOnSurface = Color.Black,
        outline = separator, outlineVariant = separator,
        error = destructive, onError = Color.White,
        scrim = Color.Black.copy(alpha = 0.5f),
    )
} else {
    lightColorScheme(
        primary = accent, onPrimary = onAccent,
        primaryContainer = accent.copy(alpha = 0.14f), onPrimaryContainer = accent,
        secondary = blue, onSecondary = Color.White,
        tertiary = indigo,
        background = background, onBackground = label,
        surface = groupedSurface, onSurface = label,
        surfaceVariant = groupedSurface, onSurfaceVariant = secondaryLabel,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = groupedSurface,
        surfaceContainer = groupedSurface,
        surfaceContainerHigh = Color(0xFFF2F2F7),
        surfaceContainerHighest = Color(0xFFE5E5EA),
        inverseSurface = Color(0xFF1C1C1E), inverseOnSurface = Color.White,
        outline = separator, outlineVariant = separator,
        error = destructive, onError = Color.White,
        scrim = Color.Black.copy(alpha = 0.3f),
    )
}

private val MetabolShapes = Shapes(
    extraSmall = Shape.small,
    small = Shape.small,
    medium = Shape.control,
    large = Shape.group,
    extraLarge = Shape.alert,
)

/**
 * Tema do Metabol. Segue o modo claro/escuro do sistema, como um app nativo.
 * Acesse os tokens com `Metabol.colors`, `MetabolText`, `Spacing`, `Shape` e `Size`.
 */
@Composable
fun MetabolTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    CompositionLocalProvider(
        LocalMetabolPalette provides palette,
        LocalMetabolText provides MetabolText,
    ) {
        MaterialTheme(
            colorScheme = palette.toMaterial(),
            typography = MetabolTypography,
            shapes = MetabolShapes,
            content = content,
        )
    }
}
