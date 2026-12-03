package com.metabol.app.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.metabol.app.data.nutrition.LocalNutritionAnalyzer
import com.metabol.app.domain.engine.FastingEngine
import com.metabol.app.domain.model.FastingSession
import com.metabol.app.domain.model.Meal
import com.metabol.app.ui.dashboard.components.FastingTimerCard
import com.metabol.app.ui.dashboard.components.MealHistoryItem
import com.metabol.app.ui.dashboard.components.MealImpactCard
import com.metabol.app.ui.dashboard.components.QuickMealInput
import com.metabol.app.ui.dashboard.components.SectionLabel
import com.metabol.app.ui.theme.MetabolColors
import com.metabol.app.ui.theme.MetabolTheme

/** Ponto de entrada com estado: conecta o ViewModel à UI. */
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
        onInputChange = viewModel::onInputChange,
        onSubmit = viewModel::submitMeal,
        onDeleteMeal = viewModel::deleteMeal,
    )
}

/** UI sem estado (fácil de pré-visualizar e testar). */
@Composable
fun DashboardContent(
    state: DashboardUiState,
    snackbarHostState: SnackbarHostState,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDeleteMeal: (Meal) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") { Header() }

            item(key = "fasting") {
                FastingTimerCard(status = state.fasting, completedFasts = state.completedFasts)
            }

            item(key = "input") {
                QuickMealInput(
                    input = state.input,
                    preview = state.preview,
                    isSubmitting = state.isSubmitting,
                    aiEnabled = state.aiEnabled,
                    onInputChange = onInputChange,
                    onSubmit = onSubmit,
                )
            }

            state.lastMeal?.let { meal ->
                item(key = "impact-${meal.id}") { MealImpactCard(meal) }
            }

            if (state.recentMeals.isNotEmpty()) {
                item(key = "history-title") {
                    SectionLabel("HISTÓRICO", Modifier.padding(top = 8.dp))
                }
                items(state.recentMeals, key = { "meal-${it.id}" }) { meal ->
                    MealHistoryItem(meal = meal, onDelete = { onDeleteMeal(meal) })
                }
            }

            item(key = "disclaimer") {
                Text(
                    "Estimativas educacionais baseadas em IG, carga glicêmica e índice insulinêmico (Holt et al.). " +
                        "Não substituem orientação médica ou nutricional — especialmente para diabéticos e gestantes.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun Header() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                buildAnnotatedString {
                    append("Metab")
                    withStyle(SpanStyle(color = MetabolColors.Primary)) { append("ol") }
                },
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                "Calorias · Carga glicêmica · Insulina · Jejum",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Spacer(Modifier.height(4.dp))
}

// ---------------------------------------------------------------------------------------------
// Preview do Android Studio com dados de exemplo (pão de queijo + café, há 5h30)
// ---------------------------------------------------------------------------------------------

@Preview(showBackground = true, backgroundColor = 0xFF090D12, heightDp = 1800)
@Composable
private fun DashboardPreview() {
    val now = System.currentTimeMillis()
    val mealTime = now - (5.5 * 3_600_000).toLong()
    val analysis = LocalNutritionAnalyzer().analyzeSync("2 pães de queijo e 1 café sem açúcar")
    val meal = Meal(1, mealTime, analysis.rawInput, analysis.items, analysis.metrics)
    val older = LocalNutritionAnalyzer().analyzeSync("arroz com feijão, 1 bife e salada").let {
        Meal(2, mealTime - 18 * 3_600_000L, it.rawInput, it.items, it.metrics)
    }
    val session = FastingSession(
        id = 1, mealId = 1, startTime = mealTime, endTime = null,
        plan = FastingEngine.plan(analysis.metrics),
        glycemicLoad = analysis.metrics.glycemicLoad, insulinLoad = analysis.metrics.insulinLoad,
    )
    val state = DashboardUiState(
        input = "1 iogurte com granola",
        preview = LocalNutritionAnalyzer().analyzeSync("1 iogurte com granola"),
        lastMeal = meal,
        recentMeals = listOf(meal, older),
        fasting = FastingEngine.status(session, now),
        completedFasts = 4,
    )
    MetabolTheme {
        DashboardContent(state, remember { SnackbarHostState() }, {}, {}, {})
    }
}
