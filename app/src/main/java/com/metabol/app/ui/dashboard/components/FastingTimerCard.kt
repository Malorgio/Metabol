package com.metabol.app.ui.dashboard.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metabol.app.domain.engine.FastingStats
import com.metabol.app.domain.model.FastingProtocol
import com.metabol.app.domain.model.FastingStatus
import com.metabol.app.domain.model.MetabolicPhase
import com.metabol.app.ui.theme.Metabol
import com.metabol.app.ui.theme.MetabolText
import com.metabol.app.ui.theme.Shape
import com.metabol.app.ui.theme.Spacing
import com.metabol.app.ui.theme.TimerDisplay
import com.metabol.app.ui.theme.color
import com.metabol.app.ui.theme.textColor
import kotlin.math.cos
import kotlin.math.sin

private const val HOUR_MS = 3_600_000L

/**
 * Tela "Hoje": cartão do cronômetro com a meta do protocolo (ação principal logo abaixo do anel),
 * blocos de sequência/recorde/próximas fases e o cronograma do jejum.
 */
@Composable
fun FastingTimerCard(
    status: FastingStatus?,
    goal: FastingProtocol,
    stats: FastingStats,
    onStartFast: () -> Unit,
    onStartEarlier: () -> Unit,
    onEndFast: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xl)) {
        Group(contentPadding = Spacing.cardHero, shape = Shape.hero) {
            if (status == null) IdleFasting(goal, onStartFast, onStartEarlier) else ActiveFasting(status, goal, onEndFast)
        }
        StatGrid(
            tiles = buildList {
                add { m -> StatTile(TabIcons.Flame, Metabol.colors.orange, days(stats.currentStreakDays), "Sequência atual", m, highlighted = stats.currentStreakDays > 0) }
                add { m -> StatTile(TabIcons.Trophy, Metabol.colors.accent, if (stats.longestMillis > 0) formatShortDuration(stats.longestMillis) else "—", "Seu recorde", m) }
                if (status != null) {
                    val fatReached = status.millisToFatBurning <= 0
                    val ketoReached = status.millisToKetosis <= 0
                    add { m ->
                        StatTile(
                            TabIcons.Bolt, MetabolicPhase.FAT_BURNING.color(),
                            if (fatReached) "Agora" else formatShortDuration(status.millisToFatBurning),
                            if (fatReached) "Queimando gordura" else "Até queimar gordura", m,
                        )
                    }
                    add { m ->
                        StatTile(
                            TabIcons.Spark, MetabolicPhase.KETOSIS.color(),
                            if (ketoReached) "Agora" else formatShortDuration(status.millisToKetosis),
                            if (ketoReached) "Em cetose leve" else "Até a cetose leve", m,
                        )
                    }
                }
            },
        )
        if (status != null) {
            GroupSection(title = "Fases deste jejum", contentPadding = Spacing.card) {
                PhaseSchedule(status)
            }
        }
    }
}

private fun days(n: Int) = if (n == 1) "1 dia" else "$n dias"

@Composable
private fun IdleFasting(goal: FastingProtocol, onStart: () -> Unit, onStartEarlier: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        FastingRing(status = null, goal = goal, size = 200.dp)
        Spacer(Modifier.height(Spacing.l))
        Text("Pronto para começar?", style = MetabolText.headline, color = Metabol.colors.label)
        Spacer(Modifier.height(Spacing.xxs))
        Text(
            "Sua meta é ${goal.fastingHours}h de jejum (${goal.label}). Registrar uma refeição também inicia o cronômetro.",
            style = MetabolText.subheadline,
            color = Metabol.colors.secondaryLabel,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp),
        )
        Spacer(Modifier.height(Spacing.l))
        PrimaryButton("Iniciar jejum agora", onClick = onStart)
        TextAction("Comecei mais cedo", onStartEarlier)
    }
}

@Composable
private fun ActiveFasting(status: FastingStatus, goal: FastingProtocol, onEnd: () -> Unit) {
    val phase = status.currentPhase
    val goalAt = status.session.startTime + goal.fastingHours * HOUR_MS
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        FastingRing(status = status, goal = goal, size = 248.dp)
        Spacer(Modifier.height(Spacing.m))
        PhaseChip(phase)
        Spacer(Modifier.height(Spacing.s))
        Text(
            "Desde ${formatClock(status.session.startTime)} · meta às ${formatClock(goalAt)}",
            style = MetabolText.subheadline,
            color = Metabol.colors.secondaryLabel,
        )
        Spacer(Modifier.height(Spacing.l))
        SecondaryButton("Encerrar jejum", onClick = onEnd)
    }
}

