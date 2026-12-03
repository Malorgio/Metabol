package com.metabol.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.metabol.app.domain.model.ImpactLevel
import com.metabol.app.domain.model.MetabolicPhase

/**
 * Paleta semântica do Metabol, inspirada nas cores de sistema da Apple (HIG).
 *
 * Regras de uso:
 * - Componentes nunca usam valores hexadecimais diretamente: sempre um papel desta paleta.
 * - Hierarquia de texto vem de `label` → `secondaryLabel` → `tertiaryLabel`, não de tamanhos extras.
 * - Cor comunica significado (fase, impacto, macro). Texto comum e ícones neutros ficam em tons de cinza.
 * - `accent` é a única cor de ação (botões, links, cursor). Não é usada para decorar títulos.
 */
@Immutable
data class MetabolPalette(
    val isDark: Boolean,

    // Fundos (modelo "grouped" do iOS: fundo da tela + grupos elevados)
    val background: Color,
    val groupedSurface: Color,
    /** Preenchimento de controles dentro de um grupo (campo de texto, chips, trilhos). */
    val fill: Color,
    val fillSecondary: Color,
    val separator: Color,

    // Texto
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,

    // Ação
    val accent: Color,
    val onAccent: Color,
    val destructive: Color,

    // Cores de sistema (significado)
    val green: Color,
    val yellow: Color,
    val orange: Color,
    val red: Color,
    val teal: Color,
    val blue: Color,
    val indigo: Color,
    val purple: Color,
    val pink: Color,
) {
    // Macronutrientes
    val carbs: Color get() = yellow
    val protein: Color get() = teal
    val fat: Color get() = pink

    // Impacto
    val impactLow: Color get() = green
    val impactModerate: Color get() = orange
    val impactHigh: Color get() = red
}

val LightPalette = MetabolPalette(
    isDark = false,
    background = Color(0xFFF2F2F7),
    groupedSurface = Color(0xFFFFFFFF),
    fill = Color(0x1F767680),
    fillSecondary = Color(0x14747480),
    separator = Color(0x4A3C3C43),
    label = Color(0xFF000000),
    secondaryLabel = Color(0x993C3C43),
    tertiaryLabel = Color(0x4D3C3C43),
    accent = Color(0xFF248A3D),
    onAccent = Color(0xFFFFFFFF),
    destructive = Color(0xFFFF3B30),
    green = Color(0xFF34C759),
    yellow = Color(0xFFD9A400),
    orange = Color(0xFFFF9500),
    red = Color(0xFFFF3B30),
    teal = Color(0xFF30B0C7),
    blue = Color(0xFF007AFF),
    indigo = Color(0xFF5856D6),
    purple = Color(0xFFAF52DE),
    pink = Color(0xFFFF2D55),
)

val DarkPalette = MetabolPalette(
    isDark = true,
    background = Color(0xFF000000),
    groupedSurface = Color(0xFF1C1C1E),
    fill = Color(0x3D767680),
    fillSecondary = Color(0x29767680),
    separator = Color(0x99545458),
    label = Color(0xFFFFFFFF),
    secondaryLabel = Color(0x99EBEBF5),
    tertiaryLabel = Color(0x4DEBEBF5),
    accent = Color(0xFF30D158),
    onAccent = Color(0xFF000000),
    destructive = Color(0xFFFF453A),
    green = Color(0xFF30D158),
    yellow = Color(0xFFFFD60A),
    orange = Color(0xFFFF9F0A),
    red = Color(0xFFFF453A),
    teal = Color(0xFF40C8E0),
    blue = Color(0xFF0A84FF),
    indigo = Color(0xFF5E5CE6),
    purple = Color(0xFFBF5AF2),
    pink = Color(0xFFFF375F),
)

val LocalMetabolPalette = staticCompositionLocalOf { DarkPalette }

/** Atalho: `Metabol.colors.label`. */
object Metabol {
    val colors: MetabolPalette
        @Composable @ReadOnlyComposable get() = LocalMetabolPalette.current
}

@Composable
@ReadOnlyComposable
fun ImpactLevel.color(): Color = when (this) {
    ImpactLevel.LOW -> Metabol.colors.impactLow
    ImpactLevel.MODERATE -> Metabol.colors.impactModerate
    ImpactLevel.HIGH -> Metabol.colors.impactHigh
}

@Composable
@ReadOnlyComposable
fun MetabolicPhase.color(): Color = when (this) {
    MetabolicPhase.DIGESTION -> Metabol.colors.orange
    MetabolicPhase.GLUCOSE_DROP -> Metabol.colors.yellow
    MetabolicPhase.FAT_BURNING -> Metabol.colors.green
    MetabolicPhase.KETOSIS -> Metabol.colors.indigo
}
