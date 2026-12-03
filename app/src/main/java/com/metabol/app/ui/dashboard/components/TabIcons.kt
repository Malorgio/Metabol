package com.metabol.app.ui.dashboard.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Ícones de linha das abas, desenhados no estilo dos SF Symbols (traço 1,8, pontas arredondadas).
 * A cor real vem do `tint` do `Icon`; o preto aqui é só o traço base.
 */
object TabIcons {
    private fun icon(name: String, vararg strokes: String, fills: List<String> = emptyList()): ImageVector {
        val b = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        strokes.forEach {
            b.addPath(
                addPathNodes(it),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        fills.forEach { b.addPath(addPathNodes(it), fill = SolidColor(Color.Black)) }
        return b.build()
    }

    /** Cronômetro: círculo + ponteiro. */
    val Fasting: ImageVector by lazy {
        icon("Jejum", "M12,3.5 A8.5,8.5 0 1,1 11.99,3.5 Z", "M12,7.5 V12 L15,14")
    }

    /** Mais dentro de um círculo. */
    val Log: ImageVector by lazy {
        icon("Registrar", "M12,3.5 A8.5,8.5 0 1,1 11.99,3.5 Z", "M12,8 V16", "M8,12 H16")
    }

    /** Barras verticais. */
    val Analysis: ImageVector by lazy {
        icon("Análise", "M5,20 V13", "M10,20 V6", "M15,20 V10", "M20,20 V4")
    }

    /** Lista com marcadores. */
    val History: ImageVector by lazy {
        icon(
            "Histórico", "M9,6.5 H20", "M9,12 H20", "M9,17.5 H20",
            fills = listOf(
                "M4.5,5.2 A1.3,1.3 0 1,1 4.49,5.2 Z",
                "M4.5,10.7 A1.3,1.3 0 1,1 4.49,10.7 Z",
                "M4.5,16.2 A1.3,1.3 0 1,1 4.49,16.2 Z",
            ),
        )
    }

    /** Livro aberto: metodologia. */
    val Method: ImageVector by lazy {
        icon(
            "Método",
            "M12,6.5 C10,5 7,4.5 3.5,5 V18.5 C7,18 10,18.5 12,20 C14,18.5 17,18 20.5,18.5 V5 C17,4.5 14,5 12,6.5 Z",
            "M12,6.5 V20",
        )
    }

    /** Linha descendente com seta: projeção de peso. */
    val Projection: ImageVector by lazy {
        icon("Projeção", "M3.5,6.5 L9.5,12.5 L13,9 L20.5,16.5", "M15,16.5 H20.5 V11")
    }
}
