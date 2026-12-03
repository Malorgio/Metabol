package com.metabol.app.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metabol.app.domain.model.Meal
import com.metabol.app.ui.theme.Metabol
import com.metabol.app.ui.theme.MetabolText
import com.metabol.app.ui.theme.Shape
import com.metabol.app.ui.theme.Size
import com.metabol.app.ui.theme.Spacing
import com.metabol.app.ui.theme.color
import java.util.Calendar

/**
 * Cartão de uma refeição: ícone tingido pela cor do impacto insulínico, descrição, horário e
 * etiquetas. Tocar abre a análise (onde fica a opção de apagar, longe de toques acidentais).
 */
@Composable
fun MealHistoryItem(
    meal: Meal,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val m = meal.metrics
    val c = Metabol.colors
    val tint = m.insulinImpact.color()
    val clickable = if (onClick != null) Modifier.clickable(onClickLabel = "Ver análise", onClick = onClick) else Modifier
    Row(
        modifier
            .fillMaxWidth()
            .softShadow(Shape.group, 12.dp)
            .clip(Shape.group)
            .background(c.groupedSurface)
            .then(clickable)
            .padding(Spacing.card),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(TabIcons.Meal, tint)
        Spacer(Modifier.width(Spacing.s))
        Column(Modifier.weight(1f)) {
            Text(
                meal.rawInput.replaceFirstChar { it.uppercase() },
                style = MetabolText.headline,
                color = c.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${formatDayTime(meal.timestamp)} · ${m.totalKcal.fmt0()} kcal",
                style = MetabolText.footnote,
                color = c.secondaryLabel,
                maxLines = 1,
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Tag("Impacto ${m.insulinImpact.label.lowercase()}", tint)
                Tag("CG ${m.glycemicLoad.fmt0()}", m.glycemicLoadLevel.color())
            }
        }
        if (onClick != null) {
            Spacer(Modifier.width(Spacing.xs))
            Icon(TabIcons.Chevron, contentDescription = null, tint = c.tertiaryLabel, modifier = Modifier.size(Size.iconSmall))
        }
    }
}

