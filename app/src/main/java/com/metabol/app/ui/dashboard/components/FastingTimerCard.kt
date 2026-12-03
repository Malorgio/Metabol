package com.metabol.app.ui.dashboard.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as GeoSize
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.metabol.app.ui.theme.Spacing
import com.metabol.app.ui.theme.color

/** Seção "Jejum": anel de progresso, fase atual, próximas metas e cronograma. */
@Composable
fun FastingTimerCard(
    status: FastingStatus?,
    completedFasts: Int,
    modifier: Modifier = Modifier,
    title: String = "Jejum",
) {
    GroupSection(
        title = title,
        trailing = completedFasts.takeIf { it > 0 }?.let { if (it == 1) "1 concluído" else "$it concluídos" },
        footer = status?.let { planFootnote(it) },
        modifier = modifier,
        contentPadding = Spacing.l,
    ) {
        if (status == null) EmptyFastingState() else ActiveFasting(status)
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
        FastingRing(status = null, size = 168.dp)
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
        FastingRing(status = status, size = 216.dp)
        Spacer(Modifier.height(Spacing.l))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Dot(phase.color())
            Spacer(Modifier.width(Spacing.xs))
            Text(phase.title, style = MetabolText.headline, color = Metabol.colors.label)
        }
        Spacer(Modifier.height(Spacing.xxs))
        Text(
            phase.description,
            style = MetabolText.subheadline,
            color = Metabol.colors.secondaryLabel,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp),
        )
    }

    Spacer(Modifier.height(Spacing.l))
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Countdown("Queima de gordura", status.millisToFatBurning, MetabolicPhase.FAT_BURNING, Modifier.weight(1f))
        VerticalHairline(Modifier.padding(vertical = Spacing.xxs))
        Countdown(
            "Cetose leve", status.millisToKetosis, MetabolicPhase.KETOSIS,
            Modifier.weight(1f).padding(start = Spacing.m),
        )
    }

    Spacer(Modifier.height(Spacing.m))
    Hairline()
    PhaseSchedule(status)
}

/**
 * Anel de progresso até a cetose, no estilo dos anéis de atividade: traço grosso com pontas
 * arredondadas, colorido pelas fases já percorridas, e o tempo decorrido no centro.
 */
@Composable
fun FastingRing(status: FastingStatus?, size: Dp) {
    val progress by animateFloatAsState(status?.progressToKetosis ?: 0f, label = "ringProgress")
    val track = Metabol.colors.fill
    val ketosis = MetabolicPhase.KETOSIS.color()

    val segments: List<Pair<androidx.compose.ui.graphics.Color, ClosedFloatingPointRange<Float>>> =
        status?.session?.plan?.let { plan ->
            val k = plan.ketosisStartHours
            val d = (plan.digestionEndHours / k).toFloat()
            val f = (plan.fatBurningStartHours / k).toFloat()
            listOf(
                MetabolicPhase.DIGESTION.color() to 0f..d,
                MetabolicPhase.GLUCOSE_DROP.color() to d..f,
                MetabolicPhase.FAT_BURNING.color() to f..1f,
            )
        } ?: emptyList()

    val description = status?.let {
        "Em jejum há ${formatShortDuration(it.elapsedMillis)}. ${(progress * 100).toInt()}% do caminho até a cetose. Fase atual: ${it.currentPhase.title}."
    } ?: "Nenhum jejum em andamento."

    Box(Modifier.size(size).semantics(mergeDescendants = true) { contentDescription = description }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val stroke = (size.toPx() * 0.085f)
            val inset = stroke / 2
            val arcSize = GeoSize(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(inset, inset)
            drawArc(track, -90f, 360f, false, topLeft, arcSize, style = Stroke(stroke))

            if (status == null) return@Canvas
            if (progress >= 1f) {
                drawArc(ketosis, -90f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
                return@Canvas
            }
            // Segmentos preenchidos (pontas retas) + tampas arredondadas no início e no fim.
            segments.forEach { (color, range) ->
                val filled = (progress.coerceIn(range.start, range.endInclusive) - range.start) * 360f
                if (filled > 0f) {
                    drawArc(color, -90f + 360f * range.start, filled, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
                }
            }
            val r = (this.size.width - stroke) / 2
            val c = Offset(this.size.width / 2, this.size.height / 2)
            fun pointAt(p: Float): Offset {
                val a = Math.toRadians(-90.0 + 360.0 * p)
                return Offset(c.x + (r * kotlin.math.cos(a)).toFloat(), c.y + (r * kotlin.math.sin(a)).toFloat())
            }
            val startColor = segments.firstOrNull()?.first ?: ketosis
            val endColor = segments.firstOrNull { progress <= it.second.endInclusive }?.first ?: startColor
            drawCircle(startColor, radius = stroke / 2, center = pointAt(0f))
            drawCircle(endColor, radius = stroke / 2, center = pointAt(progress))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (status != null) {
                Text(
                    formatElapsed(status.elapsedMillis),
                    style = MetabolText.numeralLarge.copy(fontSize = if (size >= 200.dp) 32.sp else 26.sp),
                    color = Metabol.colors.label,
                )
                Text("em jejum", style = MetabolText.footnote, color = Metabol.colors.secondaryLabel)
            } else {
                Text("0:00", style = MetabolText.numeralMedium, color = Metabol.colors.tertiaryLabel)
            }
        }
    }
}

@Composable
private fun Countdown(label: String, remainingMs: Long, phase: MetabolicPhase, modifier: Modifier = Modifier) {
    val reached = remainingMs <= 0
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Dot(phase.color(), size = 6.dp)
            Spacer(Modifier.width(6.dp))
            Text(label, style = MetabolText.footnote, color = Metabol.colors.secondaryLabel, maxLines = 1)
        }
        Spacer(Modifier.height(2.dp))
        Text(
            if (reached) "Ativa" else formatShortDuration(remainingMs),
            style = MetabolText.title3.copy(fontFeatureSettings = "tnum"),
            color = if (reached) phase.color() else Metabol.colors.label,
        )
        Text(
            if (reached) "Fase alcançada" else "restantes",
            style = MetabolText.caption1,
            color = Metabol.colors.secondaryLabel,
        )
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
