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
import com.metabol.app.ui.dashboard.components.GoalsContent
import com.metabol.app.ui.dashboard.components.ProfileContent
import com.metabol.app.ui.dashboard.components.Segmented
import com.metabol.app.ui.dashboard.components.FastingWeekChart
import com.metabol.app.ui.dashboard.components.StatGrid
import com.metabol.app.ui.dashboard.components.StatTile
import com.metabol.app.ui.dashboard.components.IconTile
import com.metabol.app.ui.dashboard.components.TextAction
import com.metabol.app.domain.model.FastingProtocol
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.imePadding
import kotlin.math.roundToInt
import com.metabol.app.ui.dashboard.components.QuickMealInput
import com.metabol.app.ui.dashboard.components.TabIcons
import com.metabol.app.ui.dashboard.components.formatLongDate
import com.metabol.app.ui.theme.Metabol
import com.metabol.app.ui.theme.MetabolText
import com.metabol.app.ui.theme.Shape
import com.metabol.app.ui.theme.Spacing

/** Seções do app. Hoje, Progresso, Metas e Perfil são abas; Registrar, Análise e Método são páginas. */
enum class DashboardTab(val label: String, val title: String) {
    FASTING("Hoje", "Hoje"),
    HISTORY("Progresso", "Progresso"),
    LOG("Registrar", "Registrar refeição"),
    ANALYSIS("Análise", "Análise"),
    PROJECTION("Metas", "Metas"),
    PROFILE("Perfil", "Perfil"),
    METHOD("Método", "Como calculamos"),
}

private val DashboardTab.icon: ImageVector
    get() = when (this) {
        DashboardTab.FASTING -> TabIcons.Fasting
        DashboardTab.LOG -> TabIcons.Log
        DashboardTab.ANALYSIS -> TabIcons.Analysis
        DashboardTab.HISTORY -> TabIcons.History
        DashboardTab.PROJECTION -> TabIcons.Projection
        DashboardTab.PROFILE -> TabIcons.Profile
        DashboardTab.METHOD -> TabIcons.Method
    }

/** Aba da barra destacada enquanto uma página de detalhe está aberta. */
private val DashboardTab.barTab: DashboardTab
    get() = when (this) {
        DashboardTab.ANALYSIS -> DashboardTab.HISTORY
        DashboardTab.METHOD -> DashboardTab.PROFILE
        else -> this
    }

/** Páginas de detalhe: cabeçalho com "voltar" em vez de título grande. */
private val DashboardTab.isDetail: Boolean get() = this == DashboardTab.ANALYSIS || this == DashboardTab.METHOD

/** Largura a partir da qual a navegação vira barra lateral (tablets, Windows, macOS). */
private val SidebarMinWidth = 900.dp

/** Largura máxima de leitura do conteúdo. */
private val ContentMaxWidth = 640.dp

/** Ações que a tela dispara; cada plataforma liga ao seu presenter/ViewModel. */
class DashboardActions(
    val onInputChange: (String) -> Unit = {},
    val onSubmit: (minutesAgo: Int) -> Unit = {},
    val onDeleteMeal: (Meal) -> Unit = {},
    val onSaveProfile: (UserProfile) -> Unit = {},
    val onStartFast: (minutesAgo: Int) -> Unit = {},
    val onEndFast: () -> Unit = {},
    val onSaveFastingGoal: (FastingProtocol) -> Unit = {},
)

/** Diálogos da tela principal. */
private enum class Sheet { ADD, START_FAST, END_FAST }

/**
 * Tela principal sem estado de domínio — compartilhada entre Android, Windows e macOS.
 * Barra inferior no celular (Hoje · Progresso · + · Metas · Perfil), barra lateral em telas largas.
 */
