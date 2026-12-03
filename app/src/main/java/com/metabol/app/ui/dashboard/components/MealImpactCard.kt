package com.metabol.app.ui.dashboard.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metabol.app.domain.model.FoodItem
import com.metabol.app.domain.model.ImpactLevel
import com.metabol.app.domain.model.Meal
import com.metabol.app.domain.model.MetabolicMetrics
import com.metabol.app.domain.model.NutritionSource
import com.metabol.app.ui.theme.MetabolColors
import com.metabol.app.ui.theme.color

/** Classificação do IG: ≤ 55 baixo, 56–69 médio, ≥ 70 alto. */
fun glycemicIndexLevel(gi: Double): ImpactLevel = when {
    gi <= 55 -> ImpactLevel.LOW
    gi < 70 -> ImpactLevel.MODERATE
    else -> ImpactLevel.HIGH
}

@Composable
fun MealImpactCard(meal: Meal, modifier: Modifier = Modifier) {
    val m = meal.metrics
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel("ÚLTIMA REFEIÇÃO")
                Spacer(Modifier.weight(1f))
                Text(
                    formatDayTime(meal.timestamp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "“${meal.rawInput}”",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(m.totalKcal.fmt0(), style = MaterialTheme.typography.displaySmall)
                Text(
                    " kcal",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
                Spacer(Modifier.weight(1f))
                if (m.isFastingSafe) {
                    Tag("Não quebra o jejum", MetabolColors.ImpactLow)
                }
            }
            Spacer(Modifier.height(12.dp))
            MacroBar(m)

            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricTile(
                    title = "IG médio",
                    value = if (m.netCarbs > 0) m.averageGlycemicIndex.fmt0() else "—",
                    level = if (m.netCarbs > 0) glycemicIndexLevel(m.averageGlycemicIndex) else null,
                    caption = "Velocidade de absorção",
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    title = "Carga glicêmica",
                    value = m.glycemicLoad.fmt1(),
                    level = m.glycemicLoadLevel,
                    caption = "IG × carbo disponível",
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(20.dp))
            InsulinImpactMeter(m)

            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(12.dp))
            meal.items.forEach { FoodRow(it) }
        }
    }
}

