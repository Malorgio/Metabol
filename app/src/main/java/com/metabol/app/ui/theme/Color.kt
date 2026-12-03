package com.metabol.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.metabol.app.domain.model.ImpactLevel
import com.metabol.app.domain.model.MetabolicPhase

/**
 * Paleta semântica do Metabol.
 *
 * Visual: superfícies claras levemente lavanda, cartões brancos com sombra suave e um único
 * acento violeta (com degradê para rosa nos anéis e gráficos). No escuro, fundo azul-noite
 * quase preto e cartões elevados por tom, sem sombra.
 *
 * Regras de uso:
 * - Componentes nunca usam valores hexadecimais diretamente: sempre um papel desta paleta.
 * - Hierarquia de texto vem de `label` → `secondaryLabel` → `tertiaryLabel`.
 * - Cor comunica significado (fase, impacto, macro). `accent` é a cor de ação e de destaque.
 */
@Immutable
data class MetabolPalette(
    val isDark: Boolean,

    // Fundos
    val background: Color,
    val groupedSurface: Color,
    /** Preenchimento de controles (campo de texto, trilho de segmentos, chips). */
    val fill: Color,
    val fillSecondary: Color,
    val separator: Color,
    /** Cor da sombra suave dos cartões (transparente no modo escuro). */
    val shadow: Color,

    // Texto
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,

    // Ação
    /** Acento para preenchimentos e gráficos (anel, barras, ícones). Não usar como cor de texto pequeno. */
    val accent: Color,
    /** Acento com contraste AA (≥ 4,5:1): textos, links e fundo do botão principal. */
    val accentText: Color,
    /** Fim do degradê do acento (anéis, barras). */
    val accentEnd: Color,
    /** Fundo tingido do acento: chip selecionado, botão secundário, ícones em quadrado. */
    val accentSoft: Color,
    val onAccent: Color,
    val destructive: Color,

    // Cores de significado
    val green: Color,
    val yellow: Color,
    val orange: Color,
    val red: Color,
    val teal: Color,
    val blue: Color,
    val indigo: Color,
    val purple: Color,
    val pink: Color,

    // Versões de texto das cores de significado (contraste AA sobre o cartão e o fundo)
    val greenText: Color,
    val yellowText: Color,
    val orangeText: Color,
    val redText: Color,
    val tealText: Color,
    val pinkText: Color,
) {
    /**
     * Cor legível para texto a partir de uma cor de significado. As cores vivas (verde, laranja…)
     * ficam para pontos, ícones e barras; o texto usa a versão escurecida (no claro) desta tabela.
     */
    fun readable(c: Color): Color = when (c) {
        green -> greenText
        yellow -> yellowText
        orange -> orangeText
        red, destructive -> redText
        teal -> tealText
        pink -> pinkText
        accent, purple, indigo -> accentText
        else -> c
    }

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
    background = Color(0xFFF5F3FC),
    groupedSurface = Color(0xFFFFFFFF),
    fill = Color(0xFFEFECF9),
    fillSecondary = Color(0xFFF6F4FC),
    separator = Color(0xFFECE9F4),
    shadow = Color(0x2E6E56CF),
    label = Color(0xFF1D1B2C),
    secondaryLabel = Color(0xFF6E6A85),
    tertiaryLabel = Color(0xFFBDB9CE),
    accent = Color(0xFF8B6CF0),
    accentText = Color(0xFF6D4FE0),
    accentEnd = Color(0xFFE989D6),
    accentSoft = Color(0xFFF0EBFE),
    onAccent = Color(0xFFFFFFFF),
    destructive = Color(0xFFF0506E),
    green = Color(0xFF2FBF71),
    yellow = Color(0xFFF2B233),
    orange = Color(0xFFFF9447),
    red = Color(0xFFF0506E),
    teal = Color(0xFF2EB8CC),
    blue = Color(0xFF4F7CFF),
    indigo = Color(0xFF6A5CF5),
    purple = Color(0xFF8B6CF0),
    pink = Color(0xFFEC6FB4),
    greenText = Color(0xFF1B7F4B),
    yellowText = Color(0xFF8A6100),
    orangeText = Color(0xFFA6520B),
    redText = Color(0xFFC2264B),
    tealText = Color(0xFF0E7C8C),
    pinkText = Color(0xFFB8336F),
)

val DarkPalette = MetabolPalette(
    isDark = true,
    background = Color(0xFF0C0C15),
    groupedSurface = Color(0xFF181826),
    fill = Color(0xFF262637),
    fillSecondary = Color(0xFF1F1F2F),
    separator = Color(0xFF2A2A3C),
    shadow = Color(0x00000000),
    label = Color(0xFFF7F6FB),
    secondaryLabel = Color(0xFFA9A6BE),
    tertiaryLabel = Color(0xFF5C5A72),
    accent = Color(0xFFA084FF),
    accentText = Color(0xFFB9A6FF),
    accentEnd = Color(0xFFEE92DC),
    accentSoft = Color(0xFF2B2548),
    onAccent = Color(0xFFFFFFFF),
    destructive = Color(0xFFFF6482),
    green = Color(0xFF3DD68C),
    yellow = Color(0xFFFFC94D),
    orange = Color(0xFFFFA05C),
    red = Color(0xFFFF6482),
    teal = Color(0xFF45CEE0),
    blue = Color(0xFF6A90FF),
    indigo = Color(0xFF8577FF),
    purple = Color(0xFFA084FF),
    pink = Color(0xFFF285C4),
    greenText = Color(0xFF3DD68C),
    yellowText = Color(0xFFFFC94D),
    orangeText = Color(0xFFFFA05C),
    redText = Color(0xFFFF8099),
    tealText = Color(0xFF45CEE0),
    pinkText = Color(0xFFF285C4),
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

/** Cor de texto (AA) para um nível de impacto. */
@Composable
@ReadOnlyComposable
fun ImpactLevel.textColor(): Color = Metabol.colors.readable(color())

@Composable
@ReadOnlyComposable
fun MetabolicPhase.textColor(): Color = Metabol.colors.readable(color())

@Composable
@ReadOnlyComposable
fun MetabolicPhase.color(): Color = when (this) {
    MetabolicPhase.DIGESTION -> Metabol.colors.orange
    MetabolicPhase.GLUCOSE_DROP -> Metabol.colors.yellow
    MetabolicPhase.FAT_BURNING -> Metabol.colors.green
    MetabolicPhase.KETOSIS -> Metabol.colors.purple
}