/** Etiqueta pequena tingida (como as tags "Work" / "Personal" das referências). */
@Composable
fun Tag(text: String, color: androidx.compose.ui.graphics.Color) {
    Text(
        text,
        style = MetabolText.caption1,
        fontWeight = FontWeight.Medium,
        color = Metabol.colors.readable(color),
        maxLines = 1,
        modifier = Modifier
            .clip(Shape.capsule)
            .background(color.copy(alpha = if (Metabol.colors.isDark) 0.18f else 0.12f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

/** Período do dia usado nos filtros do histórico. */
enum class DayPeriod(val label: String) {
    ANY("Todas"), MORNING("Manhã"), AFTERNOON("Tarde"), NIGHT("Noite");

    fun matches(epochMs: Long): Boolean {
        if (this == ANY) return true
        val h = Calendar.getInstance().apply { timeInMillis = epochMs }.get(Calendar.HOUR_OF_DAY)
        return when (this) {
            MORNING -> h in 5..11
            AFTERNOON -> h in 12..17
            NIGHT -> h >= 18 || h < 5
            ANY -> true
        }
    }
}

/**
 * Gráfico de barras das calorias dos últimos 7 dias (hoje à direita).
 * Barras finas com pontas arredondadas em degradê; dias sem registro aparecem como um traço.
 */
@Composable
fun WeeklyCaloriesChart(meals: List<Meal>, now: Long, modifier: Modifier = Modifier) {
    val c = Metabol.colors
    val dayMs = 86_400_000L
    val cal = Calendar.getInstance().apply {
        timeInMillis = now
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }
    val todayStart = cal.timeInMillis
    val days = (6 downTo 0).map { back ->
        val start = todayStart - back * dayMs
        val kcal = meals.filter { it.timestamp in start until start + dayMs }.sumOf { it.metrics.totalKcal }
        val label = Calendar.getInstance().apply { timeInMillis = start }.get(Calendar.DAY_OF_WEEK).let { "DSTQQSS"[it - 1].toString() }
        Triple(label, kcal, back == 0)
    }
    val max = (days.maxOf { it.second }).coerceAtLeast(1.0)
    val avg = days.filter { it.second > 0 }.map { it.second }.average().takeIf { !it.isNaN() } ?: 0.0
    Column(modifier) {
        Text(
            if (avg > 0) "Média de ${avg.kcal()} kcal nos dias com registro" else "Sem refeições nesta semana",
            style = MetabolText.subheadline,
            fontWeight = FontWeight.SemiBold,
            color = c.label,
        )
        Spacer(Modifier.height(Spacing.s))
        Row(
            Modifier
                .fillMaxWidth()
                .height(150.dp)
                .semantics { contentDescription = days.joinToString { "${it.first}: ${it.second.fmt0()} kcal" } },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEach { (label, kcal, today) ->
                Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.weight(1f).width(10.dp), contentAlignment = Alignment.BottomCenter) {
                        val frac = (kcal / max).toFloat().coerceIn(0.04f, 1f)
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(frac)
                                .clip(Shape.capsule)
                                .background(
                                    if (kcal <= 0) Brush.verticalGradient(listOf(c.fill, c.fill))
                                    else if (today) Brush.verticalGradient(listOf(c.accent, c.accent))
                                    else Brush.verticalGradient(listOf(c.accent.copy(alpha = 0.55f), c.accentEnd.copy(alpha = 0.55f))),
                                ),
                        )
                    }
                    Spacer(Modifier.height(Spacing.xs))
                    Text(
                        label,
                        style = MetabolText.caption1,
                        fontWeight = if (today) FontWeight.Bold else FontWeight.Normal,
                        color = if (today) c.accentText else c.secondaryLabel,
                    )
                }
            }
        }
    }
}

/**
 * Horas de jejum nos últimos 7 dias, com a meta tracejada. Barras que bateram a meta em violeta,
 * as demais em rosa. Tocar numa barra mostra o valor do dia.
 */
@Composable
fun FastingWeekChart(week: List<com.metabol.app.domain.engine.DayFasting>, goalHours: Int, modifier: Modifier = Modifier) {
    val c = Metabol.colors
    var selected by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(week.lastIndex) }
    val maxH = maxOf(goalHours * 1.25, week.maxOfOrNull { it.hours } ?: 0.0)
    val sel = week.getOrNull(selected)
    val dayName = { d: Long -> java.text.SimpleDateFormat("EEE", PtBr).format(java.util.Date(d)).replace(".", "").replaceFirstChar { it.uppercase() } }
    Column(modifier) {
        Text(
            sel?.let { d ->
                val label = if (d.isToday) "Hoje" else dayName(d.dayStart)
                if (d.hours <= 0) "$label · sem jejum concluído"
                else "$label · ${formatShortDuration((d.hours * 3_600_000).toLong())}" + if (d.hours >= goalHours) " ✓" else ""
            } ?: "",
            style = MetabolText.subheadline,
            fontWeight = FontWeight.SemiBold,
            color = if (sel != null && sel.hours >= goalHours) c.greenText else c.label,
        )
        Spacer(Modifier.height(Spacing.s))
        Box(Modifier.fillMaxWidth().height(150.dp)) {
            // Linha da meta
            val goalFrac = (goalHours / maxH).toFloat()
            androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(126.dp)) {
                val y = size.height * (1 - goalFrac)
                drawLine(
                    c.secondaryLabel.copy(alpha = 0.6f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                )
            }
            Row(Modifier.fillMaxWidth().height(150.dp), verticalAlignment = Alignment.Bottom) {
                week.forEachIndexed { i, d ->
                    val hit = d.hours >= goalHours
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(Shape.small)
                            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = "Ver dia") { selected = i }
                            .semantics(mergeDescendants = true) {
                                contentDescription = "${dayName(d.dayStart)}: ${(d.hours).fmt1()} horas" + if (hit) ", meta batida" else ""
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(Modifier.weight(1f).width(12.dp), contentAlignment = Alignment.BottomCenter) {
                            val frac = (d.hours / maxH).toFloat().coerceIn(0.03f, 1f)
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(frac)
                                    .clip(Shape.capsule)
                                    .background(
                                        when {
                                            d.hours <= 0 -> c.fill
                                            hit -> c.accent
                                            else -> c.accentEnd
                                        }.copy(alpha = if (i == selected || d.hours <= 0) 1f else 0.7f),
                                    ),
                            )
                        }
                        Spacer(Modifier.height(Spacing.xs))
                        Text(
                            dayName(d.dayStart).take(3),
                            style = MetabolText.caption2,
                            fontWeight = if (i == selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (i == selected) c.accentText else c.secondaryLabel,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.xs))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Dot(c.accent, size = 6.dp); Spacer(Modifier.width(4.dp))
            Text("bateu a meta", style = MetabolText.caption2, color = c.secondaryLabel)
            Spacer(Modifier.width(Spacing.s))
            Dot(c.accentEnd, size = 6.dp); Spacer(Modifier.width(4.dp))
            Text("abaixo da meta", style = MetabolText.caption2, color = c.secondaryLabel)
            Spacer(Modifier.width(Spacing.s))
            Text("- - meta ${goalHours}h", style = MetabolText.caption2, color = c.secondaryLabel)
        }
    }
}
