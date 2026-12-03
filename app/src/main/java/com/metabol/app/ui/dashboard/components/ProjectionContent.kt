package com.metabol.app.ui.dashboard.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.metabol.app.domain.engine.WeightProjectionEngine
import com.metabol.app.domain.model.ActivityLevel
import com.metabol.app.domain.model.BiologicalSex
import com.metabol.app.domain.model.FastingProtocol
import com.metabol.app.domain.model.UserProfile
import com.metabol.app.domain.model.WeightForecast
import com.metabol.app.domain.model.WeightGoalResult
import com.metabol.app.ui.theme.Metabol
import com.metabol.app.ui.theme.MetabolText
import com.metabol.app.ui.theme.Shape
import com.metabol.app.ui.theme.Size
import com.metabol.app.ui.theme.Spacing

// =============================================================================================
// Perfil
// =============================================================================================

private val ActivityLevel.example: String
    get() = when (this) {
        ActivityLevel.SEDENTARY -> "Trabalho sentado, quase sem exercício"
        ActivityLevel.LIGHT -> "Caminha ou treina 1–3× por semana"
        ActivityLevel.MODERATE -> "Treina 3–5× por semana"
        ActivityLevel.INTENSE -> "Treino pesado 6–7× por semana"
    }

private val FastingProtocol.level: String
    get() = when (this) {
        FastingProtocol.P14_10 -> "Iniciante"
        FastingProtocol.P16_8 -> "Mais popular"
        FastingProtocol.P18_6 -> "Intermediário"
        FastingProtocol.P20_4 -> "Avançado"
    }

/**
 * Aba "Perfil": dados biométricos (com botões −/+ e digitação opcional), nível de atividade
 * com exemplos, meta de jejum e o acesso à metodologia.
 */
@Composable
fun ProfileContent(
    profile: UserProfile?,
    goal: FastingProtocol,
    onSaveProfile: (UserProfile) -> Unit,
    onSaveGoal: (FastingProtocol) -> Unit,
    onOpenMethod: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var age by rememberSaveable { mutableStateOf(profile?.age ?: 30) }
    var height by rememberSaveable { mutableStateOf(profile?.heightCm ?: 170.0) }
    var weight by rememberSaveable { mutableStateOf(profile?.weightKg ?: 70.0) }
    var sex by rememberSaveable { mutableStateOf(profile?.sex ?: BiologicalSex.FEMALE) }
    var activity by rememberSaveable { mutableStateOf(profile?.activity ?: ActivityLevel.LIGHT) }
    // O perfil salvo pode chegar depois da primeira composição.
    var synced by rememberSaveable { mutableStateOf(profile != null) }
    LaunchedEffect(profile) {
        if (profile != null && !synced) {
            age = profile.age; height = profile.heightCm; weight = profile.weightKg
            sex = profile.sex; activity = profile.activity; synced = true
        }
    }
    val draft = UserProfile(age, sex, height, weight, activity)
    val saved = profile == draft

    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.section)) {
        GroupSection(title = "Seus dados", contentPadding = 0.dp, footer = "Ficam só neste aparelho e servem para calcular o seu gasto de energia.") {
            StepperRow("Idade", age.toDouble(), "anos", 1.0, 18.0..100.0, decimals = 0) { age = it.toInt() }
            Hairline(startInset = Spacing.rowInset)
            StepperRow("Altura", height, "cm", 1.0, 120.0..230.0, decimals = 0) { height = it }
            Hairline(startInset = Spacing.rowInset)
            StepperRow("Peso", weight, "kg", 0.5, 35.0..300.0, decimals = 1) { weight = it }
            Hairline(startInset = Spacing.rowInset)
            Column(Modifier.padding(Spacing.card)) {
                Text("Sexo biológico", style = MetabolText.footnote, color = Metabol.colors.secondaryLabel)
                Spacer(Modifier.height(Spacing.xs))
                Segmented(BiologicalSex.entries, sex, { it.label }, Modifier.fillMaxWidth()) { sex = it }
            }
        }

        Column {
            SectionHeader("Atividade física")
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                ActivityLevel.entries.forEach { a ->
                    ChoiceCard(a.label, a.example, selected = a == activity, onClick = { activity = a })
                }
            }
        }

        PrimaryButton(if (saved) "Perfil salvo ✓" else "Salvar perfil", onClick = { onSaveProfile(draft) }, enabled = !saved)

        Column {
            SectionHeader("Meta de jejum")
            Text(
                "Define o tamanho do anel na tela Hoje.",
                style = MetabolText.subheadline,
                color = Metabol.colors.secondaryLabel,
                modifier = Modifier.padding(start = Spacing.xxs, bottom = Spacing.s),
            )
            StatGridLike(FastingProtocol.entries) { p, m ->
                ProtocolCard(p, selected = p == goal, onClick = { onSaveGoal(p) }, modifier = m)
            }
        }

        Group(contentPadding = 0.dp) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable(role = Role.Button, onClick = onOpenMethod)
                    .padding(horizontal = Spacing.card),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconTile(TabIcons.Method, Metabol.colors.accent, size = 36.dp)
                Spacer(Modifier.width(Spacing.s))
                Column(Modifier.weight(1f)) {
                    Text("Como calculamos", style = MetabolText.body, color = Metabol.colors.label)
                    Text("Fórmulas, fontes e limites", style = MetabolText.footnote, color = Metabol.colors.secondaryLabel)
                }
                Icon(TabIcons.Chevron, contentDescription = null, tint = Metabol.colors.secondaryLabel, modifier = Modifier.size(Size.iconSmall))
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text,
        style = MetabolText.title3,
        fontWeight = FontWeight.Bold,
        color = Metabol.colors.label,
        modifier = Modifier.padding(start = Spacing.xxs, bottom = Spacing.xs),
    )
}

