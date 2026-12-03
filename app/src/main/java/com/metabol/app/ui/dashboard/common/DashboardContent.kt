package com.metabol.app.ui.dashboard.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metabol.app.domain.model.Meal
import com.metabol.app.domain.model.UserProfile
import com.metabol.app.ui.dashboard.components.ConfirmAlert
import com.metabol.app.ui.dashboard.components.FastingTimerCard
import com.metabol.app.ui.dashboard.components.Group
import com.metabol.app.ui.dashboard.components.GroupSection
import com.metabol.app.ui.dashboard.components.Hairline
import com.metabol.app.ui.dashboard.components.MealHistoryItem
import com.metabol.app.ui.dashboard.components.MealImpactCard
import com.metabol.app.ui.dashboard.components.MethodologyContent
import com.metabol.app.ui.dashboard.components.PrimaryButton
import com.metabol.app.ui.dashboard.components.ProjectionContent
import com.metabol.app.ui.dashboard.components.QuickMealInput
import com.metabol.app.ui.dashboard.components.TabIcons
import com.metabol.app.ui.dashboard.components.formatLongDate
import com.metabol.app.ui.theme.Metabol
import com.metabol.app.ui.theme.MetabolText
import com.metabol.app.ui.theme.Shape
import com.metabol.app.ui.theme.Spacing

/** Seções do app. Cada uma é uma aba com uma única função. */
enum class DashboardTab(val label: String, val title: String) {
    FASTING("Jejum", "Jejum"),
    LOG("Registrar", "Registrar"),
    ANALYSIS("Análise", "Análise"),
    HISTORY("Histórico", "Histórico"),
    PROJECTION("Projeção", "Projeção"),
    METHOD("Método", "Metodologia"),
}

private val DashboardTab.icon: ImageVector
    get() = when (this) {
        DashboardTab.FASTING -> TabIcons.Fasting
        DashboardTab.LOG -> TabIcons.Log
        DashboardTab.ANALYSIS -> TabIcons.Analysis
        DashboardTab.HISTORY -> TabIcons.History
        DashboardTab.PROJECTION -> TabIcons.Projection
        DashboardTab.METHOD -> TabIcons.Method
    }

/** Largura a partir da qual a navegação vira barra lateral (tablets, Windows, macOS). */
private val SidebarMinWidth = 900.dp

/** Largura máxima de leitura do conteúdo. */
private val ContentMaxWidth = 640.dp

/**
 * Tela principal sem estado de domínio — compartilhada entre Android, Windows e macOS.
 * Organizada em abas: barra inferior no celular, barra lateral em telas largas.
 */
