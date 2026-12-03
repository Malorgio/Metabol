package com.metabol.desktop

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Ícone do app (mesmo desenho do ícone Android): anel de progresso + raio. */
val MetabolAppIcon: ImageVector by lazy {
    ImageVector.Builder("Metabol", 108.dp, 108.dp, 108f, 108f)
        .addPath(addPathNodes("M54,8 A46,46 0 1,1 53.99,8 Z"), fill = SolidColor(Color(0xFF000000)))
        .addPath(
            addPathNodes("M54,30 A24,24 0 1,1 53.99,30"),
            stroke = SolidColor(Color(0xFF3A3A3C)), strokeLineWidth = 6f,
        )
        .addPath(
            addPathNodes("M54,30 A24,24 0 0,1 78,54 A24,24 0 0,1 54,78"),
            stroke = SolidColor(Color(0xFF30D158)), strokeLineWidth = 6f, strokeLineCap = StrokeCap.Round,
        )
        .addPath(addPathNodes("M57,40 L45,57 L53,57 L50,68 L63,50 L55,50 Z"), fill = SolidColor(Color(0xFF30D158)))
        .build()
}
