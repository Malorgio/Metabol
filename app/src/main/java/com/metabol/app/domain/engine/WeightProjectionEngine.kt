package com.metabol.app.domain.engine

import com.metabol.app.domain.model.BiologicalSex
import com.metabol.app.domain.model.FastingProtocol
import com.metabol.app.domain.model.Range
import com.metabol.app.domain.model.UserProfile
import com.metabol.app.domain.model.WeightForecast
import com.metabol.app.domain.model.WeightGoalResult
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Projeções de perda de peso com jejum intermitente.
 *
 * - TMB: Mifflin-St Jeor.
 * - GET: TMB × fator de atividade.
 * - 1 kg de gordura ≈ 7.700 kcal de déficit acumulado.
 * - Déficit por protocolo: fração do GET (ver [FastingProtocol]).
 * - Trava clínica: déficit saudável de 500 a 1.000 kcal/dia (0,5 a 1 kg/semana); meta é
 *   agressiva se exigir mais de 1.100 kcal/dia ou consumo abaixo de 1.200 kcal (mulheres) /
 *   1.500 kcal (homens).
 *
 * São estimativas matemáticas; não consideram adaptação metabólica nem mudança de composição corporal.
 */
object WeightProjectionEngine {

    const val KCAL_PER_KG_FAT = 7700.0
    const val WATER_LOSS_MIN_KG = 0.5
    const val WATER_LOSS_MAX_KG = 1.5
    const val HEALTHY_DEFICIT_MIN = 500.0
    const val HEALTHY_DEFICIT_MAX = 1000.0
    const val AGGRESSIVE_DEFICIT_LIMIT = 1100.0
    const val INTAKE_FLOOR_FEMALE = 1200.0
    const val INTAKE_FLOOR_MALE = 1500.0

    /** Taxa metabólica basal (Mifflin-St Jeor), em kcal/dia. */
    fun bmr(p: UserProfile): Double {
        val base = 10 * p.weightKg + 6.25 * p.heightCm - 5 * p.age
        return base + if (p.sex == BiologicalSex.MALE) 5.0 else -161.0
    }

    /** Gasto energético total diário, em kcal/dia. */
    fun tdee(p: UserProfile): Double = bmr(p) * p.activity.factor

    fun intakeFloor(sex: BiologicalSex): Double =
        if (sex == BiologicalSex.MALE) INTAKE_FLOOR_MALE else INTAKE_FLOOR_FEMALE

    /** Modo PREVISÃO. */
    fun forecast(p: UserProfile, protocol: FastingProtocol, days: Int): WeightForecast {
        require(days > 0) { "days must be positive" }
        val tdee = tdee(p)
        val deficit = Range(tdee * protocol.minDeficit, tdee * protocol.maxDeficit)
        val fat = Range(deficit.min * days / KCAL_PER_KG_FAT, deficit.max * days / KCAL_PER_KG_FAT)
        val water = Range(WATER_LOSS_MIN_KG, WATER_LOSS_MAX_KG)
        val intake = Range(tdee - deficit.max, tdee - deficit.min)
        val floor = intakeFloor(p.sex)
        return WeightForecast(
            bmr = bmr(p),
            tdee = tdee,
            protocol = protocol,
            days = days,
            dailyDeficit = deficit,
            dailyIntake = intake,
            fatLossKg = fat,
            waterLossKg = water,
            totalLossKg = Range(fat.min + water.min, fat.max + water.max),
            intakeBelowFloor = intake.min < floor,
            intakeFloor = floor,
        )
    }

    /** Modo META_PRAZO (cálculo reverso) com trava de segurança clínica. */
    fun goal(p: UserProfile, targetKg: Double, days: Int): WeightGoalResult {
        require(targetKg > 0 && days > 0) { "target and days must be positive" }
        val bmr = bmr(p)
        val tdee = tdee(p)
        val floor = intakeFloor(p.sex)
        val required = targetKg * KCAL_PER_KG_FAT / days
        val requiredIntake = tdee - required

        val exceeds = required > AGGRESSIVE_DEFICIT_LIMIT
        val belowFloor = requiredIntake < floor
        if (!exceeds && !belowFloor) {
            return WeightGoalResult.Viable(
                bmr = bmr, tdee = tdee, targetKg = targetKg, days = days,
                requiredDailyDeficit = required,
                protocol = protocolFor(required, tdee),
                maxDailyIntake = requiredIntake,
                weeklyLossKg = required * 7 / KCAL_PER_KG_FAT,
            )
        }

        // Contraproposta: maior déficit saudável que ainda respeita o piso calórico.
        val healthyMax = min(HEALTHY_DEFICIT_MAX, tdee - floor)
        val counter = if (healthyMax <= 0) {
            null
        } else {
            val healthyMin = min(HEALTHY_DEFICIT_MIN, healthyMax)
            val totalKcal = targetKg * KCAL_PER_KG_FAT
            WeightGoalResult.CounterProposal(
                protocol = protocolFor(healthyMax, tdee),
                healthyDailyDeficit = Range(healthyMin, healthyMax),
                dailyIntake = tdee - healthyMax,
                lossInPeriodKg = Range(healthyMin * days / KCAL_PER_KG_FAT, healthyMax * days / KCAL_PER_KG_FAT),
                idealWeeks = weeks(totalKcal / healthyMax)..weeks(totalKcal / healthyMin),
            )
        }
        return WeightGoalResult.Aggressive(
            bmr = bmr, tdee = tdee, targetKg = targetKg, days = days,
            requiredDailyDeficit = required,
            requiredDailyIntake = requiredIntake,
            exceedsMaxDeficit = exceeds,
            belowIntakeFloor = belowFloor,
            intakeFloor = floor,
            counterProposal = counter,
        )
    }

    /** Protocolo mais leve cuja faixa de déficit alcança [dailyDeficit]; o mais intenso se nenhum alcançar. */
    fun protocolFor(dailyDeficit: Double, tdee: Double): FastingProtocol =
        FastingProtocol.entries.firstOrNull { tdee * it.maxDeficit >= dailyDeficit } ?: FastingProtocol.entries.last()

    private fun weeks(days: Double): Int = max(1, ceil(days / 7.0).toInt())
}