/** Opção grande de escolha única (título + exemplo), estilo cartão. */
@Composable
private fun ChoiceCard(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Metabol.colors
    Row(
        modifier
            .fillMaxWidth()
            .softShadow(Shape.group, 8.dp)
            .clip(Shape.group)
            .background(if (selected) c.accentSoft else c.groupedSurface)
            .border(1.5.dp, if (selected) c.accent else Color.Transparent, Shape.group)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = Spacing.card, vertical = Spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MetabolText.headline, color = if (selected) c.accentText else c.label)
            Text(subtitle, style = MetabolText.footnote, color = c.secondaryLabel)
        }
        RadioDot(selected)
    }
}

@Composable
private fun RadioDot(selected: Boolean) {
    val c = Metabol.colors
    Box(
        Modifier.size(22.dp).clip(CircleShape).border(2.dp, if (selected) c.accent else c.tertiaryLabel, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) Box(Modifier.size(12.dp).clip(CircleShape).background(c.accent))
    }
}

@Composable
private fun ProtocolCard(p: FastingProtocol, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val c = Metabol.colors
    Column(
        modifier
            .softShadow(Shape.group, 8.dp)
            .clip(Shape.group)
            .background(if (selected) c.accentSoft else c.groupedSurface)
            .border(1.5.dp, if (selected) c.accent else Color.Transparent, Shape.group)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(Spacing.card),
    ) {
        Text(p.label, style = MetabolText.title3, fontWeight = FontWeight.Bold, color = if (selected) c.accentText else c.label)
        Text("${p.fastingHours}h de jejum · ${p.level}", style = MetabolText.footnote, color = c.secondaryLabel)
    }
}

