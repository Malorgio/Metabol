package com.metabol.app.domain.engine

import com.metabol.app.domain.model.FastingPlan
import com.metabol.app.domain.model.FastingSession
import com.metabol.app.domain.model.FastingStatus
import com.metabol.app.domain.model.MetabolicMetrics
import com.metabol.app.domain.model.MetabolicPhase
import kotlin.math.max

/**
 * Motor dinâmico de jejum intermitente.
 *
 * A partir da CG, da carga insulinêmica e do tamanho (kcal) da última refeição calcula-se uma
 * "intensidade" 0..1. Ela desloca os marcos metabólicos:
 *
 * | Marco                          | Refeição leve (0) | Refeição pesada (1) |
 * |--------------------------------|-------------------|---------------------|
 * | Fim da digestão / pico         | 2 h               | 4 h                 |
 * | Início da queima de gordura    | 5 h               | 10 h                |
 * | Início da cetose leve          | 12 h              | 16 h                |
 *
 * São estimativas educacionais para adultos saudáveis — a resposta real varia com
 * sensibilidade à insulina, atividade física, sono e reservas de glicogênio.
 */
object FastingEngine {

    private const val GL_REFERENCE = 40.0
    private const val INSULIN_REFERENCE = 60.0
    private const val KCAL_REFERENCE = 1000.0

    const val MIN_DIGESTION_H = 2.0
    const val MAX_DIGESTION_H = 4.0
    const val MIN_FAT_BURNING_H = 5.0
    const val MAX_FAT_BURNING_H = 10.0
    const val MIN_KETOSIS_H = 12.0
    const val MAX_KETOSIS_H = 16.0

    private const val HOUR_MS = 3_600_000L

    fun mealIntensity(metrics: MetabolicMetrics): Double {
        val gl = metrics.glycemicLoad / GL_REFERENCE
        val insulin = metrics.insulinLoad / INSULIN_REFERENCE
        val size = metrics.totalKcal / KCAL_REFERENCE
        return (0.45 * gl + 0.40 * insulin + 0.15 * size).coerceIn(0.0, 1.0)
    }

    fun plan(metrics: MetabolicMetrics): FastingPlan = planForIntensity(mealIntensity(metrics))

    /**
     * Intensidade usada quando o jejum é iniciado manualmente, sem refeição registrada:
     * o meio da faixa (refeição "típica").
     */
    const val MANUAL_INTENSITY = 0.5

    fun planForIntensity(intensity: Double): FastingPlan {
        val s = intensity.coerceIn(0.0, 1.0)
        return FastingPlan(
            digestionEndHours = lerp(MIN_DIGESTION_H, MAX_DIGESTION_H, s),
            fatBurningStartHours = lerp(MIN_FAT_BURNING_H, MAX_FAT_BURNING_H, s),
            ketosisStartHours = lerp(MIN_KETOSIS_H, MAX_KETOSIS_H, s),
            mealIntensity = s,
        )
    }

    fun phaseAt(plan: FastingPlan, elapsedHours: Double): MetabolicPhase = when {
        elapsedHours < plan.digestionEndHours -> MetabolicPhase.DIGESTION
        elapsedHours < plan.fatBurningStartHours -> MetabolicPhase.GLUCOSE_DROP
        elapsedHours < plan.ketosisStartHours -> MetabolicPhase.FAT_BURNING
        else -> MetabolicPhase.KETOSIS
    }

    fun status(session: FastingSession, now: Long): FastingStatus {
        val end = session.endTime ?: now
        val elapsedMs = max(0L, end - session.startTime)
        val elapsedH = elapsedMs.toDouble() / HOUR_MS
        val plan = session.plan
        val phase = phaseAt(plan, elapsedH)

        val phaseProgress = when (phase) {
            MetabolicPhase.KETOSIS -> 1f
            else -> {
                val start = plan.phaseStartHours(phase)
                val next = plan.phaseStartHours(MetabolicPhase.entries[phase.ordinal + 1])
                ((elapsedH - start) / (next - start)).coerceIn(0.0, 1.0).toFloat()
            }
        }

        return FastingStatus(
            session = session,
            now = now,
            elapsedMillis = elapsedMs,
            currentPhase = phase,
            phaseProgress = phaseProgress,
            progressToKetosis = (elapsedH / plan.ketosisStartHours).coerceIn(0.0, 1.0).toFloat(),
            millisToFatBurning = max(0L, (plan.fatBurningStartHours * HOUR_MS).toLong() - elapsedMs),
            millisToKetosis = max(0L, (plan.ketosisStartHours * HOUR_MS).toLong() - elapsedMs),
        )
    }

    private fun lerp(a: Double, b: Double, t: Double) = a + (b - a) * t
}
