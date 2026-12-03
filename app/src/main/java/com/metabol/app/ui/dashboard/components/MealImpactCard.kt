package com.metabol.app.ui.dashboard.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metabol.app.domain.model.FoodItem
import com.metabol.app.domain.model.ImpactLevel
import com.metabol.app.domain.model.Meal
import com.metabol.app.domain.model.MetabolicMetrics
import com.metabol.app.domain.model.NutritionSource
import com.metabol.app.ui.theme.Metabol
import com.metabol.app.ui.theme.MetabolText
import com.metabol.app.ui.theme.Shape
import com.metabol.app.ui.theme.Spacing
import com.metabol.app.ui.theme.color

/** Classificação do IG: ≤ 55 baixo, 56–69 médio, ≥ 70 alto. */
fun glycemicIndexLevel(gi: Double): ImpactLevel = when {
    gi <= 55 -> ImpactLevel.LOW
    gi < 70 -> ImpactLevel.MODERATE
    else -> ImpactLevel.HIGH
}

/** Seção "Última refeição": calorias, macros, índices glicêmicos, impacto insulínico e alimentos. */
@Composable
fun MealImpactCard(meal: Meal, modifier: Modifier = Modifier, title: String? = "Última refeição") {
    val m = meal.metrics
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.l)) {
        Group(contentPadding = Spacing.l) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(TabIcons.Meal, m.insulinImpact.color())
                Spacer(Modifier.width(Spacing.s))
                Column(Modifier.weight(1f)) {
                    Text(
                        meal.rawInput.replaceFirstChar { it.uppercase() },
                        style = MetabolText.headline,
                        color = Metabol.colors.label,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        if (title != null) "$title · ${formatDayTime(meal.timestamp)}" else formatDayTime(meal.timestamp),
                        style = MetabolText.footnote,
                        color = Metabol.colors.secondaryLabel,
                    )
                }
            }
            Spacer(Modifier.height(Spacing.l))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
                    Text(m.totalKcal.fmt0(), style = MetabolText.numeralLarge, fontWeight = FontWeight.Bold, color = Metabol.colors.label)
                    Text(
                        " kcal",
                        style = MetabolText.title3,
                        color = Metabol.colors.secondaryLabel,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                if (m.isFastingSafe) Pill("Não quebra o jejum", Metabol.colors.green)
            }
            Spacer(Modifier.height(Spacing.m))
            MacroBar(m)
        }

        val hasCarbs = m.netCarbs > 0
        val giLevel = if (hasCarbs) glycemicIndexLevel(m.averageGlycemicIndex) else null
        StatGrid(
            tiles = listOf(
                { mod -> StatTile(TabIcons.Bolt, m.glycemicLoadLevel.color(), m.glycemicLoad.fmt1(), "Carga glicêmica · ${m.glycemicLoadLevel.label.lowercase()}", mod) },
                { mod ->
                    StatTile(
                        TabIcons.Analysis, giLevel?.color() ?: Metabol.colors.secondaryLabel,
                        if (hasCarbs) m.averageGlycemicIndex.fmt0() else "—",
                        if (giLevel != null) "IG médio · ${giLevel.label.lowercase()}" else "IG médio · sem carboidratos", mod,
                    )
                },
                { mod -> StatTile(TabIcons.Drop, m.insulinImpact.color(), m.insulinLoad.fmt0(), "Carga insulinêmica · ${m.insulinImpact.label.lowercase()}", mod, highlighted = true) },
                { mod -> StatTile(TabIcons.Protein, Metabol.colors.protein, "${m.protein.fmt0()} g", "Proteína", mod) },
            ),
        )

        GroupSection(title = "Impacto insulínico", contentPadding = Spacing.l) {
            InsulinImpactMeter(m)
        }

        GroupSection(
            title = "Alimentos",
            trailing = if (meal.items.size == 1) "1 item" else "${meal.items.size} itens",
            contentPadding = 0.dp,
        ) {
            meal.items.forEachIndexed { i, item ->
                if (i > 0) Hairline(startInset = Spacing.rowInset)
                FoodRow(item)
            }
        }
    }
}

/** Barra empilhada de calorias por macronutriente + legenda em gramas. */
@Composable
fun MacroBar(m: MetabolicMetrics) {
    val c = Metabol.colors
    val total = (m.carbKcal + m.proteinKcal + m.fatKcal).coerceAtLeast(1.0)
    val parts = listOf(
        Triple("Carboidratos", m.carbs, c.carbs) to m.carbKcal / total,
        Triple("Proteínas", m.protein, c.protein) to m.proteinKcal / total,
        Triple("Gorduras", m.fat, c.fat) to m.fatKcal / total,
    )
    Row(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(Shape.capsule)
            .background(c.fill),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        parts.forEach { (info, share) ->
            if (share > 0.005) Box(Modifier.weight(share.toFloat()).fillMaxHeight().background(info.third))
        }
    }
    Spacer(Modifier.height(Spacing.s))
    Row(Modifier.fillMaxWidth()) {
        parts.forEach { (info, share) ->
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Dot(info.third, size = 6.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(info.first, style = MetabolText.caption1, color = c.secondaryLabel, maxLines = 1)
                }
                Text(
                    "${info.second.fmt1()} g",
                    style = MetabolText.headline.copy(fontFeatureSettings = "tnum"),
                    color = c.label,
                )
                Text("${(share * 100).fmt0()}% das kcal", style = MetabolText.caption1, color = c.secondaryLabel)
            }
        }
    }
}

