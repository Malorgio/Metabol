package com.metabol.app.data.nutrition

import com.metabol.app.domain.engine.MetabolicCalculator
import com.metabol.app.domain.model.MealAnalysis

/** Converte texto livre em alimentos + métricas metabólicas. */
interface NutritionAnalyzer {
    suspend fun analyze(text: String): MealAnalysis
}

/** Analisador 100% offline baseado na base brasileira estruturada. */
class LocalNutritionAnalyzer(
    private val parser: NaturalLanguageMealParser = NaturalLanguageMealParser(),
) : NutritionAnalyzer {

    override suspend fun analyze(text: String): MealAnalysis = analyzeSync(text)

    fun analyzeSync(text: String): MealAnalysis {
        val parsed = parser.parse(text)
        val items = parsed.foods.map { it.toFoodItem() }
        return MealAnalysis(
            rawInput = text.trim(),
            items = items,
            unrecognized = parsed.unrecognized,
            metrics = MetabolicCalculator.calculate(items),
        )
    }
}

/**
 * Usa a base local e, se houver trechos não reconhecidos e a IA estiver configurada,
 * envia SOMENTE esses trechos ao Claude. Falhas de rede nunca bloqueiam o registro:
 * o resultado local é sempre retornado.
 */
class HybridNutritionAnalyzer(
    private val local: LocalNutritionAnalyzer,
    private val ai: ClaudeNutritionAnalyzer?,
) : NutritionAnalyzer {

    val aiEnabled: Boolean get() = ai != null

    override suspend fun analyze(text: String): MealAnalysis {
        val base = local.analyzeSync(text)
        val claude = ai
        if (claude == null || base.unrecognized.isEmpty()) return base

        val aiItems = runCatching { claude.extractFoods(base.unrecognized.joinToString(", ")) }
            .getOrElse { return base }
        if (aiItems.isEmpty()) return base

        val items = base.items + aiItems
        return base.copy(
            items = items,
            unrecognized = emptyList(),
            metrics = MetabolicCalculator.calculate(items),
            usedAi = true,
        )
    }
}
