package com.metabol.app.domain.model

enum class ImpactLevel(val label: String) {
    LOW("Baixo"), MODERATE("Moderado"), HIGH("Alto")
}

/** Resultado consolidado dos cálculos metabólicos de uma refeição. */
data class MetabolicMetrics(
    val totalKcal: Double,
    val carbs: Double,
    val fiber: Double,
    val netCarbs: Double,
    val protein: Double,
    val fat: Double,
    /** IG médio ponderado pelos carboidratos disponíveis de cada item. */
    val averageGlycemicIndex: Double,
    val glycemicLoad: Double,
    val glycemicLoadLevel: ImpactLevel,
    /** Carga insulinêmica estimada em "gramas-equivalentes de glicose". */
    val insulinLoad: Double,
    val insulinImpact: ImpactLevel,
    /** 0..1 — posição do marcador na barra de impacto insulínico. */
    val insulinScore: Float,
    /** Fração do estímulo insulínico atribuída aos carboidratos (0..1). */
    val carbDrivenShare: Float,
    /** Fração atribuída a proteínas/laticínios (0..1). */
    val proteinDrivenShare: Float,
    val hasDairy: Boolean,
    /** Refeição praticamente sem energia/insulina (café preto, chá, água): não quebra o jejum. */
    val isFastingSafe: Boolean,
) {
    val carbKcal: Double get() = carbs * 4
    val proteinKcal: Double get() = protein * 4
    val fatKcal: Double get() = fat * 9

    companion object {
        val EMPTY = MetabolicMetrics(
            0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, ImpactLevel.LOW, 0.0,
            ImpactLevel.LOW, 0f, 0f, 0f, hasDairy = false, isFastingSafe = true,
        )
    }
}

data class Meal(
    val id: Long = 0,
    val timestamp: Long,
    val rawInput: String,
    val items: List<FoodItem>,
    val metrics: MetabolicMetrics,
)

/** Resultado da análise de um texto em linguagem natural (antes de ser salvo). */
data class MealAnalysis(
    val rawInput: String,
    val items: List<FoodItem>,
    val unrecognized: List<String>,
    val metrics: MetabolicMetrics,
    val usedAi: Boolean = false,
) {
    val isEmpty: Boolean get() = items.isEmpty()
}