@Composable
private fun <T> StatGridLike(items: List<T>, cell: @Composable (T, Modifier) -> Unit) {
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        items.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                row.forEach { cell(it, Modifier.weight(1f).fillMaxHeight()) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/**
 * Linha numérica com botões − e + (toque de 44 dp) e o valor editável no meio.
 * Evita o teclado na maioria dos ajustes; digitar continua possível.
 */
@Composable
fun StepperRow(
    label: String,
    value: Double,
    unit: String,
    step: Double,
    range: ClosedFloatingPointRange<Double>,
    decimals: Int,
    onChange: (Double) -> Unit,
) {
    val c = Metabol.colors
    val shown = if (decimals == 0) value.toInt().toString() else value.fmt1()
    var text by rememberSaveable { mutableStateOf(shown) }
    // Sincroniza com −/+ sem atrapalhar a digitação em andamento.
    LaunchedEffect(value) {
        if (text.replace(',', '.').toDoubleOrNull() != value) text = shown
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = Spacing.card, end = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MetabolText.body, color = c.label, modifier = Modifier.weight(1f))
        StepButton(TabIcons.Minus, "Diminuir $label", enabled = value - step >= range.start) { onChange((value - step).coerceIn(range)) }
        BasicTextField(
            value = text,
            onValueChange = { s ->
                val clean = s.filter { it.isDigit() || (decimals > 0 && (it == ',' || it == '.')) }.take(5)
                text = clean
                clean.replace(',', '.').toDoubleOrNull()?.takeIf { it in range }?.let(onChange)
            },
            singleLine = true,
            textStyle = MetabolText.headline.copy(color = c.label, textAlign = TextAlign.Center, fontFeatureSettings = "tnum"),
            cursorBrush = SolidColor(c.accentText),
            keyboardOptions = KeyboardOptions(keyboardType = if (decimals == 0) KeyboardType.Number else KeyboardType.Decimal),
            modifier = Modifier.width(64.dp).semantics { contentDescription = "$label: $shown $unit" },
        )
        StepButton(TabIcons.Plus, "Aumentar $label", enabled = value + step <= range.endInclusive) { onChange((value + step).coerceIn(range)) }
        Text(unit, style = MetabolText.subheadline, color = c.secondaryLabel, modifier = Modifier.width(40.dp).padding(start = Spacing.xxs))
    }
}

@Composable
private fun StepButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    val c = Metabol.colors
    Box(Modifier.size(Size.minTouch), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (enabled) c.accentSoft else c.fillSecondary)
                .clickable(enabled = enabled, role = Role.Button, onClickLabel = description, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = description, tint = if (enabled) c.accentText else c.tertiaryLabel, modifier = Modifier.size(16.dp))
        }
    }
}

/** Controle segmentado (44 dp): trilho lavanda e segmento escolhido em cápsula clara com sombra. */
@Composable
fun <T> Segmented(options: List<T>, selected: T, text: (T) -> String, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    val c = Metabol.colors
    Row(
        modifier
            .height(Size.minTouch)
            .clip(Shape.small)
            .background(c.fill)
            .padding(3.dp)
            .selectableGroup(),
    ) {
        options.forEach { option ->
            val active = option == selected
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(if (active && !c.isDark) Modifier.shadow(2.dp, Shape.small, ambientColor = c.shadow, spotColor = c.shadow) else Modifier)
                    .clip(Shape.small)
                    .background(if (active) (if (c.isDark) c.accentSoft else c.groupedSurface) else Color.Transparent)
                    .selectable(selected = active, role = Role.RadioButton, onClick = { onSelect(option) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text(option),
                    style = MetabolText.subheadline,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (active) c.label else c.secondaryLabel,
                    maxLines = 1,
                )
            }
        }
    }
}

// =============================================================================================
// Metas
// =============================================================================================

private enum class GoalMode(val label: String) { FORECAST("Quanto vou perder?"), GOAL("Quero perder X kg") }

/**
 * Aba "Metas": resumo do perfil, dois modos de projeção com entradas por chips + ajuste fino,
 * resultado traduzido em peso (com gráfico) e ações que ligam a meta ao cronômetro.
 */