@Composable
fun DashboardContent(
    state: DashboardUiState,
    snackbarHostState: SnackbarHostState,
    actions: DashboardActions,
    /** Aba aberta ao iniciar (útil para previews). */
    initialTab: DashboardTab = DashboardTab.FASTING,
) {
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    /** Para onde o "voltar" de cada página de detalhe retorna. */
    var analysisBack by rememberSaveable { mutableStateOf(DashboardTab.HISTORY) }
    var methodBack by rememberSaveable { mutableStateOf(DashboardTab.PROFILE) }
    /** Refeição aberta na Análise; `null` = a mais recente. */
    var selectedMealId by rememberSaveable { mutableStateOf<Long?>(null) }
    var pendingDelete by remember { mutableStateOf<Meal?>(null) }
    var sheet by remember { mutableStateOf<Sheet?>(null) }
    var period by rememberSaveable { mutableStateOf(DayPeriod.ANY) }

    // Ao registrar uma refeição, mostra a análise dela.
    var lastSeenMealId by remember { mutableStateOf(state.lastMeal?.id) }
    LaunchedEffect(state.lastMeal?.id) {
        val id = state.lastMeal?.id
        if (id != null && id != lastSeenMealId && tab == DashboardTab.LOG) {
            selectedMealId = null
            analysisBack = DashboardTab.FASTING
            tab = DashboardTab.ANALYSIS
        }
        lastSeenMealId = id
    }

    val nav = Nav(
        goTo = { tab = it },
        openMeal = { meal -> selectedMealId = meal.id; if (tab != DashboardTab.ANALYSIS) analysisBack = tab; tab = DashboardTab.ANALYSIS },
        openMethod = { if (tab != DashboardTab.METHOD) methodBack = tab; tab = DashboardTab.METHOD },
        back = { tab = if (tab == DashboardTab.METHOD) methodBack else analysisBack },
        requestDelete = { pendingDelete = it },
        startEarlier = { sheet = Sheet.START_FAST },
        requestEndFast = { sheet = Sheet.END_FAST },
        openAdd = { sheet = Sheet.ADD },
        period = period,
        setPeriod = { period = it },
    )

    BoxWithConstraints(Modifier.fillMaxSize().background(Metabol.colors.background)) {
        val wide = maxWidth >= SidebarMinWidth
        Scaffold(
            containerColor = Metabol.colors.background,
            snackbarHost = { MetabolSnackbarHost(snackbarHostState) },
            bottomBar = { if (!wide && tab != DashboardTab.LOG) TabBar(tab, nav.goTo, nav.openAdd) },
        ) { padding ->
            Row(Modifier.fillMaxSize().padding(padding).imePadding()) {
                if (wide) Sidebar(tab, nav.goTo, nav.openAdd)
                TabPage(tab, state, selectedMealId, actions, nav, wide, Modifier.weight(1f).fillMaxHeight())
            }
        }
    }

    when (sheet) {
        Sheet.ADD -> AddSheet(
            fasting = state.fasting != null,
            onLog = { sheet = null; tab = DashboardTab.LOG },
            onStart = { sheet = Sheet.START_FAST },
            onEnd = { sheet = Sheet.END_FAST },
            onDismiss = { sheet = null },
        )
        Sheet.START_FAST -> StartFastDialog(
            onStart = { minutes -> sheet = null; actions.onStartFast(minutes); tab = DashboardTab.FASTING },
            onDismiss = { sheet = null },
        )
        Sheet.END_FAST -> {
            val status = state.fasting
            if (status == null) {
                sheet = null
            } else {
                val goalMs = state.fastingGoal.fastingHours * HOUR_MS
                val elapsed = status.elapsedMillis
                ConfirmAlert(
                    title = "Encerrar jejum?",
                    message = if (elapsed >= goalMs) {
                        "Você jejuou ${hm(elapsed)} e já bateu a meta de ${state.fastingGoal.fastingHours}h. Excelente!"
                    } else {
                        "Você está há ${hm(elapsed)} em jejum. Faltam ${hm(goalMs - elapsed)} para a meta de " +
                            "${state.fastingGoal.fastingHours}h — tudo bem parar se precisar."
                    },
                    confirmLabel = "Encerrar",
                    dismissLabel = "Continuar",
                    destructive = false,
                    onConfirm = { sheet = null; actions.onEndFast() },
                    onDismiss = { sheet = null },
                )
            }
        }
        null -> Unit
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
                if (tab == DashboardTab.ANALYSIS) {
                    selectedMealId = null
                    tab = analysisBack
                }
                actions.onDeleteMeal(meal)
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

private const val HOUR_MS = 3_600_000L

private fun hm(ms: Long): String {
    val h = ms / HOUR_MS
    val m = (ms % HOUR_MS) / 60_000
    return if (h == 0L) "$m min" else "${h}h ${m.toString().padStart(2, '0')}min"
}

private class Nav(
    val goTo: (DashboardTab) -> Unit,
    val openMeal: (Meal) -> Unit,
    val openMethod: () -> Unit,
    val back: () -> Unit,
    val requestDelete: (Meal) -> Unit,
    val startEarlier: () -> Unit,
    val requestEndFast: () -> Unit,
    val openAdd: () -> Unit,
    val period: DayPeriod,
    val setPeriod: (DayPeriod) -> Unit,
)

/** Conteúdo de uma aba: título + seções. Cada aba tem sua própria posição de rolagem. */
@Composable
private fun TabPage(
    tab: DashboardTab,
    state: DashboardUiState,
    selectedMealId: Long?,
    actions: DashboardActions,
    nav: Nav,
    wide: Boolean,
    modifier: Modifier,
) {
    val gutter = if (wide) Spacing.screenGutterWide else Spacing.screenGutter
    val top = if (wide) Spacing.l else Spacing.xs
    key(tab) {
        if (tab == DashboardTab.LOG) {
            // Registrar não usa lista preguiçosa: o compositor fica fixo no rodapé.
            Box(modifier, contentAlignment = Alignment.TopCenter) {
                QuickMealInput(
                    input = state.input,
                    preview = state.preview,
                    isSubmitting = state.isSubmitting,
                    aiEnabled = state.aiEnabled,
                    recents = state.recentMeals.map { it.rawInput.trim() }.distinctBy { it.lowercase() }.take(6),
                    onInputChange = actions.onInputChange,
                    onSubmit = actions.onSubmit,
                    modifier = Modifier
                        .widthIn(max = ContentMaxWidth)
                        .fillMaxSize()
                        .padding(start = gutter, end = gutter, top = top, bottom = Spacing.s)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    header = { DetailHeader("Registrar refeição", { nav.goTo(DashboardTab.FASTING) }, Modifier.fillMaxWidth()) },
                )
            }
        } else {
            TabList(tab, state, selectedMealId, actions, nav, top, gutter, modifier)
        }
    }
}

@Composable
private fun TabList(
    tab: DashboardTab,
    state: DashboardUiState,
    selectedMealId: Long?,
    actions: DashboardActions,
    nav: Nav,
    top: androidx.compose.ui.unit.Dp,
    gutter: androidx.compose.ui.unit.Dp,
    modifier: Modifier,
) {
    run {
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
                when (tab) {
                    DashboardTab.ANALYSIS -> DetailHeader("Análise", nav.back, w.padding(top = top), trailing = {
                        RoundIconButton(TabIcons.Info, "Como calculamos", nav.openMethod)
                    })
                    DashboardTab.METHOD -> DetailHeader(tab.title, nav.back, w.padding(top = top))
                    else -> LargeTitle(tab, w.padding(top = top))
                }
            }
            when (tab) {
                DashboardTab.FASTING -> fastingTab(state, actions, nav, w)
                DashboardTab.ANALYSIS -> analysisTab(state, selectedMealId, nav, w)
                DashboardTab.HISTORY -> historyTab(state, nav, w)
                DashboardTab.PROJECTION -> item(key = "goals") {
                    GoalsContent(state.profile, state.fastingGoal, actions.onSaveFastingGoal, { nav.goTo(DashboardTab.PROFILE) }, w)
                }
                DashboardTab.PROFILE -> item(key = "profile") {
                    ProfileContent(state.profile, state.fastingGoal, actions.onSaveProfile, actions.onSaveFastingGoal, nav.openMethod, w)
                }
                DashboardTab.METHOD -> item(key = "method") { MethodologyContent(w) }
                DashboardTab.LOG -> Unit
            }
        }
    }
}

