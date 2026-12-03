package com.metabol.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Escala tipográfica baseada nos estilos dinâmicos do iOS (Large Title → Caption 2).
 *
 * Usa a fonte do sistema (Roboto no Android, SF no macOS, Segoe no Windows): o que dá a
 * sensação "nativa" é a escala, o peso e o espaçamento, não uma fonte importada.
 * Números usam algarismos tabulares (`tnum`) para não "pularem" quando mudam.
 */
@Immutable
data class MetabolTextStyles(
    val largeTitle: TextStyle,
    val title1: TextStyle,
    val title2: TextStyle,
    val title3: TextStyle,
    val headline: TextStyle,
    val body: TextStyle,
    val callout: TextStyle,
    val subheadline: TextStyle,
    val footnote: TextStyle,
    val caption1: TextStyle,
    val caption2: TextStyle,
    /** Números grandes de destaque (cronômetro, kcal). */
    val numeralLarge: TextStyle,
    val numeralMedium: TextStyle,
)

private const val TABULAR = "tnum"

/*
 * Escala enxuta (5 tamanhos de texto + 2 numéricos), alturas de linha em múltiplos de 4:
 * Display 48/56 (cronômetro) · KPI 32/40 · Título 28/34 · Seção 20/28 · Corpo 17/24 ·
 * Apoio 15/20 · Legenda 13/18. Nada abaixo de 12 sp.
 */
val MetabolText = MetabolTextStyles(
    largeTitle = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.01.em),
    title1 = TextStyle(fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = TABULAR),
    title2 = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
    title3 = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    headline = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.01).em),
    body = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, letterSpacing = (-0.01).em),
    callout = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.01).em),
    subheadline = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.01).em),
    footnote = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    caption1 = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    caption2 = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    numeralLarge = TextStyle(
        fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold,
        letterSpacing = (-0.01).em, fontFeatureSettings = TABULAR,
    ),
    numeralMedium = TextStyle(
        fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.01).em, fontFeatureSettings = TABULAR,
    ),
)

/** Cronômetro do jejum (Display 48/56). */
val TimerDisplay = TextStyle(fontSize = 48.sp, lineHeight = 56.sp, fontWeight = FontWeight.Medium, letterSpacing = (-0.02).em, fontFeatureSettings = TABULAR)

val LocalMetabolText = staticCompositionLocalOf { MetabolText }

/** Mapeia a escala para o Material 3, para que componentes padrão (diálogos, snackbar) combinem. */
val MetabolTypography = Typography(
    displaySmall = MetabolText.largeTitle,
    headlineMedium = MetabolText.title1,
    headlineSmall = MetabolText.title2,
    titleLarge = MetabolText.title3,
    titleMedium = MetabolText.headline,
    titleSmall = MetabolText.subheadline.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = MetabolText.body,
    bodyMedium = MetabolText.subheadline,
    bodySmall = MetabolText.footnote,
    labelLarge = MetabolText.callout.copy(fontWeight = FontWeight.SemiBold),
    labelMedium = MetabolText.footnote,
    labelSmall = MetabolText.caption1,
)

/** Mantido por compatibilidade: estilo do cronômetro. */
val TimerTextStyle = MetabolText.numeralMedium