@Composable
fun GoalsContent(
    profile: UserProfile?,
    goal: FastingProtocol,
    onSaveGoal: (FastingProtocol) -> Unit,
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var mode by rememberSaveable { mutableStateOf(GoalMode.FORECAST) }
    var protocol by rememberSaveable(goal) { mutableStateOf(goal) }
    var days by rememberSaveable { mutableStateOf(30) }
    var targetKg by rememberSaveable { mutableStateOf(5.0) }
    var targetDays by rememberSaveable { mutableStateOf(60) }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.section)) {
        if (profile == null) {
            Group(contentPadding = Spacing.cardHero, shape = Shape.hero) {
                IconTile(TabIcons.Profile, Metabol.colors.accent)
                Spacer(Modifier.height(Spacing.s))
                Text("Complete seu perfil", style = MetabolText.headline, color = Metabol.colors.label)
                Text(
                    "Com idade, altura, peso e atividade, calculamos quanto você pode perder com cada protocolo de jejum.",
                    style = MetabolText.subheadline,
                    color = Metabol.colors.secondaryLabel,
                    modifier = Modifier.padding(top = Spacing.xxs, bottom = Spacing.m),
                )
                PrimaryButton("Preencher perfil", onClick = onEditProfile)
            }
            Disclaimer()
            return@Column
        }

        ProfileSummary(profile, onEditProfile)
        Segmented(GoalMode.entries, mode, { it.label }, Modifier.fillMaxWidth()) { mode = it }

        when (mode) {
            GoalMode.FORECAST -> {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
                    InputLabel("Protocolo")
                    FilterChips(FastingProtocol.entries, protocol, { it.label }, { protocol = it })
                    InputLabel("Por quanto tempo")
                    QuickNumber(days, listOf(7, 14, 30, 60, 90), { "$it dias" }, step = 7, range = 7..365, unit = "dias") { days = it }
                }
                ForecastResult(profile, WeightProjectionEngine.forecast(profile, protocol, days), goal, onSaveGoal)
            }
            GoalMode.GOAL -> {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
                    InputLabel("Quanto quer perder")
                    QuickNumber(targetKg.toInt(), listOf(3, 5, 10, 15), { "$it kg" }, step = 1, range = 1..60, unit = "kg") { targetKg = it.toDouble() }
                    InputLabel("Em quanto tempo")
                    QuickNumber(targetDays, listOf(30, 60, 90, 180), { "$it dias" }, step = 7, range = 7..730, unit = "dias") { targetDays = it }
                }
                GoalResult(profile, WeightProjectionEngine.goal(profile, targetKg, targetDays), goal, onSaveGoal) { targetDays = it }
            }
        }
        Disclaimer()
    }
}

@Composable
private fun InputLabel(text: String) {
    Text(text, style = MetabolText.headline, color = Metabol.colors.label, modifier = Modifier.padding(start = Spacing.xxs))
}

/** Chips de valores comuns + ajuste fino com −/+. */
@Composable
private fun QuickNumber(value: Int, presets: List<Int>, label: (Int) -> String, step: Int, range: IntRange, unit: String, onChange: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        FilterChips(presets, value, label, onChange)
        if (value !in presets) {
            Group(contentPadding = 0.dp) {
                StepperRow("Personalizado", value.toDouble(), unit, step.toDouble(), range.first.toDouble()..range.last.toDouble(), 0) { onChange(it.toInt()) }
            }
        } else {
            TextAction("Outro valor", { onChange((value + step).coerceIn(range)) })
        }
    }
}

