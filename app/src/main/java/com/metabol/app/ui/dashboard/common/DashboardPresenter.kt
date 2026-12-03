package com.metabol.app.ui.dashboard.common

import com.metabol.app.data.nutrition.HybridNutritionAnalyzer
import com.metabol.app.data.nutrition.LocalNutritionAnalyzer
import com.metabol.app.data.store.LogResult
import com.metabol.app.data.store.InMemoryProfileStore
import com.metabol.app.data.store.MetabolStore
import com.metabol.app.data.store.ProfileStore
import com.metabol.app.domain.model.UserProfile
import com.metabol.app.domain.engine.FastingEngine
import com.metabol.app.domain.engine.FastingStats
import com.metabol.app.domain.engine.FastingStatsCalculator
import com.metabol.app.domain.model.FastingProtocol
import com.metabol.app.domain.model.FastingSession
import com.metabol.app.domain.model.FastingStatus
import com.metabol.app.domain.model.Meal
import com.metabol.app.domain.model.MealAnalysis
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class DashboardUiState(
    val input: String = "",
    /** Pré-visualização ao vivo (base local) enquanto o usuário digita. */
    val preview: MealAnalysis? = null,
    val isSubmitting: Boolean = false,
    val lastMeal: Meal? = null,
    val recentMeals: List<Meal> = emptyList(),
    val fasting: FastingStatus? = null,
    val completedFasts: Int = 0,
    val aiEnabled: Boolean = false,
    val message: String? = null,
    /** Perfil biométrico para as projeções; `null` até o usuário preencher. */
    val profile: UserProfile? = null,
    /** Protocolo escolhido como meta: o anel do jejum mede até [FastingProtocol.fastingHours]. */
    val fastingGoal: FastingProtocol = FastingProtocol.P16_8,
    val stats: FastingStats = FastingStats.EMPTY,
)

private data class Persisted(
    val completed: List<FastingSession>,
    val active: FastingSession?,
    val profile: UserProfile?,
    val goal: FastingProtocol,
)

private data class Transient(
    val input: String = "",
    val isSubmitting: Boolean = false,
    val message: String? = null,
)

