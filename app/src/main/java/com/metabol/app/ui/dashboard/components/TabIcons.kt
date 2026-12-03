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

    // Ícones de conteúdo (cartões, estatísticas, cabeçalhos)
    val Meal: ImageVector by lazy { icon("Refeição", "M7,3 V9 A2,2 0 0,0 11,9 V3", "M9,3 V21", "M17,21 V3 C15,4.5 14.5,8 14.5,11 C14.5,12.5 15.5,13 17,13") }
    val Flame: ImageVector by lazy { icon("Chama", "M12,3 C13,6.5 17.5,8.5 17.5,14 A5.5,5.5 0 0,1 6.5,14 C6.5,11 8,9.5 9,8.5 C9.3,10.3 10.2,11.3 11.2,11.6 C10.6,8.5 11,5.5 12,3 Z") }
    val Protein: ImageVector by lazy { icon("Proteína", "M6.5,7.5 V16.5", "M17.5,7.5 V16.5", "M3.5,10 V14", "M20.5,10 V14", "M6.5,12 H17.5") }
    val Spark: ImageVector by lazy { icon("Cetose", "M12,3 L13.8,10.2 L21,12 L13.8,13.8 L12,21 L10.2,13.8 L3,12 L10.2,10.2 Z") }
    val Check: ImageVector by lazy { icon("Concluído", "M5,12.5 L10,17.5 L19,7") }
    val Bolt: ImageVector by lazy { icon("Energia", "M13,3 L5,13.5 H11.5 L10.5,21 L19,10 H12.5 Z") }
    val Clock: ImageVector by lazy { icon("Horário", "M12,3.5 A8.5,8.5 0 1,1 11.99,3.5 Z", "M12,7.5 V12 H15.5") }
    val Plus: ImageVector by lazy { icon("Adicionar", "M12,5 V19", "M5,12 H19") }
    val Back: ImageVector by lazy { icon("Voltar", "M15,5 L8,12 L15,19") }
    val Trash: ImageVector by lazy { icon("Apagar", "M4.5,7 H19.5", "M9.5,7 V4.5 H14.5 V7", "M6.5,7 L7.5,20 H16.5 L17.5,7", "M10,11 V16", "M14,11 V16") }
    val Drop: ImageVector by lazy { icon("Insulina", "M12,3.5 C12,3.5 6,10 6,14.5 A6,6 0 0,0 18,14.5 C18,10 12,3.5 12,3.5 Z") }
    val Trophy: ImageVector by lazy { icon("Recorde", "M8,4 H16 V9 A4,4 0 0,1 8,9 Z", "M8,6 H5 A3,3 0 0,0 8,10", "M16,6 H19 A3,3 0 0,1 16,10", "M12,13 V17", "M8.5,20 H15.5", "M10,17 H14 V20 H10 Z") }
    val Profile: ImageVector by lazy { icon("Perfil", "M12,4 A4,4 0 1,1 11.99,4 Z", "M4.5,20 C5.5,16 8.5,14.5 12,14.5 C15.5,14.5 18.5,16 19.5,20") }
    val Send: ImageVector by lazy { icon("Enviar", "M12,19 V5", "M6,11 L12,5 L18,11") }
    val Info: ImageVector by lazy { icon("Como calculamos", "M12,3.5 A8.5,8.5 0 1,1 11.99,3.5 Z", "M12,11 V16.5", "M12,7.6 V7.7") }
    val Chevron: ImageVector by lazy { icon("Abrir", "M9,5 L16,12 L9,19") }
    val Minus: ImageVector by lazy { icon("Diminuir", "M5,12 H19") }
    val Stop: ImageVector by lazy { icon("Encerrar", "M7,7 H17 V17 H7 Z") }
}
