package com.metabol.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.metabol.app.MetabolApp
import com.metabol.app.data.nutrition.HybridNutritionAnalyzer
import com.metabol.app.data.nutrition.LocalNutritionAnalyzer
import com.metabol.app.data.store.MetabolStore
import com.metabol.app.data.store.ProfileStore
import com.metabol.app.domain.model.FastingProtocol
import com.metabol.app.domain.model.UserProfile
import com.metabol.app.domain.model.Meal
import com.metabol.app.ui.dashboard.common.DashboardPresenter
import com.metabol.app.ui.dashboard.common.DashboardUiState
import kotlinx.coroutines.flow.StateFlow

/**
 * ViewModel Android: só hospeda o [DashboardPresenter] (lógica compartilhada com a versão
 * desktop) no `viewModelScope`, sobrevivendo a rotações de tela.
 */
class DashboardViewModel(
    store: MetabolStore,
    localAnalyzer: LocalNutritionAnalyzer,
    analyzer: HybridNutritionAnalyzer,
    profileStore: ProfileStore,
) : ViewModel() {

    private val presenter = DashboardPresenter(viewModelScope, store, localAnalyzer, analyzer, profileStore = profileStore)

    val uiState: StateFlow<DashboardUiState> = presenter.uiState

    fun onInputChange(text: String) = presenter.onInputChange(text)
    fun onMessageShown() = presenter.onMessageShown()
    fun submitMeal(minutesAgo: Int) = presenter.submitMeal(minutesAgo)
    fun startFast(minutesAgo: Int) = presenter.startFast(minutesAgo)
    fun endFast() = presenter.endFast()
    fun saveFastingGoal(protocol: FastingProtocol) = presenter.saveFastingGoal(protocol)
    fun deleteMeal(meal: Meal) = presenter.deleteMeal(meal)
    fun saveProfile(profile: UserProfile) = presenter.saveProfile(profile)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as MetabolApp
                DashboardViewModel(
                    store = app.container.repository,
                    localAnalyzer = app.container.localAnalyzer,
                    analyzer = app.container.hybridAnalyzer,
                    profileStore = app.container.profileStore,
                )
            }
        }
    }
}
