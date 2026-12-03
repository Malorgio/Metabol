package com.metabol.app.di

import android.content.Context
import com.metabol.app.BuildConfig
import com.metabol.app.data.local.MetabolDatabase
import com.metabol.app.data.nutrition.ClaudeNutritionAnalyzer
import com.metabol.app.data.nutrition.HybridNutritionAnalyzer
import com.metabol.app.data.nutrition.LocalNutritionAnalyzer
import com.metabol.app.data.repository.MetabolRepository
import com.metabol.app.data.repository.PreferencesProfileStore

/** Injeção de dependência manual (sem Hilt) — simples e explícita. */
class AppContainer(context: Context) {

    private val database: MetabolDatabase = MetabolDatabase.build(context)

    val repository = MetabolRepository(database.mealDao(), database.fastingDao())

    val profileStore = PreferencesProfileStore(context)

    val localAnalyzer = LocalNutritionAnalyzer()

    private val claudeAnalyzer: ClaudeNutritionAnalyzer? =
        BuildConfig.ANTHROPIC_API_KEY.takeIf { it.isNotBlank() }
            ?.let { ClaudeNutritionAnalyzer(apiKey = it, model = BuildConfig.CLAUDE_MODEL) }

    val hybridAnalyzer = HybridNutritionAnalyzer(localAnalyzer, claudeAnalyzer)
}
