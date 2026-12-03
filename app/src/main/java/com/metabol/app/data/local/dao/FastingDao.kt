package com.metabol.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.metabol.app.data.local.entity.FastingSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FastingDao {

    @Query("SELECT * FROM fasting_sessions WHERE endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    fun observeActive(): Flow<FastingSessionEntity?>

    @Query("SELECT * FROM fasting_sessions WHERE endTime IS NOT NULL ORDER BY startTime DESC LIMIT :limit")
    fun observeCompleted(limit: Int = 30): Flow<List<FastingSessionEntity>>

    @Insert
    suspend fun insert(session: FastingSessionEntity): Long

    /** Fecha o jejum ativo; nunca antes do próprio início (refeição registrada com horário anterior). */
    @Query("UPDATE fasting_sessions SET endTime = MAX(:endTime, startTime) WHERE endTime IS NULL")
    suspend fun closeActive(endTime: Long)

    @Query("SELECT mealId FROM fasting_sessions WHERE endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    suspend fun activeMealId(): Long?

    @Query("SELECT COUNT(*) FROM fasting_sessions WHERE endTime IS NULL")
    suspend fun activeCount(): Int

    /** Reabre o jejum mais recente (usado quando a refeição que o encerrou é apagada). */
    @Query(
        "UPDATE fasting_sessions SET endTime = NULL WHERE id = " +
            "(SELECT id FROM fasting_sessions ORDER BY startTime DESC LIMIT 1)",
    )
    suspend fun reopenLatest()

    /** Troca o jejum ativo por um novo, atomicamente. */
    @Transaction
    suspend fun startNew(session: FastingSessionEntity, now: Long): Long {
        closeActive(now)
        return insert(session)
    }
}
