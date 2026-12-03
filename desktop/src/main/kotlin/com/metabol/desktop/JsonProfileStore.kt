package com.metabol.desktop

import com.metabol.app.data.store.ProfileStore
import com.metabol.app.domain.model.ActivityLevel
import com.metabol.app.domain.model.BiologicalSex
import com.metabol.app.domain.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

/** Implementação desktop do [ProfileStore]: um pequeno arquivo JSON ao lado dos dados. */
class JsonProfileStore(private val file: Path) : ProfileStore {

    @Serializable
    private data class Stored(val age: Int, val sex: String, val heightCm: Double, val weightKg: Double, val activity: String)

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val state = MutableStateFlow(load())

    override val profile: StateFlow<UserProfile?> = state

    override suspend fun save(profile: UserProfile) {
        val text = json.encodeToString(
            Stored.serializer(),
            Stored(profile.age, profile.sex.name, profile.heightCm, profile.weightKg, profile.activity.name),
        )
        withContext(Dispatchers.IO) {
            Files.createDirectories(file.parent)
            val tmp = file.resolveSibling(file.fileName.toString() + ".tmp")
            Files.writeString(tmp, text)
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING)
        }
        state.value = profile
    }

    private fun load(): UserProfile? = runCatching {
        if (!Files.exists(file)) return null
        val s = json.decodeFromString(Stored.serializer(), Files.readString(file))
        UserProfile(s.age, BiologicalSex.valueOf(s.sex), s.heightCm, s.weightKg, ActivityLevel.valueOf(s.activity))
    }.getOrNull()
}