@Composable
private fun ProfileSummary(p: UserProfile, onEdit: () -> Unit) {
    val c = Metabol.colors
    Row(
        Modifier
            .fillMaxWidth()
            .softShadow(Shape.group, 8.dp)
            .clip(Shape.group)
            .background(c.groupedSurface)
            .padding(start = Spacing.card, top = Spacing.xs, bottom = Spacing.xs, end = Spacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(TabIcons.Profile, c.accent, size = 36.dp)
        Spacer(Modifier.width(Spacing.s))
        Column(Modifier.weight(1f)) {
            Text(
                "${p.age} anos · ${p.heightCm.toInt()} cm · ${p.weightKg.fmtKg()} kg",
                style = MetabolText.subheadline,
                fontWeight = FontWeight.SemiBold,
                color = c.label,
            )
            Text(
                "${p.activity.label} · gasta ~${WeightProjectionEngine.tdee(p).kcal()} kcal/dia",
                style = MetabolText.footnote,
                color = c.secondaryLabel,
            )
        }
        TextAction("Editar", onEdit)
    }
}

private fun Double.fmtKg(): String = if (this % 1.0 == 0.0) toInt().toString() else fmt1()

// ---------------------------------------------------------------------------------------------
// Resultados
// ---------------------------------------------------------------------------------------------

@Composable
private fun ForecastResult(p: UserProfile, f: WeightForecast, goal: FastingProtocol, onSaveGoal: (FastingProtocol) -> Unit) {
    val c = Metabol.colors
    val endMin = p.weightKg - f.totalLossKg.max
    val endMax = p.weightKg - f.totalLossKg.min
    Group(contentPadding = Spacing.cardHero, shape = Shape.hero) {
        Text("Em ${f.days} dias com ${f.protocol.label}", style = MetabolText.footnote, color = c.secondaryLabel)
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${p.weightKg.fmtKg()} → ${endMin.fmt1()}–${endMax.fmt1()}", style = MetabolText.title1, color = c.label)
            Text(" kg", style = MetabolText.title3, color = c.secondaryLabel, modifier = Modifier.padding(bottom = 4.dp))
        }
        Spacer(Modifier.height(Spacing.xxs))
        Text(
            "Com base no seu perfil, um protocolo de jejum de ${f.protocol.fastingHours}h por ${f.days} dias prevê uma perda " +
                "estimada entre ${f.totalLossKg.min.fmt1()} kg e ${f.totalLossKg.max.fmt1()} kg.",
            style = MetabolText.subheadline,
            color = c.label,
        )
        Spacer(Modifier.height(Spacing.l))
        WeightChart(p.weightKg, f.totalLossKg.min, f.totalLossKg.max, f.days, target = null)
        Spacer(Modifier.height(Spacing.l))
        Text(
            "Para isso, coma entre ${f.dailyIntake.min.kcal()} e ${f.dailyIntake.max.kcal()} kcal por dia na janela de " +
                "${24 - f.protocol.fastingHours}h. O jejum organiza o horário; o resultado vem do que você come na janela.",
            style = MetabolText.footnote,
            color = c.secondaryLabel,
        )
        if (f.intakeBelowFloor) {
            Spacer(Modifier.height(Spacing.s))
            WarningNote(
                "No limite mais intenso, o consumo ficaria abaixo de ${f.intakeFloor.kcal()} kcal/dia, o mínimo recomendado. " +
                    "Fique na parte de cima da faixa ou escolha um protocolo mais leve.",
            )
        }
        Spacer(Modifier.height(Spacing.l))
        if (f.protocol == goal) {
            Pill("Sua meta de jejum já é ${goal.label} ✓", c.green)
        } else {
            SecondaryButton("Usar ${f.protocol.label} como meta de jejum", onClick = { onSaveGoal(f.protocol) })
        }
    }
    Details(
        "Como chegamos nisso",
        listOf(
            "Gasto total (GET)" to "${f.tdee.kcal()} kcal/dia",
            "Déficit diário" to "${f.dailyDeficit.min.kcal()}–${f.dailyDeficit.max.kcal()} kcal",
            "Gordura (déficit × dias ÷ 7.700)" to "${f.fatLossKg.min.fmt1()}–${f.fatLossKg.max.fmt1()} kg",
            "Água dos primeiros dias" to "${f.waterLossKg.min.fmt1()}–${f.waterLossKg.max.fmt1()} kg",
        ),
    )
}

