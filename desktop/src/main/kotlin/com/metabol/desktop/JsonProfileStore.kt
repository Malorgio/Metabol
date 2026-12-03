package com.metabol.desktop

import com.metabol.app.data.store.ProfileStore
import com.metabol.app.domain.model.ActivityLevel
import com.metabol.app.domain.model.BiologicalSex
import com.metabol.app.domain.model.FastingProtocol
import com.metabol.app.domain.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

/**
 * Implementação desktop do [ProfileStore]: um pequeno arquivo JSON ao lado dos dados.
 * Os campos são opcionais para que a meta de jejum possa existir antes do perfil (e para ler
 * arquivos de versões anteriores, que não tinham a meta).
 */
class JsonProfileStore(private val file: Path) : ProfileStore {

    @Serializable
    private data class Stored(
        val age: Int? = null,
        val sex: String? = null,
        val heightCm: Double? = null,
        val weightKg: Double? = null,
        val activity: String? = null,
        val fastingGoal: String? = null,
    )

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val mutex = Mutex()
    private var stored = load()
    private val state = MutableStateFlow(stored.toProfile())
    private val goalState = MutableStateFlow(
        stored.fastingGoal?.let { n -> FastingProtocol.entries.firstOrNull { it.name == n } } ?: FastingProtocol.P16_8,
    )

    override val profile: StateFlow<UserProfile?> = state
    override val fastingGoal: StateFlow<FastingProtocol> = goalState

    override suspend fun save(profile: UserProfile) {
        write { it.copy(age = profile.age, sex = profile.sex.name, heightCm = profile.heightCm, weightKg = profile.weightKg, activity = profile.activity.name) }
        state.value = profile
    }

    override suspend fun saveFastingGoal(protocol: FastingProtocol) {
        write { it.copy(fastingGoal = protocol.name) }
        goalState.value = protocol
    }

    private suspend fun write(change: (Stored) -> Stored) = mutex.withLock {
        val next = change(stored)
        val text = json.encodeToString(Stored.serializer(), next)
        withContext(Dispatchers.IO) {
            Files.createDirectories(file.toAbsolutePath().parent)
            val tmp = file.resolveSibling(file.fileName.toString() + ".tmp")
            Files.writeString(tmp, text)
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING)
        }
        stored = next
    }

    private fun load(): Stored = runCatching {
        if (!Files.exists(file)) Stored() else json.decodeFromString(Stored.serializer(), Files.readString(file))
    }.getOrDefault(Stored())

    private fun Stored.toProfile(): UserProfile? = runCatching {
        UserProfile(age!!, BiologicalSex.valueOf(sex!!), heightCm!!, weightKg!!, ActivityLevel.valueOf(activity!!))
    }.getOrNull()
}