private fun LazyListScope.fastingTab(state: DashboardUiState, actions: DashboardActions, nav: Nav, w: Modifier) {
    item(key = "fasting") {
        FastingTimerCard(
            status = state.fasting,
            goal = state.fastingGoal,
            stats = state.stats,
            onStartFast = { actions.onStartFast(0) },
            onStartEarlier = nav.startEarlier,
            onEndFast = nav.requestEndFast,
            modifier = w,
        )
    }
    val meal = state.lastMeal
    item(key = "last-meal") {
        Column(w) {
            if (meal != null) {
                SectionTitle("Última refeição", "Ver todas") { nav.goTo(DashboardTab.HISTORY) }
                MealHistoryItem(meal = meal, onClick = { nav.openMeal(meal) })
            } else {
                SectionTitle("Refeições")
                Group(contentPadding = Spacing.card) {
                    Text("Nenhuma refeição hoje", style = MetabolText.headline, color = Metabol.colors.label)
                    Text(
                        "Registre o que comeu e veja calorias, macros e o impacto na insulina. O jejum começa sozinho.",
                        style = MetabolText.subheadline,
                        color = Metabol.colors.secondaryLabel,
                        modifier = Modifier.padding(top = Spacing.xxs),
                    )
                    TextAction("Registrar refeição", { nav.goTo(DashboardTab.LOG) })
                }
            }
        }
    }
}