@Composable
private fun GoalResult(
    p: UserProfile,
    g: WeightGoalResult,
    goal: FastingProtocol,
    onSaveGoal: (FastingProtocol) -> Unit,
    onUseDays: (Int) -> Unit,
) {
    val c = Metabol.colors
    val weekly = g.requiredDailyDeficit * 7 / WeightProjectionEngine.KCAL_PER_KG_FAT
    Group(contentPadding = Spacing.cardHero, shape = Shape.hero) {
        Text("Ritmo necessário", style = MetabolText.footnote, color = c.secondaryLabel)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(weekly.fmt1(), style = MetabolText.title1, color = c.label)
            Text(" kg por semana", style = MetabolText.title3, color = c.secondaryLabel, modifier = Modifier.padding(bottom = 4.dp))
        }
        Spacer(Modifier.height(Spacing.m))
        RateGauge(weekly)
        Spacer(Modifier.height(Spacing.l))
        when (g) {
            is WeightGoalResult.Viable -> {
                Text(
                    "Dá para chegar lá com saúde. Coma até ${g.maxDailyIntake.kcal()} kcal por dia na janela alimentar, " +
                        "com o protocolo ${g.protocol.label}.",
                    style = MetabolText.subheadline,
                    color = c.label,
                )
                Spacer(Modifier.height(Spacing.l))
                WeightChart(p.weightKg, g.targetKg, g.targetKg, g.days, target = p.weightKg - g.targetKg)
                Spacer(Modifier.height(Spacing.l))
                if (g.protocol == goal) Pill("Sua meta de jejum já é ${goal.label} ✓", c.green)
                else PrimaryButton("Começar protocolo ${g.protocol.label}", onClick = { onSaveGoal(g.protocol) })
            }
            is WeightGoalResult.Aggressive -> {
                Text("Esse ritmo é rápido demais", style = MetabolText.headline, color = c.redText)
                Spacer(Modifier.height(Spacing.xxs))
                Text(
                    "O corpo não acompanha: você perderia massa muscular, ficaria mais cansado e teria mais chance de " +
                        "recuperar o peso depois. Que tal um caminho que dura?",
                    style = MetabolText.subheadline,
                    color = c.label,
                )
                val cp = g.counterProposal
                Spacer(Modifier.height(Spacing.l))
                if (cp == null) {
                    WarningNote(
                        "Com o seu gasto atual (${g.tdee.kcal()} kcal/dia), não há margem para um déficit seguro só com alimentação. " +
                            "Aumentar a atividade física ajuda; um nutricionista pode montar o plano com você.",
                    )
                } else {
                    val weeks = cp.idealWeeks.first
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(Shape.group)
                            .background(c.green.copy(alpha = if (c.isDark) 0.14f else 0.08f))
                            .padding(Spacing.card),
                    ) {
                        Text("Caminho sugerido", style = MetabolText.footnote, fontWeight = FontWeight.SemiBold, color = c.greenText)
                        Text(
                            "${g.targetKg.fmtKg()} kg em $weeks semanas (≈ ${(g.targetKg / weeks).fmt1()} kg/semana), comendo cerca de " +
                                "${cp.dailyIntake.kcal()} kcal/dia com ${cp.protocol.label}. Em ${g.days} dias, isso já dá " +
                                "${cp.lossInPeriodKg.min.fmt1()}–${cp.lossInPeriodKg.max.fmt1()} kg.",
                            style = MetabolText.subheadline,
                            color = c.label,
                            modifier = Modifier.padding(top = Spacing.xxs),
                        )
                    }
                    Spacer(Modifier.height(Spacing.m))
                    PrimaryButton("Usar $weeks semanas", onClick = { onUseDays(weeks * 7) })
                }
            }
        }
    }
    Details(
        "Como chegamos nisso",
        listOf(
            "Gasto total (GET)" to "${g.tdee.kcal()} kcal/dia",
            "Déficit necessário" to "${g.requiredDailyDeficit.kcal()} kcal/dia",
            "Faixa segura" to "500–1.000 kcal/dia",
            "Conta" to "kg × 7.700 ÷ dias",
        ),
    )
}