/** Link de texto com área de toque de 44 dp. */
@Composable
fun TextAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .heightIn(min = 44.dp)
            .clip(Shape.small)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.s),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MetabolText.subheadline, fontWeight = FontWeight.SemiBold, color = Metabol.colors.accentText)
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Dot(phase.color())
        Spacer(Modifier.width(Spacing.xs))
        Text(phase.title, style = MetabolText.subheadline, fontWeight = FontWeight.SemiBold, color = c.label)
    }
}

/**
 * Anel até a meta do protocolo: trilho lavanda, arco em degradê violeta → rosa e marcador na ponta.
 * Pontos no trilho marcam o início da queima de gordura e da cetose (quando caem antes da meta).
 * Ao bater a meta, o anel fecha e o centro passa a mostrar o tempo extra.
 */
@Composable
fun FastingRing(status: FastingStatus?, goal: FastingProtocol, size: Dp) {
    val goalMs = goal.fastingHours * HOUR_MS
    val target = status?.let { (it.elapsedMillis.toFloat() / goalMs).coerceIn(0f, 1f) } ?: 0f
    val progress by animateFloatAsState(target, label = "ringProgress")
    val reached = status != null && status.elapsedMillis >= goalMs
    val c = Metabol.colors
    val track = c.fill
    val start = c.accent
    val end = c.accentEnd
    val knob = c.groupedSurface
    val markers = status?.let { s ->
        listOf(MetabolicPhase.FAT_BURNING, MetabolicPhase.KETOSIS).mapNotNull { ph ->
            val f = (s.session.plan.phaseStartHours(ph) / goal.fastingHours).toFloat()
            if (f in 0.02f..0.98f) f to ph.color() else null
        }
    } ?: emptyList()

    val description = status?.let {
        if (reached) "Meta de ${goal.fastingHours} horas batida. Em jejum há ${formatShortDuration(it.elapsedMillis)}."
        else "Em jejum há ${formatShortDuration(it.elapsedMillis)}, faltam ${formatShortDuration(goalMs - it.elapsedMillis)} para a meta de ${goal.fastingHours} horas. Fase: ${it.currentPhase.title}."
    } ?: "Nenhum jejum em andamento. Meta de ${goal.fastingHours} horas."

    Box(Modifier.size(size).semantics(mergeDescendants = true) { contentDescription = description }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val stroke = size.toPx() * 0.058f
            val inset = stroke
            val arcSize = GeoSize(this.size.width - inset * 2, this.size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            val r = arcSize.width / 2
            fun at(f: Float): Offset {
                val a = Math.toRadians(-90.0 + 360.0 * f)
                return Offset(center.x + (r * cos(a)).toFloat(), center.y + (r * sin(a)).toFloat())
            }
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
            if (status != null) {
                val p = progress.coerceIn(0.002f, 1f)
                rotate(-90f) {
                    val brush = Brush.sweepGradient(0f to start, p to end, 1f to start, center = center)
                    drawArc(brush, 0f, 360f * p, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                }
            }
            // Marcadores das fases (por cima do arco), com halo da cor do cartão.
            markers.forEach { (f, col) ->
                drawCircle(knob, radius = stroke * 0.42f, center = at(f))
                drawCircle(col, radius = stroke * 0.26f, center = at(f))
            }
            if (status != null && !reached) {
                val tip = at(progress.coerceIn(0.002f, 1f))
                drawCircle(Color.Black.copy(alpha = 0.10f), radius = stroke * 0.95f, center = tip + Offset(0f, stroke * 0.12f))
                drawCircle(knob, radius = stroke * 0.9f, center = tip)
                drawCircle(end, radius = stroke * 0.45f, center = tip)
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (status != null) {
                Text(formatElapsed(status.elapsedMillis), style = if (size >= 220.dp) TimerDisplay else MetabolText.numeralLarge, color = c.label)
                if (reached) {
                    Text(
                        "Meta batida ✓ +${formatShortDuration(status.elapsedMillis - goalMs)}",
                        style = MetabolText.subheadline,
                        fontWeight = FontWeight.SemiBold,
                        color = c.greenText,
                    )
                } else {
                    Text("faltam ${formatShortDuration(goalMs - status.elapsedMillis)}", style = MetabolText.subheadline, color = c.secondaryLabel)
                }
            } else {
                Text("${goal.fastingHours}h", style = MetabolText.title1, color = c.label)
                Text("meta ${goal.label}", style = MetabolText.subheadline, color = c.secondaryLabel)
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
                color = if (current) phase.textColor() else Metabol.colors.secondaryLabel,
                fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}
