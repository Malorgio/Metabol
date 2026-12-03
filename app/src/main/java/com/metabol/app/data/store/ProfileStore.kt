package com.metabol.app.data.store

import com.metabol.app.domain.model.FastingProtocol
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

    /** Protocolo de jejum escolhido como meta (define o tamanho do anel). Padrão: 16:8. */
    val fastingGoal: Flow<FastingProtocol>
    suspend fun saveFastingGoal(protocol: FastingProtocol)
}

/** Implementação em memória — para testes e previews. */
class InMemoryProfileStore(initial: UserProfile? = null, goal: FastingProtocol = FastingProtocol.P16_8) : ProfileStore {
    private val state = MutableStateFlow(initial)
    private val goalState = MutableStateFlow(goal)
    override val profile: StateFlow<UserProfile?> = state
    override suspend fun save(profile: UserProfile) { state.value = profile }
    override val fastingGoal: StateFlow<FastingProtocol> = goalState
    override suspend fun saveFastingGoal(protocol: FastingProtocol) { goalState.value = protocol }
}
