package com.metabol.app.domain.model

/**
 * Fases metabólicas pós-prandiais exibidas na linha do tempo.
 */
enum class MetabolicPhase(val title: String, val description: String) {
    DIGESTION(
        "Digestão / Pico de Insulina",
        "Absorção de nutrientes. Glicose e insulina elevadas; lipólise bloqueada.",
    ),
    GLUCOSE_DROP(
        "Queda Glicêmica",
        "Insulina retornando ao basal. Fígado passa a liberar glicogênio.",
    ),
    FAT_BURNING(
        "Queima de Gordura",
        "Insulina basal: lipólise ativa, ácidos graxos viram o principal combustível.",
    ),
    KETOSIS(
        "Cetose Leve",
        "Glicogênio hepático reduzido; fígado produz corpos cetônicos (β-hidroxibutirato).",
    ),
}

/** Plano calculado a partir da última refeição: horários (em horas) de início de cada fase. */
data class FastingPlan(
    val digestionEndHours: Double,
    val fatBurningStartHours: Double,
    val ketosisStartHours: Double,
    /** 0..1 — intensidade metabólica da refeição que originou o plano. */
    val mealIntensity: Double,
) {
    fun phaseStartHours(phase: MetabolicPhase): Double = when (phase) {
        MetabolicPhase.DIGESTION -> 0.0
        MetabolicPhase.GLUCOSE_DROP -> digestionEndHours
        MetabolicPhase.FAT_BURNING -> fatBurningStartHours
        MetabolicPhase.KETOSIS -> ketosisStartHours
    }
}

data class FastingSession(
    val id: Long = 0,
    val mealId: Long?,
    val startTime: Long,
    val endTime: Long?,
    val plan: FastingPlan,
    val glycemicLoad: Double,
    val insulinLoad: Double,
) {
    val isActive: Boolean get() = endTime == null
}

/** Estado em tempo real do jejum (recalculado a cada segundo). */
data class FastingStatus(
    val session: FastingSession,
    val now: Long,
    val elapsedMillis: Long,
    val currentPhase: MetabolicPhase,
    /** Progresso dentro da fase atual (0..1). Na cetose é sempre 1. */
    val phaseProgress: Float,
    /** Progresso até o início da cetose (0..1). */
    val progressToKetosis: Float,
    val millisToFatBurning: Long,
    val millisToKetosis: Long,
) {
    val elapsedHours: Double get() = elapsedMillis / 3_600_000.0

    /** Horário absoluto (epoch ms) em que cada fase começa. */
    fun phaseStartTime(phase: MetabolicPhase): Long =
        session.startTime + (session.plan.phaseStartHours(phase) * 3_600_000).toLong()
}