private fun LazyListScope.analysisTab(state: DashboardUiState, selectedMealId: Long?, nav: Nav, w: Modifier) {
    val meal = selectedMealId?.let { id -> state.recentMeals.firstOrNull { it.id == id } } ?: state.lastMeal
    if (meal == null) {
        item(key = "empty") {
            EmptyState(
                title = "Nada registrado ainda",
                text = "Depois do primeiro registro, você verá aqui calorias, macros, carga glicêmica e o índice insulinêmico estimado.",
                action = "Registrar refeição",
                onAction = { nav.goTo(DashboardTab.LOG) },
                modifier = w,
            )
        }
        return
    }
    val isLatest = meal.id == state.lastMeal?.id
    item(key = "impact-${meal.id}") {
        MealImpactCard(meal, w, title = if (isLatest) "Última refeição" else null, onDelete = { nav.requestDelete(meal) })
    }
    item(key = "disclaimer") { Disclaimer(w) }
}

private enum class ChartMode(val label: String) { FASTING("Jejum"), CALORIES("Calorias") }

private fun LazyListScope.historyTab(state: DashboardUiState, nav: Nav, w: Modifier) {
    val s = state.stats
    if (state.recentMeals.isEmpty() && s.completedCount == 0 && state.fasting == null) {
        item(key = "empty") {
            EmptyState(
                title = "Seu progresso começa aqui",
                text = "Complete o primeiro jejum ou registre uma refeição para ver gráficos, sequência de dias e recordes.",
                action = "Registrar refeição",
                onAction = { nav.goTo(DashboardTab.LOG) },
                modifier = w,
            )
        }
        return
    }
    item(key = "chart") {
        var mode by rememberSaveable { mutableStateOf(ChartMode.FASTING) }
        Column(w, verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
            Segmented(ChartMode.entries, mode, { it.label }, Modifier.fillMaxWidth()) { mode = it }
            Group(contentPadding = Spacing.card) {
                when (mode) {
                    ChartMode.FASTING -> FastingWeekChart(s.week, state.fastingGoal.fastingHours)
                    ChartMode.CALORIES -> WeeklyCaloriesChart(state.recentMeals, System.currentTimeMillis())
                }
            }
        }
    }
    item(key = "stats") {
        val c = Metabol.colors
        StatGrid(
            w,
            listOf(
                { m -> StatTile(TabIcons.Flame, c.orange, days(s.currentStreakDays), "Sequência atual", m, highlighted = s.currentStreakDays > 0) },
                { m -> StatTile(TabIcons.Trophy, c.yellow, days(s.bestStreakDays), "Sua melhor sequência", m) },
                { m -> StatTile(TabIcons.Check, c.green, "${s.completedCount}", "Jejuns concluídos", m) },
                { m -> StatTile(TabIcons.Bolt, c.accent, s.successRate?.let { "${(it * 100).roundToInt()}%" } ?: "—", "Bateram a meta de ${state.fastingGoal.fastingHours}h", m) },
            ),
        )
    }
    if (state.recentMeals.isEmpty()) return
    item(key = "filters") {
        Column(w) {
            SectionTitle("Refeições")
            FilterChips(DayPeriod.entries, nav.period, { it.label }, nav.setPeriod)
        }
    }
    val meals = state.recentMeals.filter { nav.period.matches(it.timestamp) }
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
            MealHistoryItem(meal = meal, onClick = { nav.openMeal(meal) }, modifier = w)
        }
    }
}

private fun days(n: Int) = if (n == 1) "1 dia" else "$n dias"

