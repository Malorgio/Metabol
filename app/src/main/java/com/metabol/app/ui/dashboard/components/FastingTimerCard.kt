package com.metabol.app.ui.dashboard.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metabol.app.domain.model.FastingStatus
import com.metabol.app.domain.model.MetabolicPhase
import com.metabol.app.ui.theme.MetabolColors
import com.metabol.app.ui.theme.TimerTextStyle
import com.metabol.app.ui.theme.color
import kotlin.math.cos
import kotlin.math.sin

/** Horas extras exibidas depois do início da cetose na linha do tempo. */
private const val KETOSIS_DISPLAY_HOURS = 4.0

@Composable
fun FastingTimerCard(status: FastingStatus?, completedFasts: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel("JEJUM INTELIGENTE")
                Spacer(Modifier.weight(1f))
                if (completedFasts > 0) {
                    Text(
                        "$completedFasts jejuns concluídos",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            if (status == null) {
                EmptyFastingState()
            } else {
                ActiveFasting(status)
            }
        }
    }
}

@Composable
private fun EmptyFastingState() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FastingRing(status = null, size = 120.dp)
        Spacer(Modifier.width(16.dp))
        Text(
            "Registre uma refeição para iniciar automaticamente o cronômetro de jejum. " +
                "As metas de queima de gordura e cetose são ajustadas à carga glicêmica e insulínica do que você comeu.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ActiveFasting(status: FastingStatus) {
    val phase = status.currentPhase
    Row(verticalAlignment = Alignment.CenterVertically) {
        FastingRing(status = status, size = 160.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            PhasePill(phase)
            Spacer(Modifier.height(8.dp))
            Text(
                phase.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Countdown(
                label = "Queima de gordura",
                remainingMs = status.millisToFatBurning,
                color = MetabolColors.PhaseFatBurning,
            )
            Spacer(Modifier.height(6.dp))
            Countdown(
                label = "Cetose leve",
                remainingMs = status.millisToKetosis,
                color = MetabolColors.PhaseKetosis,
            )
        }
    }

    Spacer(Modifier.height(20.dp))
    PhaseTimeline(status)
    Spacer(Modifier.height(16.dp))
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Spacer(Modifier.height(12.dp))
    PhaseSchedule(status)
    Spacer(Modifier.height(12.dp))

    val plan = status.session.plan
    Text(
        "Meta ajustada pela última refeição (CG ${status.session.glycemicLoad.fmt0()} · " +
            "carga insulinêmica ${status.session.insulinLoad.fmt0()}): lipólise a partir de " +
            "${formatHours(plan.fatBurningStartHours)} e cetose leve a partir de ${formatHours(plan.ketosisStartHours)}.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Anel de progresso segmentado pelas fases, com o tempo decorrido no centro. */
@Composable
fun FastingRing(status: FastingStatus?, size: Dp) {
    val progress by animateFloatAsState(status?.progressToKetosis ?: 0f, label = "ringProgress")
    val track = MaterialTheme.colorScheme.surfaceContainerHighest

    val boundaries: List<Pair<MetabolicPhase, ClosedFloatingPointRange<Float>>> =
        status?.session?.plan?.let { plan ->
            val k = plan.ketosisStartHours
            listOf(
                MetabolicPhase.DIGESTION to 0f..(plan.digestionEndHours / k).toFloat(),
                MetabolicPhase.GLUCOSE_DROP to (plan.digestionEndHours / k).toFloat()..(plan.fatBurningStartHours / k).toFloat(),
                MetabolicPhase.FAT_BURNING to (plan.fatBurningStartHours / k).toFloat()..1f,
            )
        } ?: emptyList()

    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val stroke = 14.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(inset, inset)

            drawArc(track, -90f, 360f, false, topLeft, arcSize, style = Stroke(stroke))

            if (progress >= 1f) {
                drawArc(MetabolColors.PhaseKetosis, -90f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
            } else {
                // Trilhas fracas de cada fase + preenchimento até o progresso atual
                boundaries.forEach { (phase, range) ->
                    val start = -90f + 360f * range.start
                    val sweep = 360f * (range.endInclusive - range.start)
                    drawArc(phase.color().copy(alpha = 0.18f), start, sweep, false, topLeft, arcSize, style = Stroke(stroke))
                    val filled = (progress.coerceIn(range.start, range.endInclusive) - range.start) * 360f
                    if (filled > 0f) {
                        drawArc(phase.color(), start, filled, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
                    }
                }
            }

            // Marcador da posição atual
            if (status != null) {
                val angle = Math.toRadians((-90.0 + 360.0 * progress))
                val r = (this.size.width - stroke) / 2
                val c = Offset(this.size.width / 2, this.size.height / 2)
                val p = Offset(c.x + (r * cos(angle)).toFloat(), c.y + (r * sin(angle)).toFloat())
                drawCircle(Color.White, radius = stroke * 0.55f, center = p)
                drawCircle(status.currentPhase.color(), radius = stroke * 0.32f, center = p)
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (status != null) {
                Text(formatElapsed(status.elapsedMillis), style = TimerTextStyle.copy(fontSize = if (size > 140.dp) 24.sp else 18.sp))
                Text(
                    "em jejum",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "${(progress * 100).toInt()}% até cetose",
                    style = MaterialTheme.typography.labelSmall,
                    color = status.currentPhase.color(),
                )
            } else {
                Text("--:--", style = TimerTextStyle.copy(fontSize = 18.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PhasePill(phase: MetabolicPhase) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(phase.color().copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(phase.color()))
        Spacer(Modifier.width(6.dp))
        Text(phase.title, style = MaterialTheme.typography.labelLarge, color = phase.color(), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Countdown(label: String, remainingMs: Long, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.weight(1f))
        Text(
            if (remainingMs <= 0) "ativa ✓" else "em ${formatShortDuration(remainingMs)}",
            style = MaterialTheme.typography.labelLarge,
            color = if (remainingMs <= 0) color else MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Barra horizontal: Digestão → Queda glicêmica → Queima de gordura → Cetose. */
@Composable
private fun PhaseTimeline(status: FastingStatus) {
    val plan = status.session.plan
    val elapsed = status.elapsedHours
    val phases = MetabolicPhase.entries
    val starts = phases.map { plan.phaseStartHours(it) }
    val ends = starts.drop(1) + (plan.ketosisStartHours + KETOSIS_DISPLAY_HOURS)
    val shortNames = listOf("Digestão", "Queda", "Lipólise", "Cetose")

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        phases.forEachIndexed { i, phase ->
            val duration = (ends[i] - starts[i]).coerceAtLeast(0.1)
            val fill = ((elapsed - starts[i]) / duration).coerceIn(0.0, 1.0).toFloat()
            val isCurrent = phase == status.currentPhase
            Column(Modifier.weight(duration.coerceAtLeast(2.2).toFloat())) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(if (isCurrent) 12.dp else 8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(phase.color().copy(alpha = 0.2f)),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(fill)
                            .height(if (isCurrent) 12.dp else 8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(phase.color()),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    shortNames[i],
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCurrent) phase.color() else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                )
                Text(
                    formatHours(starts[i]),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
            }
        }
    }
}

/** Lista vertical com horário real de início de cada fase. */
@Composable
private fun PhaseSchedule(status: FastingStatus) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MetabolicPhase.entries.forEach { phase ->
            val startAt = status.phaseStartTime(phase)
            val reached = status.currentPhase.ordinal > phase.ordinal
            val current = status.currentPhase == phase
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (reached || current) phase.color() else phase.color().copy(alpha = 0.25f)),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    phase.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (current) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    when {
                        reached -> "✓ ${formatClock(startAt)}"
                        current -> "agora"
                        else -> "às ${formatClock(startAt)} · em ${formatShortDuration(startAt - status.now)}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (current) phase.color() else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
    )
}
