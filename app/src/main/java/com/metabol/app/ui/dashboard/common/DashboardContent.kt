package com.metabol.app.ui.dashboard.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.metabol.app.domain.model.Meal
import com.metabol.app.ui.dashboard.components.FastingTimerCard
import com.metabol.app.ui.dashboard.components.MealHistoryItem
import com.metabol.app.ui.dashboard.components.MealImpactCard
import com.metabol.app.ui.dashboard.components.QuickMealInput
import com.metabol.app.ui.dashboard.components.SectionLabel
import com.metabol.app.ui.theme.MetabolColors

/** Largura a partir da qual a tela usa duas colunas (tablets, Windows, macOS). */
private val WideLayoutMinWidth = 900.dp

/**
 * Tela principal sem estado — compartilhada entre Android, Windows e macOS.
 * Em telas estreitas: uma coluna. Em telas largas: jejum + entrada à esquerda,
 * impacto da refeição + histórico à direita.
 */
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
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            val listPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            val spacing = Arrangement.spacedBy(16.dp)

            if (maxWidth >= WideLayoutMinWidth) {
                Row(Modifier.fillMaxSize()) {
                    LazyColumn(Modifier.weight(1f).fillMaxHeight(), contentPadding = listPadding, verticalArrangement = spacing) {
                        headerItem()
                        fastingItem(state)
                        inputItem(state, onInputChange, onSubmit)
                        disclaimerItem()
                    }
                    LazyColumn(Modifier.weight(1f).fillMaxHeight(), contentPadding = listPadding, verticalArrangement = spacing) {
                        if (state.lastMeal == null) emptyMealItem()
                        lastMealItem(state)
                        historyItems(state, onDeleteMeal)
                    }
                }
            } else {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = listPadding, verticalArrangement = spacing) {
                    headerItem()
                    fastingItem(state)
                    inputItem(state, onInputChange, onSubmit)
                    lastMealItem(state)
                    historyItems(state, onDeleteMeal)
                    disclaimerItem()
                }
            }
        }
    }
}

private fun LazyListScope.headerItem() = item(key = "header") { Header() }

private fun LazyListScope.fastingItem(state: DashboardUiState) = item(key = "fasting") {
    FastingTimerCard(status = state.fasting, completedFasts = state.completedFasts)
}

private fun LazyListScope.inputItem(
    state: DashboardUiState,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
) = item(key = "input") {
    QuickMealInput(
        input = state.input,
        preview = state.preview,
        isSubmitting = state.isSubmitting,
        aiEnabled = state.aiEnabled,
        onInputChange = onInputChange,
        onSubmit = onSubmit,
    )
}

private fun LazyListScope.lastMealItem(state: DashboardUiState) {
    state.lastMeal?.let { meal -> item(key = "impact-${meal.id}") { MealImpactCard(meal) } }
}

private fun LazyListScope.historyItems(state: DashboardUiState, onDeleteMeal: (Meal) -> Unit) {
    if (state.recentMeals.isEmpty()) return
    item(key = "history-title") { SectionLabel("HISTÓRICO", Modifier.padding(top = 8.dp)) }
    items(state.recentMeals, key = { "meal-${it.id}" }) { meal ->
        MealHistoryItem(meal = meal, onDelete = { onDeleteMeal(meal) })
    }
}

private fun LazyListScope.emptyMealItem() = item(key = "empty") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(24.dp)) {
            SectionLabel("IMPACTO DA REFEIÇÃO")
            Text(
                "Registre sua primeira refeição para ver calorias, macros, carga glicêmica e o índice insulinêmico estimado.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

private fun LazyListScope.disclaimerItem() = item(key = "disclaimer") {
    Text(
        "Estimativas educacionais baseadas em IG, carga glicêmica e índice insulinêmico (Holt et al.). " +
            "Não substituem orientação médica ou nutricional — especialmente para diabéticos e gestantes.",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.padding(vertical = 8.dp),
    )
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
}
