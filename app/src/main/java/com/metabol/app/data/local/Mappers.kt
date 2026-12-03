package com.metabol.app.data.local

import com.metabol.app.data.local.entity.FastingSessionEntity
import com.metabol.app.data.local.entity.FoodItemEntity
import com.metabol.app.data.local.entity.MealEntity
import com.metabol.app.data.local.entity.MealWithItems
import com.metabol.app.domain.engine.MetabolicCalculator
import com.metabol.app.domain.model.FastingPlan
import com.metabol.app.domain.model.FastingSession
import com.metabol.app.domain.model.FoodItem
import com.metabol.app.domain.model.Meal
import com.metabol.app.domain.model.MealAnalysis

fun FoodItemEntity.toDomain() = FoodItem(
    name = name, quantityLabel = quantityLabel, grams = grams, kcal = kcal, carbs = carbs,
    fiber = fiber, protein = protein, fat = fat, glycemicIndex = glycemicIndex,
    insulinIndex = insulinIndex, category = category, containsDairy = containsDairy, source = source,
)

fun FoodItem.toEntity(mealId: Long = 0) = FoodItemEntity(
    mealId = mealId, name = name, quantityLabel = quantityLabel, grams = grams, kcal = kcal,
    carbs = carbs, fiber = fiber, protein = protein, fat = fat, glycemicIndex = glycemicIndex,
    insulinIndex = insulinIndex, category = category, containsDairy = containsDairy, source = source,
)

/** As métricas são recalculadas a partir dos itens — fonte única de verdade. */
fun MealWithItems.toDomain(): Meal {
    val items = items.map { it.toDomain() }
    return Meal(
        id = meal.id,
        timestamp = meal.timestamp,
        rawInput = meal.rawInput,
        items = items,
        metrics = MetabolicCalculator.calculate(items),
    )
}

fun MealAnalysis.toMealEntity(timestamp: Long) = MealEntity(
    timestamp = timestamp,
    rawInput = rawInput,
    totalKcal = metrics.totalKcal,
    glycemicLoad = metrics.glycemicLoad,
    insulinLoad = metrics.insulinLoad,
)

fun FastingSessionEntity.toDomain() = FastingSession(
    id = id,
    mealId = mealId,
    startTime = startTime,
    endTime = endTime,
    plan = FastingPlan(digestionEndHours, fatBurningStartHours, ketosisStartHours, mealIntensity),
    glycemicLoad = glycemicLoad,
    insulinLoad = insulinLoad,
)

fun FastingSession.toEntity() = FastingSessionEntity(
    id = id,
    mealId = mealId,
    startTime = startTime,
    endTime = endTime,
    digestionEndHours = plan.digestionEndHours,
    fatBurningStartHours = plan.fatBurningStartHours,
    ketosisStartHours = plan.ketosisStartHours,
    mealIntensity = plan.mealIntensity,
    glycemicLoad = glycemicLoad,
    insulinLoad = insulinLoad,
)