/** Barra empilhada de calorias por macronutriente + legenda em gramas. */
@Composable
fun MacroBar(m: MetabolicMetrics) {
    val total = (m.carbKcal + m.proteinKcal + m.fatKcal).coerceAtLeast(1.0)
    val parts = listOf(
        Triple("Carboidratos", m.carbs, MetabolColors.Carbs) to m.carbKcal / total,
        Triple("Proteínas", m.protein, MetabolColors.Protein) to m.proteinKcal / total,
        Triple("Gorduras", m.fat, MetabolColors.Fat) to m.fatKcal / total,
    )
    Row(
        Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    ) {
        parts.forEach { (info, share) ->
            if (share > 0.005) {
                Box(Modifier.weight(share.toFloat()).fillMaxHeight().background(info.third))
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Row(Modifier.fillMaxWidth()) {
        parts.forEach { (info, share) ->
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(info.third))
                    Spacer(Modifier.width(6.dp))
                    Text(info.first, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    "${info.second.fmt1()} g",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    "${(share * 100).fmt0()}% kcal",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MetricTile(title: String, value: String, level: ImpactLevel?, caption: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(14.dp),
    ) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.width(8.dp))
            level?.let { Tag(it.label, it.color()) }
        }
        Text(caption, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
    }
}

/**
 * Barra de impacto insulínico (baixo → moderado → alto) com marcador animado, a carga
 * insulinêmica estimada e a decomposição carboidrato × proteína/laticínios.
 */
@Composable
fun InsulinImpactMeter(m: MetabolicMetrics) {
    val score by animateFloatAsState(m.insulinScore, label = "insulinScore")
    val level = m.insulinImpact

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Índice Insulinêmico Estimado", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Pico de insulina previsto para a refeição",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Tag("Impacto ${level.label.lowercase()}", level.color())
        }
        Spacer(Modifier.height(12.dp))

        BoxWithConstraints(Modifier.fillMaxWidth().height(22.dp)) {
            val markerSize = 22.dp
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(MetabolColors.ImpactLow, MetabolColors.ImpactModerate, MetabolColors.ImpactHigh),
                        ),
                    ),
            )
            Box(
                Modifier
                    .offset(x = (maxWidth - markerSize) * score)
                    .size(markerSize)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(5.dp, level.color(), CircleShape),
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            ImpactLevel.entries.forEach {
                Text(
                    it.label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (it == level) it.color() else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (it == level) FontWeight.Bold else FontWeight.Normal,
                    textAlign = when (it) {
                        ImpactLevel.LOW -> androidx.compose.ui.text.style.TextAlign.Start
                        ImpactLevel.MODERATE -> androidx.compose.ui.text.style.TextAlign.Center
                        ImpactLevel.HIGH -> androidx.compose.ui.text.style.TextAlign.End
                    },
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Carga insulinêmica ≈ ${m.insulinLoad.fmt0()} g-equivalentes de glicose " +
                "(resposta comparável a ingerir ${m.insulinLoad.fmt0()} g de glicose pura).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (m.carbDrivenShare + m.proteinDrivenShare > 0f) {
            Spacer(Modifier.height(12.dp))
            Text("Origem do estímulo insulínico", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
            ) {
                if (m.carbDrivenShare > 0f) Box(Modifier.weight(m.carbDrivenShare).fillMaxHeight().background(MetabolColors.Carbs))
                if (m.proteinDrivenShare > 0f) Box(Modifier.weight(m.proteinDrivenShare).fillMaxHeight().background(MetabolColors.Protein))
            }
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth()) {
                Text(
                    "Carboidratos ${(m.carbDrivenShare * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MetabolColors.Carbs,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "Proteínas/laticínios ${(m.proteinDrivenShare * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MetabolColors.Protein,
                )
            }
        }

        if (m.hasDairy && m.insulinImpact != ImpactLevel.LOW) {
            Spacer(Modifier.height(12.dp))
            InfoNote(
                "Laticínios elevam a insulina além do que o IG sugere: proteínas do soro e incretinas " +
                    "potencializam a secreção (ex.: pão de queijo = polvilho de IG alto + queijo insulinogênico).",
            )
        } else if (m.insulinImpact == ImpactLevel.HIGH) {
            Spacer(Modifier.height(12.dp))
            InfoNote("Refeição de alto impacto: o retorno à lipólise tende a demorar mais — o cronômetro já considera isso.")
        }
    }
}

@Composable
private fun FoodRow(item: FoodItem) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                if (item.source == NutritionSource.AI) {
                    Spacer(Modifier.width(6.dp))
                    Tag("IA", MetabolColors.Secondary)
                }
            }
            Text(
                "${item.quantityLabel} · C ${item.carbs.fmt0()}g · P ${item.protein.fmt0()}g · G ${item.fat.fmt0()}g",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${item.kcal.fmt0()} kcal", style = MaterialTheme.typography.labelLarge)
            Text(
                if (item.netCarbs >= 1) "IG ${item.glycemicIndex} · CG ${item.glycemicLoad.fmt1()}" else "II ${item.insulinIndex}",
                style = MaterialTheme.typography.labelSmall,
                color = if (item.netCarbs >= 1) glycemicIndexLevel(item.glycemicIndex.toDouble()).color()
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun Tag(text: String, color: Color) {
    Text(
        text,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        style = MaterialTheme.typography.labelSmall,
        color = color,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
    )
}

@Composable
fun InfoNote(text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(12.dp),
    ) {
        Icon(Icons.Default.Info, contentDescription = null, tint = MetabolColors.Secondary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
