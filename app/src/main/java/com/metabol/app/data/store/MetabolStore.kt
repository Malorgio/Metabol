package com.metabol.app.data.store

import com.metabol.app.domain.engine.FastingEngine
import com.metabol.app.domain.model.FastingSession
import com.metabol.app.domain.model.Meal
import com.metabol.app.domain.model.MealAnalysis
import kotlinx.coroutines.flow.Flow

sealed interface LogResult {
    /** Refeição salva e novo jejum iniciado. */
    data class FastStarted(val mealId: Long, val session: FastingSession) : LogResult
    /** Refeição salva, mas compatível com jejum (ex.: café preto): o cronômetro continua. */
    data class FastPreserved(val mealId: Long) : LogResult
}

/**
 * Persistência de refeições e jejuns, independente de plataforma.
 * Android: Room (`MetabolRepository`). Windows/macOS: arquivo JSON (`JsonFileStore`).
 */
interface MetabolStore {
    val recentMeals: Flow<List<Meal>>
    val activeFast: Flow<FastingSession?>
    val completedFasts: Flow<List<FastingSession>>

    /**
     * Salva a refeição e — se ela gerar resposta insulínica relevante — encerra o jejum
     * atual e inicia automaticamente um novo.
     */
    suspend fun logMeal(analysis: MealAnalysis, timestamp: Long = System.currentTimeMillis()): LogResult

    /** Apaga a refeição (e o jejum que ela iniciou); se não sobrar jejum ativo, reabre o anterior. */
    suspend fun deleteMeal(mealId: Long)
}

object FastingSessionFactory {
    /** Jejum iniciado por esta refeição, ou `null` se ela não quebra o jejum. */
    fun forMeal(analysis: MealAnalysis, mealId: Long, timestamp: Long): FastingSession? {
        if (analysis.metrics.isFastingSafe) return null
        return FastingSession(
            id = 0,
            mealId = mealId,
            startTime = timestamp,
            endTime = null,
            plan = FastingEngine.plan(analysis.metrics),
            glycemicLoad = analysis.metrics.glycemicLoad,
            insulinLoad = analysis.metrics.insulinLoad,
        )
    }
}
