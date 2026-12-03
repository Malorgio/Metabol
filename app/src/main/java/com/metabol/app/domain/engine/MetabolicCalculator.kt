package com.metabol.app.domain.engine

import com.metabol.app.domain.model.FoodCategory
import com.metabol.app.domain.model.FoodItem
import com.metabol.app.domain.model.ImpactLevel
import com.metabol.app.domain.model.MetabolicMetrics

/**
 * Cálculos metabólicos de uma refeição.
 *
 * Modelo:
 *  - **IG médio**: média do IG de cada item ponderada pelos carboidratos disponíveis.
 *  - **Carga glicêmica (CG)**: Σ IG × carboidratos disponíveis / 100.
 *    Faixas clássicas: < 10 baixa, 10–19 média, ≥ 20 alta.
 *  - **Carga insulinêmica (CI)**: Σ FII/100 × kcal/4. Como o FII é medido em porções de
 *    1000 kJ comparadas a 1000 kJ de glicose, kcal/4 converte a energia do item em "gramas de
 *    glicose isoenergéticas"; o resultado é o equivalente em gramas de glicose que provocaria a
 *    mesma resposta insulínica. Isso captura o efeito de proteínas e laticínios que o IG ignora
 *    (ex.: pão de queijo, iogurte, whey).
 *    Faixas: < 20 baixa, 20–39 moderada, ≥ 40 alta.
 */
object MetabolicCalculator {

    const val GL_LOW_MAX = 10.0
    const val GL_MODERATE_MAX = 20.0
    const val INSULIN_LOW_MAX = 20.0
    const val INSULIN_MODERATE_MAX = 40.0

    /** CI que corresponde ao fim da barra visual (100%). */
    const val INSULIN_SCALE_MAX = 60.0

    /** Limites abaixo dos quais o consumo não interrompe o jejum. */
    const val FASTING_SAFE_MAX_KCAL = 25.0
    const val FASTING_SAFE_MAX_INSULIN_LOAD = 2.0

    fun calculate(items: List<FoodItem>): MetabolicMetrics {
        if (items.isEmpty()) return MetabolicMetrics.EMPTY

        val kcal = items.sumOf { it.kcal }
        val carbs = items.sumOf { it.carbs }
        val fiber = items.sumOf { it.fiber }
        val netCarbs = items.sumOf { it.netCarbs }
        val protein = items.sumOf { it.protein }
        val fat = items.sumOf { it.fat }

        val glycemicLoad = items.sumOf { it.glycemicLoad }
        val averageGi = if (netCarbs > 0.0) glycemicLoad * 100.0 / netCarbs else 0.0

        val insulinLoad = items.sumOf { insulinLoadOf(it) }

        // Decomposição do estímulo insulínico: carboidrato (pelo IG) vs. proteína (por fonte).
        val carbStimulus = glycemicLoad
        val proteinStimulus = items.sumOf { it.protein * proteinInsulinFactor(it) }
        val totalStimulus = carbStimulus + proteinStimulus
        val carbShare = if (totalStimulus > 0) (carbStimulus / totalStimulus).toFloat() else 0f
        val proteinShare = if (totalStimulus > 0) (proteinStimulus / totalStimulus).toFloat() else 0f

        return MetabolicMetrics(
            totalKcal = kcal,
            carbs = carbs,
            fiber = fiber,
            netCarbs = netCarbs,
            protein = protein,
            fat = fat,
            averageGlycemicIndex = averageGi,
            glycemicLoad = glycemicLoad,
            glycemicLoadLevel = glycemicLoadLevel(glycemicLoad),
            insulinLoad = insulinLoad,
            insulinImpact = insulinLevel(insulinLoad),
            insulinScore = (insulinLoad / INSULIN_SCALE_MAX).coerceIn(0.0, 1.0).toFloat(),
            carbDrivenShare = carbShare,
            proteinDrivenShare = proteinShare,
            hasDairy = items.any { it.containsDairy },
            isFastingSafe = kcal <= FASTING_SAFE_MAX_KCAL && insulinLoad <= FASTING_SAFE_MAX_INSULIN_LOAD,
        )
    }

    /** Carga insulinêmica de um item (g-equivalentes de glicose). */
    fun insulinLoadOf(item: FoodItem): Double = item.insulinIndex / 100.0 * (item.kcal / 4.0)

    fun glycemicLoadLevel(gl: Double): ImpactLevel = when {
        gl < GL_LOW_MAX -> ImpactLevel.LOW
        gl < GL_MODERATE_MAX -> ImpactLevel.MODERATE
        else -> ImpactLevel.HIGH
    }

    fun insulinLevel(load: Double): ImpactLevel = when {
        load < INSULIN_LOW_MAX -> ImpactLevel.LOW
        load < INSULIN_MODERATE_MAX -> ImpactLevel.MODERATE
        else -> ImpactLevel.HIGH
    }

    /**
     * Quanto cada grama de proteína estimula insulina, relativo a 1 g de carboidrato de IG 100.
     * Proteínas do soro do leite (whey) e laticínios são fortemente insulinogênicos
     * (aminoácidos de cadeia ramificada + incretinas), carnes moderadamente, vegetais pouco.
     */
    fun proteinInsulinFactor(item: FoodItem): Double = when {
        item.containsDairy -> 1.2
        item.category == FoodCategory.MEAT ||
            item.category == FoodCategory.FISH ||
            item.category == FoodCategory.EGG -> 0.6
        else -> 0.35
    }

    /**
     * Estima o FII de um alimento sem valor tabelado (ex.: retornado pela IA),
     * a partir da mesma decomposição carboidrato/proteína usada acima.
     * Para glicose pura o resultado é 100, mantendo a escala do FII.
     */
    fun estimateInsulinIndex(
        kcal: Double,
        netCarbs: Double,
        protein: Double,
        glycemicIndex: Int,
        category: FoodCategory,
        containsDairy: Boolean,
    ): Int {
        if (kcal <= 0.5) return 0
        val probe = FoodItem(
            name = "", quantityLabel = "", grams = 0.0, kcal = kcal, carbs = netCarbs, fiber = 0.0,
            protein = protein, fat = 0.0, glycemicIndex = glycemicIndex, insulinIndex = 0,
            category = category, containsDairy = containsDairy,
        )
        val stimulus = netCarbs * glycemicIndex / 100.0 + protein * proteinInsulinFactor(probe)
        return (stimulus / (kcal / 4.0) * 100.0).coerceIn(0.0, 160.0).toInt()
    }
}
