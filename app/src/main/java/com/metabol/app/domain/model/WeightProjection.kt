package com.metabol.app.domain.model

enum class BiologicalSex(val label: String) { MALE("Masculino"), FEMALE("Feminino") }

enum class ActivityLevel(val label: String, val factor: Double) {
    SEDENTARY("Sedentário", 1.2),
    LIGHT("Leve", 1.375),
    MODERATE("Moderado", 1.55),
    INTENSE("Intenso", 1.725),
}

/**
 * Protocolos de jejum intermitente e o déficit médio estimado que cada um produz,
 * como fração do gasto energético total (GET).
 */
enum class FastingProtocol(val label: String, val fastingHours: Int, val minDeficit: Double, val maxDeficit: Double) {
    P14_10("14:10", 14, 0.15, 0.20),
    P16_8("16:8", 16, 0.20, 0.25),
    P18_6("18:6", 18, 0.25, 0.30),
    P20_4("20:4", 20, 0.30, 0.35),
}

/** Dados biométricos usados nas projeções de peso. */
data class UserProfile(
    val age: Int,
    val sex: BiologicalSex,
    val heightCm: Double,
    val weightKg: Double,
    val activity: ActivityLevel,
)

/** Faixa fechada de valores (mínimo–máximo). */
data class Range(val min: Double, val max: Double)

/** Modo PREVISÃO: quanto o protocolo escolhido deve fazer perder em N dias. */
data class WeightForecast(
    val bmr: Double,
    val tdee: Double,
    val protocol: FastingProtocol,
    val days: Int,
    val dailyDeficit: Range,
    /** Consumo diário na janela alimentar que gera esse déficit (GET − déficit). */
    val dailyIntake: Range,
    val fatLossKg: Range,
    val waterLossKg: Range,
    val totalLossKg: Range,
    /** O limite inferior do consumo fica abaixo do mínimo clínico para o sexo. */
    val intakeBelowFloor: Boolean,
    val intakeFloor: Double,
)

/** Modo META_PRAZO: o que é preciso para perder X kg em Y dias. */
sealed interface WeightGoalResult {
    val bmr: Double
    val tdee: Double
    val targetKg: Double
    val days: Int
    /** Déficit diário necessário = meta × 7700 ÷ dias. */
    val requiredDailyDeficit: Double

    /** Meta segura: protocolo sugerido e teto calórico na janela alimentar. */
    data class Viable(
        override val bmr: Double,
        override val tdee: Double,
        override val targetKg: Double,
        override val days: Int,
        override val requiredDailyDeficit: Double,
        val protocol: FastingProtocol,
        val maxDailyIntake: Double,
        val weeklyLossKg: Double,
    ) : WeightGoalResult

    /** Meta agressiva: alerta + contraproposta realista. */
    data class Aggressive(
        override val bmr: Double,
        override val tdee: Double,
        override val targetKg: Double,
        override val days: Int,
        override val requiredDailyDeficit: Double,
        val requiredDailyIntake: Double,
        val exceedsMaxDeficit: Boolean,
        val belowIntakeFloor: Boolean,
        val intakeFloor: Double,
        /** `null` quando nem um déficit saudável mínimo cabe acima do piso calórico. */
        val counterProposal: CounterProposal?,
    ) : WeightGoalResult

    data class CounterProposal(
        val protocol: FastingProtocol,
        val healthyDailyDeficit: Range,
        val dailyIntake: Double,
        val lossInPeriodKg: Range,
        val idealWeeks: IntRange,
    )
}
