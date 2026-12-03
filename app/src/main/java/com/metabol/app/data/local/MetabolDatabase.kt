package com.metabol.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.metabol.app.data.local.dao.FastingDao
import com.metabol.app.data.local.dao.MealDao
import com.metabol.app.data.local.entity.FastingSessionEntity
import com.metabol.app.data.local.entity.FoodItemEntity
import com.metabol.app.data.local.entity.MealEntity

@Database(
    entities = [MealEntity::class, FoodItemEntity::class, FastingSessionEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class MetabolDatabase : RoomDatabase() {
    abstract fun mealDao(): MealDao
    abstract fun fastingDao(): FastingDao

    companion object {
        fun build(context: Context): MetabolDatabase =
            Room.databaseBuilder(context, MetabolDatabase::class.java, "metabol.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
