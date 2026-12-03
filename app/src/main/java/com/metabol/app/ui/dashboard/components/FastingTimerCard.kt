package com.metabol.app.ui.dashboard.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as GeoSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metabol.app.domain.model.FastingStatus
import com.metabol.app.domain.model.MetabolicPhase
import com.metabol.app.ui.theme.Metabol
import com.metabol.app.ui.theme.MetabolText
import com.metabol.app.ui.theme.Shape
import com.metabol.app.ui.theme.Spacing
import com.metabol.app.ui.theme.color
import kotlin.math.cos
import kotlin.math.sin

/**
 * Tela do jejum: cartão do cronômetro (anel em degradê, fase atual), grade 2 × 2 de
 * estatísticas e o cronograma das fases.
 */
@Composable
fun FastingTimerCard(
    status: FastingStatus?,
    completedFasts: Int,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.l)) {
        Group(contentPadding = Spacing.xl) {
            if (status == null) EmptyFastingState() else ActiveFasting(status)
        }
        if (status != null) {
            val fatReached = status.millisToFatBurning <= 0
            val ketoReached = status.millisToKetosis <= 0
            StatGrid(
                tiles = listOf(
                    { m ->
                        StatTile(
                            TabIcons.Flame, Metabol.colors.orange,
                            if (fatReached) "Ativa" else formatShortDuration(status.millisToFatBurning),
                            if (fatReached) "Queima de gordura" else "Até a queima de gordura",
                            m, highlighted = status.currentPhase == MetabolicPhase.FAT_BURNING,
                        )
                    },
                    { m ->
                        StatTile(
                            TabIcons.Spark, MetabolicPhase.KETOSIS.color(),
                            if (ketoReached) "Ativa" else formatShortDuration(status.millisToKetosis),
                            if (ketoReached) "Cetose leve" else "Até a cetose leve",
                            m, highlighted = status.currentPhase == MetabolicPhase.KETOSIS,
                        )
                    },
                    { m -> StatTile(TabIcons.Clock, Metabol.colors.accent, formatClock(status.session.startTime), "Início do jejum", m) },
                    { m -> StatTile(TabIcons.Check, Metabol.colors.green, "$completedFasts", if (completedFasts == 1) "Jejum concluído" else "Jejuns concluídos", m) },
                ),
            )
            GroupSection(title = "Cronograma", footer = planFootnote(status), contentPadding = Spacing.m) {
                PhaseSchedule(status)
            }
        } else if (completedFasts > 0) {
            StatGrid(tiles = listOf({ m -> StatTile(TabIcons.Check, Metabol.colors.green, "$completedFasts", if (completedFasts == 1) "Jejum concluído" else "Jejuns concluídos", m) }))
        }
    }
}

private fun planFootnote(status: FastingStatus): String {
    val plan = status.session.plan
    return "Metas calculadas a partir da última refeição (carga glicêmica ${status.session.glycemicLoad.fmt0()}, " +
        "carga insulinêmica ${status.session.insulinLoad.fmt0()}): queima de gordura após " +
        "${formatHours(plan.fatBurningStartHours)} e cetose leve após ${formatHours(plan.ketosisStartHours)}."
}

@Composable
private fun EmptyFastingState() {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        FastingRing(status = null, size = 200.dp)
        Spacer(Modifier.height(Spacing.l))
        Text("Nenhum jejum em andamento", style = MetabolText.headline, color = Metabol.colors.label)
        Spacer(Modifier.height(Spacing.xxs))
        Text(
            "Registre uma refeição e o cronômetro começa sozinho, com metas ajustadas ao que você comeu.",
            style = MetabolText.subheadline,
            color = Metabol.colors.secondaryLabel,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp),
        )
    }
}

@Composable
private fun ActiveFasting(status: FastingStatus) {
    val phase = status.currentPhase
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        FastingRing(status = status, size = 248.dp)
        Spacer(Modifier.height(Spacing.l))
        PhaseChip(phase)
        Spacer(Modifier.height(Spacing.s))
        Text(
            phase.description,
            style = MetabolText.subheadline,
            color = Metabol.colors.secondaryLabel,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 340.dp),
        )
    }
}