/**
 * Medidor de impacto insulínico (baixo → alto) com marcador animado, a carga
 * insulinêmica estimada e a decomposição carboidrato × proteína/laticínios.
 */
@Composable
fun InsulinImpactMeter(m: MetabolicMetrics) {
    val c = Metabol.colors
    val score by animateFloatAsState(m.insulinScore, label = "insulinScore")
    val level = m.insulinImpact

    Column {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text("Índice insulinêmico estimado", style = MetabolText.headline, color = c.label)
                Text("Pico de insulina previsto", style = MetabolText.footnote, color = c.secondaryLabel)
            }
            Text(level.label, style = MetabolText.subheadline, fontWeight = FontWeight.SemiBold, color = level.color())
        }
        Spacer(Modifier.height(Spacing.m))

        val knob = 20.dp
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(knob)
                .semantics { contentDescription = "Impacto insulínico ${level.label.lowercase()}" },
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(Shape.capsule)
                    .background(Brush.horizontalGradient(listOf(c.impactLow, c.impactModerate, c.impactHigh))),
            )
            Box(
                Modifier
                    .offset(x = (maxWidth - knob) * score)
                    .size(knob)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(0.5.dp, Color.Black.copy(alpha = 0.08f), CircleShape),
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            ImpactLevel.entries.forEach {
                Text(
                    it.label,
                    modifier = Modifier.weight(1f),
                    style = MetabolText.caption1,
                    color = if (it == level) c.label else c.tertiaryLabel,
                    fontWeight = if (it == level) FontWeight.SemiBold else FontWeight.Normal,
                    textAlign = when (it) {
                        ImpactLevel.LOW -> TextAlign.Start
                        ImpactLevel.MODERATE -> TextAlign.Center
                        ImpactLevel.HIGH -> TextAlign.End
                    },
                )
            }
        }
        Spacer(Modifier.height(Spacing.s))
        Text(
            "Carga insulinêmica ≈ ${m.insulinLoad.fmt0()} g-equivalentes de glicose — resposta comparável " +
                "a ingerir ${m.insulinLoad.fmt0()} g de glicose pura.",
            style = MetabolText.footnote,
            color = c.secondaryLabel,
        )

        if (m.carbDrivenShare + m.proteinDrivenShare > 0f) {
            Spacer(Modifier.height(Spacing.m))
            Text("Origem do estímulo", style = MetabolText.footnote, color = c.secondaryLabel)
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth().height(6.dp).clip(Shape.capsule),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (m.carbDrivenShare > 0f) Box(Modifier.weight(m.carbDrivenShare).fillMaxHeight().background(c.carbs))
                if (m.proteinDrivenShare > 0f) Box(Modifier.weight(m.proteinDrivenShare).fillMaxHeight().background(c.protein))
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Dot(c.carbs, size = 6.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    "Carboidratos ${(m.carbDrivenShare * 100).toInt()}%",
                    style = MetabolText.caption1, color = c.secondaryLabel, modifier = Modifier.weight(1f),
                )
                Dot(c.protein, size = 6.dp)
                Spacer(Modifier.width(6.dp))
                Text("Proteínas e laticínios ${(m.proteinDrivenShare * 100).toInt()}%", style = MetabolText.caption1, color = c.secondaryLabel)
            }
        }

        val note = when {
            m.hasDairy && m.insulinImpact != ImpactLevel.LOW ->
                "Laticínios elevam a insulina além do que o IG sugere: proteínas do soro e incretinas " +
                    "potencializam a secreção (ex.: pão de queijo = polvilho de IG alto + queijo insulinogênico)."
            m.insulinImpact == ImpactLevel.HIGH ->
                "Refeição de alto impacto: o retorno à queima de gordura tende a demorar mais — o cronômetro já considera isso."
            else -> null
        }
        if (note != null) {
            Spacer(Modifier.height(Spacing.m))
            InfoNote(note)
        }
    }
}

@Composable
private fun FoodRow(item: FoodItem) {
    val c = Metabol.colors
    val hasCarbs = item.netCarbs >= 1
    ListRow(Modifier.padding(horizontal = Spacing.rowInset, vertical = Spacing.s)) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.name, style = MetabolText.body, color = c.label, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                if (item.source == NutritionSource.AI) {
                    Spacer(Modifier.width(6.dp))
                    Text("IA", style = MetabolText.caption2, fontWeight = FontWeight.SemiBold, color = c.blue)
                }
            }
            Text(
                "${item.quantityLabel} · C ${item.carbs.fmt0()} g · P ${item.protein.fmt0()} g · G ${item.fat.fmt0()} g",
                style = MetabolText.footnote,
                color = c.secondaryLabel,
            )
        }
        Spacer(Modifier.width(Spacing.s))
        Column(horizontalAlignment = Alignment.End) {
            Text("${item.kcal.fmt0()} kcal", style = MetabolText.subheadline.copy(fontFeatureSettings = "tnum"), color = c.label)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (hasCarbs) {
                    Dot(glycemicIndexLevel(item.glycemicIndex.toDouble()).color(), size = 6.dp)
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    if (hasCarbs) "IG ${item.glycemicIndex} · CG ${item.glycemicLoad.fmt1()}" else "II ${item.insulinIndex}",
                    style = MetabolText.caption1,
                    color = c.secondaryLabel,
                )
            }
        }
    }
}
