package com.metabol.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.metabol.app.data.local.entity.FoodItemEntity
import com.metabol.app.data.local.entity.MealEntity
import com.metabol.app.data.local.entity.MealWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {

    @Transaction
    @Query("SELECT * FROM meals ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int = 50): Flow<List<MealWithItems>>

    @Transaction
    @Query("SELECT * FROM meals WHERE timestamp BETWEEN :from AND :to ORDER BY timestamp DESC")
    fun observeBetween(from: Long, to: Long): Flow<List<MealWithItems>>

    @Insert
    suspend fun insertMeal(meal: MealEntity): Long

    @Insert
    suspend fun insertItems(items: List<FoodItemEntity>)

    @Transaction
    suspend fun insertMealWithItems(meal: MealEntity, items: List<FoodItemEntity>): Long {
        val id = insertMeal(meal)
        insertItems(items.map { it.copy(mealId = id) })
        return id
    }

    @Query("DELETE FROM meals WHERE id = :mealId")
    suspend fun deleteMeal(mealId: Long)
}
