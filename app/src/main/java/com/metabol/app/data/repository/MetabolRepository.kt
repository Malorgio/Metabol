package com.metabol.app.data.repository

import com.metabol.app.data.local.dao.FastingDao
import com.metabol.app.data.local.dao.MealDao
import com.metabol.app.data.local.toDomain
import com.metabol.app.data.local.toEntity
import com.metabol.app.data.local.toMealEntity
import com.metabol.app.data.store.FastingSessionFactory
import com.metabol.app.data.store.LogResult
import com.metabol.app.data.store.MetabolStore
import com.metabol.app.domain.model.FastingSession
import com.metabol.app.domain.model.Meal
import com.metabol.app.domain.model.MealAnalysis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Implementação Android do [MetabolStore], sobre Room. */
class MetabolRepository(
    private val mealDao: MealDao,
    private val fastingDao: FastingDao,
) : MetabolStore {

    override val recentMeals: Flow<List<Meal>> =
        mealDao.observeRecent().map { list -> list.map { it.toDomain() } }

    override val activeFast: Flow<FastingSession?> =
        fastingDao.observeActive().map { it?.toDomain() }

    override val completedFasts: Flow<List<FastingSession>> =
        fastingDao.observeCompleted().map { list -> list.map { it.toDomain() } }

    override suspend fun logMeal(analysis: MealAnalysis, timestamp: Long): LogResult {
        val mealId = mealDao.insertMealWithItems(
            analysis.toMealEntity(timestamp),
            analysis.items.map { it.toEntity() },
        )
        val session = FastingSessionFactory.forMeal(analysis, mealId, timestamp)
            ?: return LogResult.FastPreserved(mealId)
        val id = fastingDao.startNew(session.toEntity(), timestamp)
        return LogResult.FastStarted(mealId, session.copy(id = id))
    }

    override suspend fun deleteMeal(mealId: Long) {
        val startedActive = fastingDao.activeMealId() == mealId
        mealDao.deleteMeal(mealId)
        if (startedActive && fastingDao.activeCount() == 0) fastingDao.reopenLatest()
    }

    override suspend fun startFast(at: Long): FastingSession {
        val session = FastingSessionFactory.manual(at)
        val id = fastingDao.startNew(session.toEntity(), at)
        return session.copy(id = id)
    }

    override suspend fun endFast(at: Long) {
        fastingDao.closeActive(at)
    }
}
