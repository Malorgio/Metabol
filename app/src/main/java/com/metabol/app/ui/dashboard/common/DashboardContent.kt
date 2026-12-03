package com.metabol.app.ui.dashboard.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import com.metabol.app.ui.dashboard.components.DayPeriod
import com.metabol.app.ui.dashboard.components.FilterChips
import com.metabol.app.ui.dashboard.components.WeeklyCaloriesChart
import com.metabol.app.ui.dashboard.components.softShadow
import com.metabol.app.ui.theme.Size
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
    /** Aba para onde o "voltar" da análise retorna. */
    var backTo by rememberSaveable { mutableStateOf(DashboardTab.HISTORY) }
    /** Refeição aberta na aba Análise; `null` = a mais recente. */
    var selectedMealId by rememberSaveable { mutableStateOf<Long?>(null) }
    var pendingDelete by remember { mutableStateOf<Meal?>(null) }
    var period by rememberSaveable { mutableStateOf(DayPeriod.ANY) }

    // Ao registrar uma refeição, mostra a análise dela.
    var lastSeenMealId by remember { mutableStateOf(state.lastMeal?.id) }
    LaunchedEffect(state.lastMeal?.id) {
        val id = state.lastMeal?.id
        if (id != null && lastSeenMealId != null && id != lastSeenMealId && tab == DashboardTab.LOG) {
            selectedMealId = null
            backTo = DashboardTab.FASTING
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
        openMeal = { meal -> selectedMealId = meal.id; if (tab != DashboardTab.ANALYSIS) backTo = tab; tab = DashboardTab.ANALYSIS },
        back = { tab = backTo },
        requestDelete = { pendingDelete = it },
        onInputChange = onInputChange,
        onSubmit = onSubmit,
        onSaveProfile = onSaveProfile,
        period = period,
        setPeriod = { period = it },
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
                if (selectedMealId == meal.id || (tab == DashboardTab.ANALYSIS && selectedMealId == null)) {
                    selectedMealId = null
                    if (tab == DashboardTab.ANALYSIS) tab = backTo
                }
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
    val back: () -> Unit,
    val onInputChange: (String) -> Unit,
    val onSubmit: () -> Unit,
    val onSaveProfile: (UserProfile) -> Unit,
    val period: DayPeriod,
    val setPeriod: (DayPeriod) -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val w = Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth()
            item(key = "title") {
                if (tab == DashboardTab.ANALYSIS) DetailHeader(state, selectedMealId, actions, w.padding(top = if (wide) Spacing.l else Spacing.xs))
                else LargeTitle(tab, w.padding(top = if (wide) Spacing.l else Spacing.xs))
            }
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
        ) }
    if (state.fasting == null) {
        item(key = "cta") { PrimaryButton("Registrar refeição", onClick = { actions.goTo(DashboardTab.LOG) }, modifier = w) }
    }
    state.lastMeal?.let { meal ->
        item(key = "last-meal") {
            Column(w) {
                SectionTitle("Última refeição", "Ver todas") { actions.goTo(DashboardTab.HISTORY) }
                MealHistoryItem(meal = meal, onDelete = { actions.requestDelete(meal) }, onClick = { actions.openMeal(meal) })
            }
        }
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
        MealImpactCard(meal, w, title = if (isLatest) "Última refeição" else null)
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
    item(key = "chart") { WeeklyCaloriesChart(state.recentMeals, System.currentTimeMillis(), w) }
    item(key = "filters") {
        Column(w) {
            SectionTitle("Refeições")
            FilterChips(DayPeriod.entries, actions.period, { it.label }, actions.setPeriod)
        }
    }
    val meals = state.recentMeals.filter { actions.period.matches(it.timestamp) }
    if (meals.isEmpty()) {
        item(key = "none") {
            Text(
                "Nenhuma refeição neste período.",
                style = MetabolText.subheadline,
                color = Metabol.colors.secondaryLabel,
                textAlign = TextAlign.Center,
                modifier = w,
            )
        }
    }
    meals.forEach { meal ->
        item(key = "meal-${meal.id}") {
            MealHistoryItem(meal = meal, onDelete = { actions.requestDelete(meal) }, onClick = { actions.openMeal(meal) }, modifier = w.padding(bottom = 0.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(start = Spacing.xxs, end = Spacing.xxs, bottom = Spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MetabolText.title3, fontWeight = FontWeight.Bold, color = Metabol.colors.label, modifier = Modifier.weight(1f).semantics { heading() })
        if (action != null && onAction != null) {
            Text(
                action,
                style = MetabolText.subheadline,
                fontWeight = FontWeight.Medium,
                color = Metabol.colors.accent,
                modifier = Modifier.clip(Shape.capsule).clickable(role = Role.Button, onClick = onAction).padding(horizontal = 6.dp, vertical = 4.dp),
            )
        }
    }
}

/** Cabeçalho da tela de detalhe: voltar · título centralizado · apagar (como "Progress" nas referências). */
@Composable
private fun DetailHeader(state: DashboardUiState, selectedMealId: Long?, actions: TabActions, modifier: Modifier) {
    val meal = selectedMealId?.let { id -> state.recentMeals.firstOrNull { it.id == id } } ?: state.lastMeal
    Box(modifier.height(Size.minTouch)) {
        RoundIconButton(TabIcons.Back, "Voltar", actions.back, Modifier.align(Alignment.CenterStart))
        Text(
            "Análise",
            style = MetabolText.headline,
            color = Metabol.colors.label,
            modifier = Modifier.align(Alignment.Center).semantics { heading() },
        )
        if (meal != null) {
            RoundIconButton(TabIcons.Trash, "Apagar refeição", { actions.requestDelete(meal) }, Modifier.align(Alignment.CenterEnd))
        }
    }
}

@Composable
private fun RoundIconButton(icon: ImageVector, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Metabol.colors
    Box(
        modifier
            .size(Size.minTouch)
            .softShadow(CircleShape, 10.dp)
            .clip(CircleShape)
            .background(c.groupedSurface)
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = c.label, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun LargeTitle(tab: DashboardTab, modifier: Modifier) {
    Column(modifier.padding(horizontal = Spacing.xxs)) {
        if (tab == DashboardTab.FASTING) {
            DatePill()
            Spacer(Modifier.height(Spacing.s))
        }
        Text(
            tab.title,
            style = MetabolText.largeTitle,
            color = Metabol.colors.label,
            modifier = Modifier.semantics { heading() },
        )
    }
}

/** Cápsula de data ("3  dezembro"), como no topo da tela inicial das referências. */
@Composable
private fun DatePill() {
    val c = Metabol.colors
    val cal = java.util.Calendar.getInstance()
    val month = java.text.SimpleDateFormat("MMMM", java.util.Locale("pt", "BR")).format(cal.time)
    val weekday = java.text.SimpleDateFormat("EEEE", java.util.Locale("pt", "BR")).format(cal.time)
    Row(
        Modifier
            .softShadow(Shape.capsule, 8.dp)
            .clip(Shape.capsule)
            .background(c.groupedSurface)
            .padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(30.dp).clip(CircleShape).background(c.accentSoft), contentAlignment = Alignment.Center) {
            Text("${cal.get(java.util.Calendar.DAY_OF_MONTH)}", style = MetabolText.subheadline, fontWeight = FontWeight.Bold, color = c.accent)
        }
        Spacer(Modifier.width(Spacing.xs))
        Text("${month.replaceFirstChar { it.uppercase() }} · $weekday", style = MetabolText.subheadline, fontWeight = FontWeight.Medium, color = c.label)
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

/** Abas da barra inferior; o botão central "+" abre o registro. */
private val BarTabs = listOf(DashboardTab.FASTING, DashboardTab.HISTORY, null, DashboardTab.PROJECTION, DashboardTab.METHOD)

/** Barra de abas inferior: superfície clara, ícones de linha e botão "+" flutuante no centro. */
@Composable
private fun TabBar(selected: DashboardTab, onSelect: (DashboardTab) -> Unit) {
    val c = Metabol.colors
    Box(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
                .softShadow(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp), 24.dp)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(c.groupedSurface)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(64.dp)
                .selectableGroup(),
        ) {
            BarTabs.forEach { t ->
                if (t == null) {
                    Spacer(Modifier.weight(1f))
                    return@forEach
                }
                val active = t == selected || (t == DashboardTab.HISTORY && selected == DashboardTab.ANALYSIS)
                val tint = if (active) c.accent else c.tertiaryLabel
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(selected = active, role = Role.Tab, onClick = { onSelect(t) }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(t.icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.height(3.dp))
                    Text(
                        t.label,
                        style = MetabolText.caption2,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (active) c.accent else c.secondaryLabel,
                        maxLines = 1,
                    )
                }
            }
        }
        AddButton(
            active = selected == DashboardTab.LOG,
            onClick = { onSelect(DashboardTab.LOG) },
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

/** Botão circular "+" em destaque (registrar refeição). */
@Composable
private fun AddButton(active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Metabol.colors
    Box(
        modifier
            .size(58.dp)
            .shadow(16.dp, CircleShape, ambientColor = c.accent, spotColor = c.accent)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(c.accent, lerp(c.accent, c.accentEnd, 0.45f))))
            .selectable(selected = active, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = "Registrar refeição" },
        contentAlignment = Alignment.Center,
    ) {
        Icon(TabIcons.Plus, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(26.dp))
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
            PrimaryButton("+  Registrar refeição", onClick = { onSelect(DashboardTab.LOG) }, modifier = Modifier.padding(bottom = Spacing.m))
            BarTabs.filterNotNull().forEach { t ->
                val active = t == selected || (t == DashboardTab.HISTORY && selected == DashboardTab.ANALYSIS)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(Shape.small)
                        .background(if (active) c.accentSoft else Color.Transparent)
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
                        color = if (active) c.accent else c.label,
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
            containerColor = if (Metabol.colors.isDark) Metabol.colors.fill else Metabol.colors.label,
            contentColor = Color.White,
            modifier = Modifier.padding(horizontal = Spacing.m),
        )
    }
}
