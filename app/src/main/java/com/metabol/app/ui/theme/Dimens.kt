package com.metabol.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Espaçamento em grade de 4 pt. Use estes valores em vez de números soltos. */
object Spacing {
    val xxs = 4.dp
    val xs = 8.dp
    val s = 12.dp
    val m = 16.dp
    val l = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 44.dp

    /** Margem lateral da tela (iOS: 16 pt; telas largas: 20 pt). */
    val screenGutter = 16.dp
    val screenGutterWide = 24.dp

    /** Espaço entre seções de uma lista agrupada. */
    val section = 32.dp

    /** Recuo do texto dentro de um grupo (também é o recuo do separador). */
    val rowInset = 16.dp

    /** Padding interno: cartão principal 24, cartão padrão 16. */
    val cardHero = 24.dp
    val card = 16.dp
}

/** Geometria: raios e tamanhos mínimos. */
object Shape {
    /** Cartão padrão (padding 16). */
    val group = RoundedCornerShape(16.dp)
    /** Cartão principal e folhas (padding 24). */
    val hero = RoundedCornerShape(24.dp)
    /** Controles: campo de texto, botão. */
    val control = RoundedCornerShape(16.dp)
    /** Peças pequenas: tile de métrica, nota. */
    val small = RoundedCornerShape(12.dp)
    val capsule = RoundedCornerShape(percent = 50)
    /** Alerta modal. */
    val alert = RoundedCornerShape(24.dp)
}

object Size {
    /** Área mínima de toque (HIG: 44 × 44 pt). */
    val minTouch = 44.dp
    val buttonHeight = 52.dp
    val rowMinHeight = 44.dp
    val icon = 20.dp
    val iconSmall = 16.dp
    val hairline = 0.5.dp
    /** Quadrado tingido que envolve ícones em cartões e linhas. */
    val iconTile = 44.dp
}