/** Cápsula com contorno fino indicando a fase atual. */
@Composable
private fun PhaseChip(phase: MetabolicPhase) {
    val c = Metabol.colors
    Row(
        Modifier
            .clip(Shape.capsule)
            .border(1.dp, c.separator, Shape.capsule)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Dot(phase.color())
        Spacer(Modifier.width(Spacing.xs))
        Text(phase.title, style = MetabolText.subheadline, fontWeight = FontWeight.SemiBold, color = c.label)
    }
}

/**
 * Anel de progresso até a cetose: trilho lavanda e arco em degradê violeta → rosa, com um
 * marcador branco na ponta. O tempo decorrido fica no centro.
 */
@Composable
fun FastingRing(status: FastingStatus?, size: Dp) {
    val progress by animateFloatAsState(status?.progressToKetosis ?: 0f, label = "ringProgress")
    val c = Metabol.colors
    val track = c.fill
    val start = c.accent
    val end = c.accentEnd
    val knob = c.groupedSurface

    val description = status?.let {
        "Em jejum há ${formatShortDuration(it.elapsedMillis)}. ${(progress * 100).toInt()}% do caminho até a cetose. Fase atual: ${it.currentPhase.title}."
    } ?: "Nenhum jejum em andamento."

    Box(Modifier.size(size).semantics(mergeDescendants = true) { contentDescription = description }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val stroke = size.toPx() * 0.058f
            val inset = stroke
            val arcSize = GeoSize(this.size.width - inset * 2, this.size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
            if (status == null) return@Canvas

            val p = progress.coerceIn(0.002f, 1f)
            rotate(-90f) {
                // Degradê ao longo do arco; o fim do trilho volta à cor inicial para a tampa arredondada.
                val brush = Brush.sweepGradient(
                    0f to start,
                    p to end,
                    1f to start,
                    center = center,
                )
                drawArc(brush, 0f, 360f * p, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
            val r = arcSize.width / 2
            val a = Math.toRadians(-90.0 + 360.0 * p)
            val tip = Offset(center.x + (r * cos(a)).toFloat(), center.y + (r * sin(a)).toFloat())
            drawCircle(Color.Black.copy(alpha = 0.10f), radius = stroke * 0.95f, center = tip + Offset(0f, stroke * 0.12f))
            drawCircle(knob, radius = stroke * 0.9f, center = tip)
            drawCircle(end, radius = stroke * 0.45f, center = tip)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (status != null) {
                Text(
                    formatElapsed(status.elapsedMillis),
                    style = MetabolText.numeralLarge.copy(fontSize = if (size >= 220.dp) 46.sp else 32.sp, lineHeight = 52.sp),
                    fontWeight = FontWeight.Medium,
                    color = c.label,
                )
                Text(
                    "${(progress * 100).toInt()}% até a cetose",
                    style = MetabolText.subheadline,
                    color = c.secondaryLabel,
                )
            } else {
                Text("0:00", style = MetabolText.numeralLarge.copy(fontSize = 36.sp), fontWeight = FontWeight.Medium, color = c.tertiaryLabel)
            }
        }
    }
}

/** Cronograma: uma linha por fase, com o horário real de início. */
@Composable
private fun PhaseSchedule(status: FastingStatus) {
    MetabolicPhase.entries.forEachIndexed { index, phase ->
        val startAt = status.phaseStartTime(phase)
        val reached = status.currentPhase.ordinal > phase.ordinal
        val current = status.currentPhase == phase
        if (index > 0) Hairline(startInset = 20.dp)
        ListRow {
            Dot(if (reached || current) phase.color() else phase.color().copy(alpha = 0.3f))
            Spacer(Modifier.width(Spacing.s))
            Text(
                phase.title,
                style = MetabolText.subheadline,
                color = if (current || reached) Metabol.colors.label else Metabol.colors.secondaryLabel,
                fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f).padding(vertical = Spacing.s),
            )
            Text(
                when {
                    current -> "Agora"
                    reached -> formatClock(startAt)
                    else -> "${formatClock(startAt)} · em ${formatShortDuration(startAt - status.now)}"
                },
                style = MetabolText.subheadline.copy(fontFeatureSettings = "tnum"),
                color = if (current) phase.color() else Metabol.colors.secondaryLabel,
                fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}