/**
 * Lógica da tela principal, independente de plataforma. No Android é hospedada por um
 * `ViewModel` (escopo `viewModelScope`); no desktop, por um escopo da aplicação.
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class DashboardPresenter(
    private val scope: CoroutineScope,
    private val store: MetabolStore,
    private val localAnalyzer: LocalNutritionAnalyzer,
    private val analyzer: HybridNutritionAnalyzer,
    private val clock: () -> Long = System::currentTimeMillis,
    started: SharingStarted = SharingStarted.WhileSubscribed(5_000),
    private val profileStore: ProfileStore = InMemoryProfileStore(),
) {
    private val transient = MutableStateFlow(Transient())

    private val preview: Flow<MealAnalysis?> = transient
        .map { it.input }
        .distinctUntilChanged()
        .debounce(250)
        .mapLatest { input -> input.takeIf { it.isNotBlank() }?.let { localAnalyzer.analyze(it) } }

    /** Pulso de 1 s que move o cronômetro de jejum. */
    private val ticker: Flow<Long> = flow {
        while (true) {
            emit(clock())
            delay(1_000)
        }
    }

    private val fastingStatus: Flow<FastingStatus?> =
        combine(store.activeFast, ticker) { session, now ->
            session?.let { FastingEngine.status(it, now) }
        }

    private val persisted: Flow<Persisted> = combine(
        store.completedFasts,
        store.activeFast,
        profileStore.profile,
        profileStore.fastingGoal,
    ) { c, a, p, g -> Persisted(c, a, p, g) }

    val uiState: StateFlow<DashboardUiState> = combine(
        transient,
        preview,
        store.recentMeals,
        fastingStatus,
        persisted,
    ) { t, pv, meals, fast, ps ->
        DashboardUiState(
            input = t.input,
            preview = pv.takeIf { t.input.isNotBlank() },
            isSubmitting = t.isSubmitting,
            lastMeal = meals.firstOrNull(),
            recentMeals = meals,
            fasting = fast,
            completedFasts = ps.completed.size,
            aiEnabled = analyzer.aiEnabled,
            message = t.message,
            profile = ps.profile,
            fastingGoal = ps.goal,
            stats = FastingStatsCalculator.compute(ps.completed, ps.active, ps.goal.fastingHours, fast?.now ?: clock()),
        )
    }.stateIn(scope, started, DashboardUiState(aiEnabled = analyzer.aiEnabled))

    fun onInputChange(text: String) = transient.update { it.copy(input = text) }

    fun onMessageShown() = transient.update { it.copy(message = null) }

    /** Registra a refeição; [minutesAgo] permite informar que ela foi feita mais cedo. */
    fun submitMeal(minutesAgo: Int = 0) {
        val text = transient.value.input.trim()
        if (text.isBlank() || transient.value.isSubmitting) return
        transient.update { it.copy(isSubmitting = true) }

        scope.launch {
            val analysis = analyzer.analyze(text)
            if (analysis.isEmpty) {
                transient.update {
                    it.copy(isSubmitting = false, message = "Não reconheci nenhum alimento. Tente \"2 ovos e 1 pão francês\".")
                }
                return@launch
            }
            val result = runCatching { store.logMeal(analysis, clock() - minutesAgo * 60_000L) }.getOrElse { e ->
                transient.update { it.copy(isSubmitting = false, message = "Erro ao salvar: ${e.message}") }
                return@launch
            }
            val ignored = analysis.unrecognized.takeIf { it.isNotEmpty() }
                ?.let { " Ignorado: ${it.joinToString()}." } ?: ""
            val msg = when (result) {
                is LogResult.FastStarted -> String.format(
                    Locale("pt", "BR"),
                    "Refeição registrada. Jejum iniciado: queima de gordura em ~%.0fh.",
                    result.session.plan.fatBurningStartHours,
                )
                is LogResult.FastPreserved ->
                    "Registrado sem quebrar o jejum (calorias/insulina desprezíveis)."
            }
            transient.update { Transient(input = "", isSubmitting = false, message = msg + ignored) }
        }
    }

    /** Inicia um jejum agora ou [minutesAgo] minutos atrás. */
    fun startFast(minutesAgo: Int = 0) {
        scope.launch {
            runCatching { store.startFast(clock() - minutesAgo * 60_000L) }
                .onSuccess { transient.update { it.copy(message = "Jejum iniciado. Bom jejum! 💜") } }
                .onFailure { e -> transient.update { it.copy(message = "Erro ao iniciar: ${e.message}") } }
        }
    }

    /** Encerra o jejum em andamento e comemora quando a meta foi batida. */
    fun endFast() {
        scope.launch {
            val goal = uiState.value.fastingGoal
            val elapsed = uiState.value.fasting?.elapsedMillis ?: return@launch
            runCatching { store.endFast(clock()) }.onSuccess {
                val goalMs = goal.fastingHours * 3_600_000L
                val msg = if (elapsed >= goalMs) {
                    "Meta de ${goal.fastingHours}h batida: ${hm(elapsed)} de jejum! 🎉"
                } else {
                    "Jejum de ${hm(elapsed)} encerrado. Faltaram ${hm(goalMs - elapsed)} para a meta."
                }
                transient.update { it.copy(message = msg) }
            }
        }
    }

    fun saveFastingGoal(protocol: FastingProtocol) {
        scope.launch {
            runCatching { profileStore.saveFastingGoal(protocol) }
            transient.update { it.copy(message = "Meta de jejum: ${protocol.label} (${protocol.fastingHours}h).") }
        }
    }

    private fun hm(ms: Long): String {
        val m = ms / 60_000
        return if (m < 60) "${m}min" else "${m / 60}h ${(m % 60).toString().padStart(2, '0')}min"
    }

    fun saveProfile(profile: UserProfile) {
        scope.launch { runCatching { profileStore.save(profile) } }
    }

    fun deleteMeal(meal: Meal) {
        scope.launch {
            store.deleteMeal(meal.id)
            transient.update { it.copy(message = "Refeição removida.") }
        }
    }
}
