package com.metabol.app.ui.dashboard.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metabol.app.domain.model.Meal
import com.metabol.app.ui.dashboard.components.ConfirmAlert
import com.metabol.app.ui.dashboard.components.FastingTimerCard
import com.metabol.app.ui.dashboard.components.GroupSection
import com.metabol.app.ui.dashboard.components.Hairline
import com.metabol.app.ui.dashboard.components.MealHistoryItem
import com.metabol.app.ui.dashboard.components.MealImpactCard
import com.metabol.app.ui.dashboard.components.QuickMealInput
import com.metabol.app.ui.dashboard.components.formatLongDate
import com.metabol.app.ui.theme.Metabol
import com.metabol.app.ui.theme.MetabolText
import com.metabol.app.ui.theme.Shape
import com.metabol.app.ui.theme.Spacing

/** Largura a partir da qual a tela usa duas colunas (tablets, Windows, macOS). */
private val WideLayoutMinWidth = 900.dp

/** Largura máxima de leitura de uma coluna — evita linhas longas demais em telas grandes. */
private val ColumnMaxWidth = 600.dp

/**
 * Tela principal sem estado — compartilhada entre Android, Windows e macOS.
 * Telas estreitas: uma coluna centralizada. Telas largas: jejum e registro à esquerda,
 * última refeição e histórico à direita.
 */
@Composable
fun DashboardContent(
    state: DashboardUiState,
    snackbarHostState: SnackbarHostState,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDeleteMeal: (Meal) -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<Meal?>(null) }
    val requestDelete: (Meal) -> Unit = { pendingDelete = it }

    Scaffold(
        containerColor = Metabol.colors.background,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    data,
                    shape = Shape.alert,
                    containerColor = if (Metabol.colors.isDark) androidx.compose.ui.graphics.Color(0xFF2C2C2E) else androidx.compose.ui.graphics.Color(0xFF1C1C1E),
                    contentColor = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.padding(horizontal = Spacing.m),
                )
            }
        },
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            val wide = maxWidth >= WideLayoutMinWidth
            val gutter = if (wide) Spacing.screenGutterWide else Spacing.screenGutter
            val listPadding = PaddingValues(start = gutter, end = gutter, top = Spacing.xs, bottom = Spacing.xxxl)
            val spacing = Arrangement.spacedBy(Spacing.section)

            if (wide) {
                Column(Modifier.fillMaxSize()) {
                    Header(Modifier.padding(horizontal = gutter).padding(top = Spacing.m, bottom = Spacing.xs))
                    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center) {
                        LazyColumn(
                            Modifier.weight(1f).widthIn(max = ColumnMaxWidth).fillMaxHeight(),
                            contentPadding = listPadding,
                            verticalArrangement = spacing,
                        ) {
                            fastingItem(state)
                            inputItem(state, onInputChange, onSubmit)
                            disclaimerItem()
                        }
                        LazyColumn(
                            Modifier.weight(1f).widthIn(max = ColumnMaxWidth).fillMaxHeight(),
                            contentPadding = listPadding,
                            verticalArrangement = spacing,
                        ) {
                            if (state.lastMeal == null) emptyMealItem()
                            lastMealItem(state)
                            historyItem(state, requestDelete)
                        }
                    }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = listPadding,
                    verticalArrangement = spacing,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    item(key = "header") { Header(Modifier.widthIn(max = ColumnMaxWidth).padding(top = Spacing.xs)) }
                    fastingItem(state, ColumnMaxWidth)
                    inputItem(state, onInputChange, onSubmit, ColumnMaxWidth)
                    lastMealItem(state, ColumnMaxWidth)
                    historyItem(state, requestDelete, ColumnMaxWidth)
                    disclaimerItem(ColumnMaxWidth)
                }
            }
        }
    }

    pendingDelete?.let { meal ->
        val startedActiveFast = state.fasting?.session?.mealId == meal.id
        ConfirmAlert(
            title = "Apagar refeição?",
            message = buildString {
                append("“${meal.rawInput}” será removida do histórico.")
                if (startedActiveFast) {
                    append(" O jejum em andamento começou com esta refeição e também será apagado; ")
                    append("o cronômetro volta ao jejum anterior, se houver.")
                }
                append(" Esta ação não pode ser desfeita.")
            },
            confirmLabel = "Apagar",
            onConfirm = {
                pendingDelete = null
                onDeleteMeal(meal)
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

private fun Modifier.maxColumn(max: Dp?) = if (max != null) widthIn(max = max) else this

private fun LazyListScope.fastingItem(state: DashboardUiState, max: Dp? = null) = item(key = "fasting") {
    FastingTimerCard(status = state.fasting, completedFasts = state.completedFasts, modifier = Modifier.maxColumn(max))
}

private fun LazyListScope.inputItem(
    state: DashboardUiState,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    max: Dp? = null,
) = item(key = "input") {
    QuickMealInput(
        input = state.input,
        preview = state.preview,
        isSubmitting = state.isSubmitting,
        aiEnabled = state.aiEnabled,
        onInputChange = onInputChange,
        onSubmit = onSubmit,
        modifier = Modifier.maxColumn(max),
    )
}

private fun LazyListScope.lastMealItem(state: DashboardUiState, max: Dp? = null) {
    state.lastMeal?.let { meal -> item(key = "impact-${meal.id}") { MealImpactCard(meal, Modifier.maxColumn(max)) } }
}

private fun LazyListScope.historyItem(state: DashboardUiState, onDeleteMeal: (Meal) -> Unit, max: Dp? = null) {
    if (state.recentMeals.isEmpty()) return
    item(key = "history") {
        GroupSection(title = "Histórico", contentPadding = 0.dp, modifier = Modifier.maxColumn(max)) {
            state.recentMeals.forEachIndexed { i, meal ->
                if (i > 0) Hairline(startInset = 36.dp)
                MealHistoryItem(meal = meal, onDelete = { onDeleteMeal(meal) })
            }
        }
    }
}

private fun LazyListScope.emptyMealItem() = item(key = "empty") {
    GroupSection(title = "Última refeição", contentPadding = Spacing.l) {
        Text("Nada registrado ainda", style = MetabolText.headline, color = Metabol.colors.label)
        Text(
            "Depois do primeiro registro, você verá aqui calorias, macros, carga glicêmica e o índice insulinêmico estimado.",
            style = MetabolText.subheadline,
            color = Metabol.colors.secondaryLabel,
            modifier = Modifier.padding(top = Spacing.xxs),
        )
    }
}

private fun LazyListScope.disclaimerItem(max: Dp? = null) = item(key = "disclaimer") {
    Text(
        "Estimativas educacionais baseadas em IG, carga glicêmica e índice insulinêmico (Holt et al.). " +
            "Não substituem orientação médica ou nutricional — especialmente para diabéticos e gestantes.",
        style = MetabolText.caption1,
        color = Metabol.colors.tertiaryLabel,
        textAlign = TextAlign.Center,
        modifier = Modifier.maxColumn(max).fillMaxWidth().padding(horizontal = Spacing.m),
    )
}

/** Título grande no estilo iOS, com a data de hoje acima. */
@Composable
private fun Header(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = Spacing.xxs)) {
            Text(
                formatLongDate(System.currentTimeMillis()).uppercase(),
                style = MetabolText.footnote,
                fontWeight = FontWeight.SemiBold,
                color = Metabol.colors.secondaryLabel,
            )
            Text(
                "Metabol",
                style = MetabolText.largeTitle,
                color = Metabol.colors.label,
                modifier = Modifier.semantics { heading() },
            )
        }
    }
}
