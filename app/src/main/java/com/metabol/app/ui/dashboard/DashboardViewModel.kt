package com.metabol.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.metabol.app.MetabolApp
import com.metabol.app.data.nutrition.HybridNutritionAnalyzer
import com.metabol.app.data.nutrition.LocalNutritionAnalyzer
import com.metabol.app.data.repository.LogResult
import com.metabol.app.data.repository.MetabolRepository
import com.metabol.app.domain.engine.FastingEngine
import com.metabol.app.domain.model.FastingStatus
import com.metabol.app.domain.model.Meal
import com.metabol.app.domain.model.MealAnalysis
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
)

private data class Transient(
    val input: String = "",
    val isSubmitting: Boolean = false,
    val message: String? = null,
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val repository: MetabolRepository,
    private val localAnalyzer: LocalNutritionAnalyzer,
    private val analyzer: HybridNutritionAnalyzer,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {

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
        combine(repository.activeFast, ticker) { session, now ->
            session?.let { FastingEngine.status(it, now) }
        }

    val uiState: StateFlow<DashboardUiState> = combine(
        transient,
        preview,
        repository.recentMeals,
        fastingStatus,
        repository.completedFasts,
    ) { t, pv, meals, fast, completed ->
        DashboardUiState(
            input = t.input,
            preview = pv.takeIf { t.input.isNotBlank() },
            isSubmitting = t.isSubmitting,
            lastMeal = meals.firstOrNull(),
            recentMeals = meals,
            fasting = fast,
            completedFasts = completed.size,
            aiEnabled = analyzer.aiEnabled,
            message = t.message,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState(aiEnabled = analyzer.aiEnabled))

    fun onInputChange(text: String) = transient.update { it.copy(input = text) }

    fun onMessageShown() = transient.update { it.copy(message = null) }

    fun submitMeal() {
        val text = transient.value.input.trim()
        if (text.isBlank() || transient.value.isSubmitting) return
        transient.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            val analysis = analyzer.analyze(text)
            if (analysis.isEmpty) {
                transient.update {
                    it.copy(isSubmitting = false, message = "Não reconheci nenhum alimento. Tente \"2 ovos e 1 pão francês\".")
                }
                return@launch
            }
            val result = repository.logMeal(analysis, clock())
            val ignored = analysis.unrecognized.takeIf { it.isNotEmpty() }
                ?.let { " Ignorado: ${it.joinToString()}." } ?: ""
            val msg = when (result) {
                is LogResult.FastStarted ->
                    "Refeição registrada. Jejum iniciado — cetose leve em ~%.0fh.".format(result.session.plan.ketosisStartHours)
                is LogResult.FastPreserved ->
                    "Registrado sem quebrar o jejum (calorias/insulina desprezíveis)."
            }
            transient.update { Transient(input = "", isSubmitting = false, message = msg + ignored) }
        }
    }

    fun deleteMeal(meal: Meal) {
        viewModelScope.launch {
            repository.deleteMeal(meal.id)
            transient.update { it.copy(message = "Refeição removida.") }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as MetabolApp
                DashboardViewModel(
                    repository = app.container.repository,
                    localAnalyzer = app.container.localAnalyzer,
                    analyzer = app.container.hybridAnalyzer,
                )
            }
        }
    }
}
