package com.metabol.app.data.repository

import android.content.Context
import com.metabol.app.data.store.ProfileStore
import com.metabol.app.domain.model.ActivityLevel
import com.metabol.app.domain.model.BiologicalSex
import com.metabol.app.domain.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Implementação Android do [ProfileStore], em SharedPreferences (não exige migração do Room). */
class PreferencesProfileStore(context: Context) : ProfileStore {

    private val prefs = context.getSharedPreferences("metabol_profile", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(read())

    override val profile: StateFlow<UserProfile?> = state

    override suspend fun save(profile: UserProfile) {
        prefs.edit()
            .putInt("age", profile.age)
            .putString("sex", profile.sex.name)
            .putFloat("height", profile.heightCm.toFloat())
            .putFloat("weight", profile.weightKg.toFloat())
            .putString("activity", profile.activity.name)
            .apply()
        state.value = profile
    }

    private fun read(): UserProfile? {
        if (!prefs.contains("age")) return null
        return runCatching {
            UserProfile(
                age = prefs.getInt("age", 0),
                sex = BiologicalSex.valueOf(prefs.getString("sex", null)!!),
                heightCm = prefs.getFloat("height", 0f).toDouble(),
                weightKg = prefs.getFloat("weight", 0f).toDouble(),
                activity = ActivityLevel.valueOf(prefs.getString("activity", null)!!),
            )
        }.getOrNull()
    }
}
