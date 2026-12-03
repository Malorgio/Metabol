package com.metabol.app.ui.dashboard

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.metabol.app.data.nutrition.LocalNutritionAnalyzer
import com.metabol.app.domain.engine.FastingEngine
import com.metabol.app.domain.model.FastingSession
import com.metabol.app.domain.model.Meal
import com.metabol.app.ui.dashboard.common.DashboardActions
import com.metabol.app.ui.dashboard.common.DashboardContent
import com.metabol.app.ui.dashboard.common.DashboardUiState
import com.metabol.app.ui.theme.MetabolTheme

/**
 * Tela principal no Android: conecta o ViewModel à UI compartilhada
 * ([DashboardContent], também usada na versão Windows/macOS).
 */
@Composable
fun DashboardScreen(viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let { msg ->
            viewModel.onMessageShown()
            snackbar.showSnackbar(msg)
        }
    }

    DashboardContent(
        state = state,
        snackbarHostState = snackbar,
        actions = remember(viewModel) {
            DashboardActions(
                onInputChange = viewModel::onInputChange,
                onSubmit = viewModel::submitMeal,
                onDeleteMeal = viewModel::deleteMeal,
                onSaveProfile = viewModel::saveProfile,
                onStartFast = viewModel::startFast,
                onEndFast = viewModel::endFast,
                onSaveFastingGoal = viewModel::saveFastingGoal,
            )
        },
    )
}

// ---------------------------------------------------------------------------------------------
// Preview do Android Studio com dados de exemplo (pão de queijo + café, há 5h30)
// ---------------------------------------------------------------------------------------------

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 2200)
@Composable
private fun DashboardPreview() {
    val now = System.currentTimeMillis()
    val mealTime = now - (5.5 * 3_600_000).toLong()
    val analyzer = LocalNutritionAnalyzer()
    val analysis = analyzer.analyzeSync("2 pães de queijo e 1 café sem açúcar")
    val meal = Meal(1, mealTime, analysis.rawInput, analysis.items, analysis.metrics)
    val older = analyzer.analyzeSync("arroz com feijão, 1 bife e salada").let {
        Meal(2, mealTime - 18 * 3_600_000L, it.rawInput, it.items, it.metrics)
    }
    val session = FastingSession(
        id = 1, mealId = 1, startTime = mealTime, endTime = null,
        plan = FastingEngine.plan(analysis.metrics),
        glycemicLoad = analysis.metrics.glycemicLoad, insulinLoad = analysis.metrics.insulinLoad,
    )
    val state = DashboardUiState(
        input = "1 iogurte com granola",
        preview = analyzer.analyzeSync("1 iogurte com granola"),
        lastMeal = meal,
        recentMeals = listOf(meal, older),
        fasting = FastingEngine.status(session, now),
        completedFasts = 4,
    )
    MetabolTheme {
        DashboardContent(state, remember { SnackbarHostState() }, DashboardActions())
    }
}