/** Medidor horizontal do ritmo semanal com a zona saudável (0,5–1 kg/semana) destacada. */
@Composable
private fun RateGauge(weeklyKg: Double) {
    val c = Metabol.colors
    val max = 2.5
    val pos = (weeklyKg / max).toFloat().coerceIn(0f, 1f)
    Column(Modifier.semantics(mergeDescendants = true) {
        contentDescription = "Ritmo de ${weeklyKg.fmt1()} quilos por semana. Faixa saudável: 0,5 a 1."
    }) {
        Box(Modifier.fillMaxWidth().height(24.dp)) {
            Canvas(Modifier.fillMaxWidth().height(24.dp)) {
                val y = size.height / 2
                val h = 8.dp.toPx()
                fun x(kg: Double) = (kg / max).toFloat() * size.width
                drawLine(c.fill, Offset(0f, y), Offset(size.width, y), strokeWidth = h, cap = StrokeCap.Round)
                drawLine(c.green, Offset(x(0.5), y), Offset(x(1.0), y), strokeWidth = h)
                drawLine(c.red.copy(alpha = 0.55f), Offset(x(1.1), y), Offset(size.width, y), strokeWidth = h, cap = StrokeCap.Round)
                val mx = pos * size.width
                drawCircle(Color.Black.copy(alpha = 0.12f), 11.dp.toPx(), Offset(mx.coerceIn(11.dp.toPx(), size.width - 11.dp.toPx()), y + 1.dp.toPx()))
                drawCircle(c.groupedSurface, 10.dp.toPx(), Offset(mx.coerceIn(11.dp.toPx(), size.width - 11.dp.toPx()), y))
                drawCircle(
                    when { weeklyKg > 1.1 -> c.red; weeklyKg >= 0.5 -> c.green; else -> c.accent },
                    5.dp.toPx(), Offset(mx.coerceIn(11.dp.toPx(), size.width - 11.dp.toPx()), y),
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = Spacing.xxs)) {
            Text("leve", style = MetabolText.caption2, color = c.secondaryLabel, modifier = Modifier.weight(0.5f))
            Text("saudável 0,5–1", style = MetabolText.caption2, color = c.greenText, modifier = Modifier.weight(0.8f))
            Text("arriscado", style = MetabolText.caption2, color = c.redText, textAlign = TextAlign.End, modifier = Modifier.weight(1.2f))
        }
    }
}

/** Projeção do peso ao longo do prazo: faixa sombreada (estimativa) e meta tracejada. */
@Composable
private fun WeightChart(startKg: Double, lossMin: Double, lossMax: Double, days: Int, target: Double?) {
    val c = Metabol.colors
    val endHi = startKg - lossMin
    val endLo = startKg - lossMax
    val lo = minOf(endLo, target ?: endLo) - 0.5
    val hi = startKg + 0.5
    Column(Modifier.semantics(mergeDescendants = true) {
        contentDescription = "Gráfico: de ${startKg.fmt1()} quilos hoje para ${endLo.fmt1()} a ${endHi.fmt1()} quilos no dia $days."
    }) {
        Row {
            Text("${startKg.fmt1()} kg", style = MetabolText.caption1, color = c.secondaryLabel, modifier = Modifier.weight(1f))
            Text(if (endLo == endHi) "${endLo.fmt1()} kg" else "${endLo.fmt1()}–${endHi.fmt1()} kg", style = MetabolText.caption1, color = c.accentText)
        }
        Canvas(Modifier.fillMaxWidth().height(120.dp).padding(vertical = Spacing.xs)) {
            fun y(kg: Double) = ((hi - kg) / (hi - lo)).toFloat() * size.height
            val w = size.width
            target?.let {
                drawLine(
                    c.green, Offset(0f, y(it)), Offset(w, y(it)), strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                )
            }
            val band = Path().apply {
                moveTo(0f, y(startKg)); lineTo(w, y(endHi)); lineTo(w, y(endLo)); close()
            }
            drawPath(band, c.accent.copy(alpha = 0.18f))
            drawLine(c.accent, Offset(0f, y(startKg)), Offset(w, y((endHi + endLo) / 2)), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(c.groupedSurface, 6.dp.toPx(), Offset(0f + 6.dp.toPx(), y(startKg)))
            drawCircle(c.accent, 4.dp.toPx(), Offset(0f + 6.dp.toPx(), y(startKg)))
            drawCircle(c.accentEnd, 5.dp.toPx(), Offset(w - 5.dp.toPx(), y((endHi + endLo) / 2)))
        }
        Row {
            Text("Hoje", style = MetabolText.caption2, color = c.secondaryLabel, modifier = Modifier.weight(1f))
            if (target != null) Text("- - meta  ", style = MetabolText.caption2, color = c.greenText)
            Text("Dia $days", style = MetabolText.caption2, color = c.secondaryLabel)
        }
    }
}

/** Seção recolhível com pares rótulo/valor (revelação gradual dos números técnicos). */
@Composable
private fun Details(title: String, rows: List<Pair<String, String>>) {
    var open by rememberSaveable(title) { mutableStateOf(false) }
    val c = Metabol.colors
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clip(Shape.small)
                .clickable(role = Role.Button, onClickLabel = if (open) "Recolher" else "Mostrar") { open = !open }
                .padding(horizontal = Spacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MetabolText.subheadline, fontWeight = FontWeight.SemiBold, color = c.accentText, modifier = Modifier.weight(1f))
            Text(if (open) "Ocultar" else "Mostrar", style = MetabolText.footnote, color = c.secondaryLabel)
        }
        if (open) {
            Group(contentPadding = 0.dp) {
                rows.forEachIndexed { i, (k, v) ->
                    if (i > 0) Hairline(startInset = Spacing.rowInset)
                    ListRow(Modifier.padding(horizontal = Spacing.card)) {
                        Text(k, style = MetabolText.subheadline, color = c.secondaryLabel, modifier = Modifier.weight(1f).padding(vertical = Spacing.s))
                        Text(v, style = MetabolText.subheadline.copy(fontFeatureSettings = "tnum"), color = c.label, textAlign = TextAlign.End)
                    }
                }
            }
        }
    }
}

@Composable
private fun WarningNote(text: String) {
    val c = Metabol.colors
    Row(Modifier.fillMaxWidth().clip(Shape.small).background(c.orange.copy(alpha = 0.12f)).padding(Spacing.s)) {
        Icon(TabIcons.Info, contentDescription = null, tint = c.orangeText, modifier = Modifier.size(Size.iconSmall).padding(top = 1.dp))
        Spacer(Modifier.width(Spacing.xs))
        Text(text, style = MetabolText.footnote, color = c.label)
    }
}

@Composable
private fun Disclaimer() {
    Text(
        "Estimativas matemáticas (1 kg de gordura ≈ 7.700 kcal) que não consideram adaptação metabólica. " +
            "Não substituem o acompanhamento de um nutricionista ou médico.",
        style = MetabolText.footnote,
        color = Metabol.colors.secondaryLabel,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp).padding(horizontal = Spacing.m),
    )
}

/** 2567.4 → "2.567" */
internal fun Double.kcal(): String = String.format(PtBr, "%,.0f", this)