@Composable
fun DashboardContent(
    state: DashboardUiState,
    snackbarHostState: SnackbarHostState,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDeleteMeal: (Meal) -> Unit,
    onSaveProfile: (UserProfile) -> Unit,
    /** Aba aberta ao iniciar (útil para previews). */
    initialTab: DashboardTab = DashboardTab.FASTING,
) {
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    /** Refeição aberta na aba Análise; `null` = a mais recente. */
    var selectedMealId by rememberSaveable { mutableStateOf<Long?>(null) }
    var pendingDelete by remember { mutableStateOf<Meal?>(null) }

    // Ao registrar uma refeição, mostra a análise dela.
    var lastSeenMealId by remember { mutableStateOf(state.lastMeal?.id) }
    LaunchedEffect(state.lastMeal?.id) {
        val id = state.lastMeal?.id
        if (id != null && lastSeenMealId != null && id != lastSeenMealId && tab == DashboardTab.LOG) {
            selectedMealId = null
            tab = DashboardTab.ANALYSIS
        }
        lastSeenMealId = id
    }

    val select: (DashboardTab) -> Unit = {
        if (it == DashboardTab.ANALYSIS && tab != DashboardTab.ANALYSIS) selectedMealId = null
        tab = it
    }
    val actions = TabActions(
        goTo = select,
        openMeal = { meal -> selectedMealId = meal.id; tab = DashboardTab.ANALYSIS },
        requestDelete = { pendingDelete = it },
        onInputChange = onInputChange,
        onSubmit = onSubmit,
        onSaveProfile = onSaveProfile,
    )

    BoxWithConstraints(Modifier.fillMaxSize().background(Metabol.colors.background)) {
        val wide = maxWidth >= SidebarMinWidth
        Scaffold(
            containerColor = Metabol.colors.background,
            snackbarHost = { MetabolSnackbarHost(snackbarHostState) },
            bottomBar = { if (!wide) TabBar(tab, select) },
        ) { padding ->
            Row(Modifier.fillMaxSize().padding(padding)) {
                if (wide) Sidebar(tab, select)
                TabPage(tab, state, selectedMealId, actions, wide, Modifier.weight(1f).fillMaxHeight())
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
                if (selectedMealId == meal.id) selectedMealId = null
                onDeleteMeal(meal)
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

private class TabActions(
    val goTo: (DashboardTab) -> Unit,
    val openMeal: (Meal) -> Unit,
    val requestDelete: (Meal) -> Unit,
    val onInputChange: (String) -> Unit,
    val onSubmit: () -> Unit,
    val onSaveProfile: (UserProfile) -> Unit,
)

/** Conteúdo de uma aba: título grande + seções. Cada aba tem sua própria posição de rolagem. */
@Composable
private fun TabPage(
    tab: DashboardTab,
    state: DashboardUiState,
    selectedMealId: Long?,
    actions: TabActions,
    wide: Boolean,
    modifier: Modifier,
) {
    val gutter = if (wide) Spacing.screenGutterWide else Spacing.screenGutter
    key(tab) {
        val listState = rememberLazyListState()
        LazyColumn(
            modifier,
            state = listState,
            contentPadding = PaddingValues(start = gutter, end = gutter, top = Spacing.xs, bottom = Spacing.xxxl),
            verticalArrangement = Arrangement.spacedBy(Spacing.section),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val w = Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth()
            item(key = "title") { LargeTitle(tab, w.padding(top = if (wide) Spacing.l else Spacing.xs)) }
            when (tab) {
                DashboardTab.FASTING -> fastingTab(state, actions, w)
                DashboardTab.LOG -> logTab(state, actions, w)
                DashboardTab.ANALYSIS -> analysisTab(state, selectedMealId, actions, w)
                DashboardTab.HISTORY -> historyTab(state, actions, w)
                DashboardTab.PROJECTION -> item(key = "projection") { ProjectionContent(state.profile, actions.onSaveProfile, w) }
                DashboardTab.METHOD -> item(key = "method") { MethodologyContent(w) }
            }
        }
    }
}

private fun LazyListScope.fastingTab(state: DashboardUiState, actions: TabActions, w: Modifier) {
    item(key = "fasting") { FastingTimerCard(
            status = state.fasting,
            completedFasts = state.completedFasts,
            modifier = w,
            title = if (state.fasting != null) "Em andamento" else "Agora",
        ) }
    if (state.fasting == null) {
        item(key = "cta") { PrimaryButton("Registrar refeição", onClick = { actions.goTo(DashboardTab.LOG) }, modifier = w) }
    }
}

private fun LazyListScope.logTab(state: DashboardUiState, actions: TabActions, w: Modifier) {
    item(key = "input") {
        QuickMealInput(
            input = state.input,
            preview = state.preview,
            isSubmitting = state.isSubmitting,
            aiEnabled = state.aiEnabled,
            onInputChange = actions.onInputChange,
            onSubmit = actions.onSubmit,
            modifier = w,
            title = "O que você comeu?",
        )
    }
}

private fun LazyListScope.analysisTab(state: DashboardUiState, selectedMealId: Long?, actions: TabActions, w: Modifier) {
    val meal = selectedMealId?.let { id -> state.recentMeals.firstOrNull { it.id == id } } ?: state.lastMeal
    if (meal == null) {
        item(key = "empty") {
            EmptyState(
                title = "Nada registrado ainda",
                text = "Depois do primeiro registro, você verá aqui calorias, macros, carga glicêmica e o índice insulinêmico estimado.",
                action = "Registrar refeição",
                onAction = { actions.goTo(DashboardTab.LOG) },
                modifier = w,
            )
        }
        return
    }
    val isLatest = meal.id == state.lastMeal?.id
    item(key = "impact-${meal.id}") {
        MealImpactCard(meal, w, title = if (isLatest) "Última refeição" else "Refeição")
    }
    item(key = "disclaimer") { Disclaimer(w) }
}

private fun LazyListScope.historyTab(state: DashboardUiState, actions: TabActions, w: Modifier) {
    if (state.recentMeals.isEmpty()) {
        item(key = "empty") {
            EmptyState(
                title = "Nenhuma refeição",
                text = "As refeições registradas aparecem aqui, da mais recente para a mais antiga.",
                action = "Registrar refeição",
                onAction = { actions.goTo(DashboardTab.LOG) },
                modifier = w,
            )
        }
        return
    }
    item(key = "history") {
        GroupSection(
            title = null,
            footer = "Toque em uma refeição para ver a análise completa.",
            contentPadding = 0.dp,
            modifier = w,
        ) {
            state.recentMeals.forEachIndexed { i, meal ->
                if (i > 0) Hairline(startInset = 36.dp)
                MealHistoryItem(meal = meal, onDelete = { actions.requestDelete(meal) }, onClick = { actions.openMeal(meal) })
            }
        }
    }
}

@Composable
private fun LargeTitle(tab: DashboardTab, modifier: Modifier) {
    Column(modifier.padding(horizontal = Spacing.xxs)) {
        if (tab == DashboardTab.FASTING) {
            Text(
                formatLongDate(System.currentTimeMillis()).uppercase(),
                style = MetabolText.footnote,
                fontWeight = FontWeight.SemiBold,
                color = Metabol.colors.secondaryLabel,
            )
        }
        Text(
            tab.title,
            style = MetabolText.largeTitle,
            color = Metabol.colors.label,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun EmptyState(title: String, text: String, action: String, onAction: () -> Unit, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        Group(contentPadding = Spacing.l) {
            Text(title, style = MetabolText.headline, color = Metabol.colors.label)
            Text(
                text,
                style = MetabolText.subheadline,
                color = Metabol.colors.secondaryLabel,
                modifier = Modifier.padding(top = Spacing.xxs),
            )
        }
        PrimaryButton(action, onClick = onAction)
    }
}

@Composable
private fun Disclaimer(modifier: Modifier) {
    Text(
        "Estimativas educacionais baseadas em IG, carga glicêmica e índice insulinêmico (Holt et al.). " +
            "Não substituem orientação médica ou nutricional — especialmente para diabéticos e gestantes.",
        style = MetabolText.caption1,
        color = Metabol.colors.tertiaryLabel,
        textAlign = TextAlign.Center,
        modifier = modifier.padding(horizontal = Spacing.m),
    )
}

/** Barra de abas inferior no estilo iOS: fundo do grupo, linha fina no topo, ícone + rótulo. */
@Composable
private fun TabBar(selected: DashboardTab, onSelect: (DashboardTab) -> Unit) {
    val c = Metabol.colors
    Column(Modifier.fillMaxWidth().background(c.groupedSurface.copy(alpha = 0.97f))) {
        Hairline()
        Row(
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(56.dp)
                .selectableGroup(),
        ) {
            DashboardTab.entries.forEach { t ->
                val active = t == selected
                val tint = if (active) c.accent else c.secondaryLabel
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(selected = active, role = Role.Tab, onClick = { onSelect(t) }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(t.icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        t.label,
                        style = MetabolText.caption2.copy(fontSize = 10.sp),
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        color = tint,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Barra lateral no estilo macOS para telas largas. */
@Composable
private fun Sidebar(selected: DashboardTab, onSelect: (DashboardTab) -> Unit) {
    val c = Metabol.colors
    Row(Modifier.fillMaxHeight()) {
        Column(
            Modifier
                .width(232.dp)
                .fillMaxHeight()
                .background(c.groupedSurface)
                .padding(horizontal = Spacing.s, vertical = Spacing.l)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                "Metabol",
                style = MetabolText.title2,
                color = c.label,
                modifier = Modifier.padding(start = Spacing.xs, bottom = Spacing.m),
            )
            DashboardTab.entries.forEach { t ->
                val active = t == selected
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 40.dp)
                        .clip(Shape.small)
                        .background(if (active) c.accent.copy(alpha = if (c.isDark) 0.22f else 0.14f) else Color.Transparent)
                        .selectable(selected = active, role = Role.Tab, onClick = { onSelect(t) })
                        .padding(horizontal = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(t.icon, contentDescription = null, tint = if (active) c.accent else c.secondaryLabel, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(Spacing.s))
                    Text(
                        t.title,
                        style = MetabolText.subheadline,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = c.label,
                    )
                }
            }
        }
        Box(Modifier.width(0.5.dp).fillMaxHeight().background(c.separator))
    }
}

@Composable
private fun MetabolSnackbarHost(state: SnackbarHostState) {
    SnackbarHost(state) { data ->
        Snackbar(
            data,
            shape = Shape.alert,
            containerColor = if (Metabol.colors.isDark) Color(0xFF2C2C2E) else Color(0xFF1C1C1E),
            contentColor = Color.White,
            modifier = Modifier.padding(horizontal = Spacing.m),
        )
    }
}
