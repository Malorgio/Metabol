package com.metabol.app.data.local

import androidx.room.TypeConverter
import com.metabol.app.domain.model.FoodCategory
import com.metabol.app.domain.model.NutritionSource

class Converters {
    @TypeConverter fun fromCategory(value: FoodCategory): String = value.name
    @TypeConverter fun toCategory(value: String): FoodCategory = FoodCategory.fromString(value)
    @TypeConverter fun fromSource(value: NutritionSource): String = value.name
    @TypeConverter fun toSource(value: String): NutritionSource =
        NutritionSource.entries.firstOrNull { it.name == value } ?: NutritionSource.LOCAL_DATABASE
}