/** Folha de ações do botão "+": registrar refeição e iniciar/encerrar o jejum. */
@Composable
private fun AddSheet(fasting: Boolean, onLog: () -> Unit, onStart: () -> Unit, onEnd: () -> Unit, onDismiss: () -> Unit) {
    val c = Metabol.colors
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .clip(Shape.alert)
                .background(c.groupedSurface)
                .padding(Spacing.s),
            verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
        ) {
            Text(
                "O que você quer fazer?",
                style = MetabolText.headline,
                color = c.label,
                modifier = Modifier.padding(start = Spacing.xs, top = Spacing.xs, bottom = Spacing.xs).semantics { heading() },
            )
            SheetRow(TabIcons.Meal, c.orange, "Registrar refeição", "Analisa e inicia o jejum", onLog)
            if (fasting) SheetRow(TabIcons.Stop, c.red, "Encerrar jejum", "Termina o jejum em andamento", onEnd)
            else SheetRow(TabIcons.Fasting, c.accent, "Iniciar jejum", "Agora ou num horário anterior", onStart)
            TextAction("Cancelar", onDismiss, Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun SheetRow(icon: ImageVector, tint: Color, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(Shape.group)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(icon, tint)
        Spacer(Modifier.width(Spacing.s))
        Column(Modifier.weight(1f)) {
            Text(title, style = MetabolText.headline, color = Metabol.colors.label)
            Text(subtitle, style = MetabolText.footnote, color = Metabol.colors.secondaryLabel)
        }
        Icon(TabIcons.Chevron, contentDescription = null, tint = Metabol.colors.secondaryLabel, modifier = Modifier.size(Size.iconSmall))
    }
}

/** Escolha de quando o jejum começou: agora ou algumas horas atrás. */
@Composable
private fun StartFastDialog(onStart: (Int) -> Unit, onDismiss: () -> Unit) {
    val c = Metabol.colors
    val options = listOf(0, 60, 120, 180)
    var minutes by remember { mutableStateOf(0) }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .clip(Shape.alert)
                .background(c.groupedSurface)
                .padding(Spacing.cardHero),
        ) {
            Text("Quando você parou de comer?", style = MetabolText.headline, color = c.label, modifier = Modifier.semantics { heading() })
            Text(
                "O cronômetro conta a partir deste horário.",
                style = MetabolText.subheadline,
                color = c.secondaryLabel,
                modifier = Modifier.padding(top = Spacing.xxs, bottom = Spacing.m),
            )
            FilterChips(options, minutes, { if (it == 0) "Agora" else "${it / 60} h atrás" }, { minutes = it })
            Spacer(Modifier.height(Spacing.l))
            PrimaryButton("Iniciar jejum", onClick = { onStart(minutes) })
            TextAction("Cancelar", onDismiss, Modifier.align(Alignment.CenterHorizontally))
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
                color = Metabol.colors.accentText,
                modifier = Modifier.clip(Shape.capsule).clickable(role = Role.Button, onClick = onAction).padding(horizontal = 6.dp, vertical = 4.dp),
            )
        }
    }
}

/** Cabeçalho de página de detalhe: voltar · título centralizado · ação opcional à direita. */
@Composable
private fun DetailHeader(title: String, onBack: () -> Unit, modifier: Modifier, trailing: (@Composable () -> Unit)? = null) {
    Box(modifier.height(Size.minTouch)) {
        RoundIconButton(TabIcons.Back, "Voltar", onBack, Modifier.align(Alignment.CenterStart))
        Text(
            title,
            style = MetabolText.headline,
            color = Metabol.colors.label,
            modifier = Modifier.align(Alignment.Center).semantics { heading() },
        )
        if (trailing != null) Box(Modifier.align(Alignment.CenterEnd)) { trailing() }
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
        color = Metabol.colors.secondaryLabel,
        textAlign = TextAlign.Center,
        modifier = modifier.padding(horizontal = Spacing.m),
    )
}

/** Abas da barra inferior; o botão central "+" abre a folha de ações. */
private val BarTabs = listOf(DashboardTab.FASTING, DashboardTab.HISTORY, null, DashboardTab.PROJECTION, DashboardTab.PROFILE)

/** Barra de abas inferior: superfície clara, ícones de linha e botão "+" flutuante no centro. */
@Composable
private fun TabBar(selected: DashboardTab, onSelect: (DashboardTab) -> Unit, onAdd: () -> Unit) {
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
                val active = t == selected.barTab
                val tint = if (active) c.accentText else c.secondaryLabel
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
                        color = if (active) c.accentText else c.secondaryLabel,
                        maxLines = 1,
                    )
                }
            }
        }
        AddButton(
            onClick = onAdd,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

/** Botão circular "+" em destaque (abre a folha de ações). */
@Composable
private fun AddButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Metabol.colors
    Box(
        modifier
            .size(58.dp)
            .shadow(16.dp, CircleShape, ambientColor = c.accent, spotColor = c.accent)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(c.accent, lerp(c.accent, c.accentEnd, 0.45f))))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Adicionar: registrar refeição ou jejum" },
        contentAlignment = Alignment.Center,
    ) {
        Icon(TabIcons.Plus, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(26.dp))
    }
}

/** Barra lateral no estilo macOS para telas largas. */
@Composable
private fun Sidebar(selected: DashboardTab, onSelect: (DashboardTab) -> Unit, onAdd: () -> Unit) {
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
            PrimaryButton("+  Novo registro", onClick = onAdd, modifier = Modifier.padding(bottom = Spacing.m))
            BarTabs.filterNotNull().forEach { t ->
                val active = t == selected.barTab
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
                    Icon(t.icon, contentDescription = null, tint = if (active) c.accentText else c.secondaryLabel, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(Spacing.s))
                    Text(
                        t.title,
                        style = MetabolText.subheadline,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (active) c.accentText else c.label,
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
