package com.metabol.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.metabol.app.domain.model.FoodCategory
import com.metabol.app.domain.model.NutritionSource

@Entity(tableName = "meals", indices = [Index("timestamp")])
data class MealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val rawInput: String,
    // Totais desnormalizados para consultas/relatórios rápidos
    val totalKcal: Double,
    val glycemicLoad: Double,
    val insulinLoad: Double,
)

@Entity(
    tableName = "food_items",
    foreignKeys = [
        ForeignKey(
            entity = MealEntity::class,
            parentColumns = ["id"],
            childColumns = ["mealId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("mealId")],
)
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mealId: Long,
    val name: String,
    val quantityLabel: String,
    val grams: Double,
    val kcal: Double,
    val carbs: Double,
    val fiber: Double,
    val protein: Double,
    val fat: Double,
    val glycemicIndex: Int,
    val insulinIndex: Int,
    val category: FoodCategory,
    val containsDairy: Boolean,
    val source: NutritionSource,
)

@Entity(
    tableName = "fasting_sessions",
    foreignKeys = [
        ForeignKey(
            entity = MealEntity::class,
            parentColumns = ["id"],
            childColumns = ["mealId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("mealId"), Index("startTime")],
)
data class FastingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mealId: Long?,
    val startTime: Long,
    val endTime: Long?,
    val digestionEndHours: Double,
    val fatBurningStartHours: Double,
    val ketosisStartHours: Double,
    val mealIntensity: Double,
    val glycemicLoad: Double,
    val insulinLoad: Double,
)

data class MealWithItems(
    @Embedded val meal: MealEntity,
    @Relation(parentColumn = "id", entityColumn = "mealId")
    val items: List<FoodItemEntity>,
)
