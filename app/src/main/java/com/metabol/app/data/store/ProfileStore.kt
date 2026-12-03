package com.metabol.app.data.store

import com.metabol.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Perfil biométrico do usuário (idade, sexo, altura, peso, atividade), usado nas projeções de peso.
 * Android: SharedPreferences. Windows/macOS: arquivo JSON.
 */
interface ProfileStore {
    val profile: Flow<UserProfile?>
    suspend fun save(profile: UserProfile)
}

/** Implementação em memória — para testes e previews. */
class InMemoryProfileStore(initial: UserProfile? = null) : ProfileStore {
    private val state = MutableStateFlow(initial)
    override val profile: StateFlow<UserProfile?> = state
    override suspend fun save(profile: UserProfile) { state.value = profile }
}
