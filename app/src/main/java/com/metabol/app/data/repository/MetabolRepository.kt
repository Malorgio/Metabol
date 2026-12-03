package com.metabol.app.data.repository

import com.metabol.app.data.local.dao.FastingDao
import com.metabol.app.data.local.dao.MealDao
import com.metabol.app.data.local.entity.FastingSessionEntity
import com.metabol.app.data.local.toDomain
import com.metabol.app.data.local.toEntity
import com.metabol.app.data.local.toMealEntity
import com.metabol.app.domain.engine.FastingEngine
import com.metabol.app.domain.model.FastingSession
import com.metabol.app.domain.model.Meal
import com.metabol.app.domain.model.MealAnalysis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

sealed interface LogResult {
    /** Refeição salva e novo jejum iniciado. */
    data class FastStarted(val mealId: Long, val session: FastingSession) : LogResult
    /** Refeição salva, mas compatível com jejum (ex.: café preto): o cronômetro continua. */
    data class FastPreserved(val mealId: Long) : LogResult
}

class MetabolRepository(
    private val mealDao: MealDao,
    private val fastingDao: FastingDao,
) {
    val recentMeals: Flow<List<Meal>> =
        mealDao.observeRecent().map { list -> list.map { it.toDomain() } }

    val activeFast: Flow<FastingSession?> =
        fastingDao.observeActive().map { it?.toDomain() }

    val completedFasts: Flow<List<FastingSession>> =
        fastingDao.observeCompleted().map { list -> list.map { it.toDomain() } }

    /**
     * Salva a refeição e — se ela gerar resposta insulínica relevante — encerra o jejum
     * atual e inicia automaticamente um novo, com metas calculadas pelo [FastingEngine].
     */
    suspend fun logMeal(analysis: MealAnalysis, timestamp: Long = System.currentTimeMillis()): LogResult {
        val mealId = mealDao.insertMealWithItems(
            analysis.toMealEntity(timestamp),
            analysis.items.map { it.toEntity() },
        )
        if (analysis.metrics.isFastingSafe) return LogResult.FastPreserved(mealId)

        val plan = FastingEngine.plan(analysis.metrics)
        val entity = FastingSessionEntity(
            mealId = mealId,
            startTime = timestamp,
            endTime = null,
            digestionEndHours = plan.digestionEndHours,
            fatBurningStartHours = plan.fatBurningStartHours,
            ketosisStartHours = plan.ketosisStartHours,
            mealIntensity = plan.mealIntensity,
            glycemicLoad = analysis.metrics.glycemicLoad,
            insulinLoad = analysis.metrics.insulinLoad,
        )
        val id = fastingDao.startNew(entity, timestamp)
        return LogResult.FastStarted(mealId, entity.copy(id = id).toDomain())
    }

    /** Apaga a refeição (e o jejum que ela iniciou); se não sobrar jejum ativo, reabre o anterior. */
    suspend fun deleteMeal(mealId: Long) {
        mealDao.deleteMeal(mealId)
        if (fastingDao.activeCount() == 0) fastingDao.reopenLatest()
    }
}
