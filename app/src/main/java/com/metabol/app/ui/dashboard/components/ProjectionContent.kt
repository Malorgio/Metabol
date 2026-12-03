package com.metabol.app.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Warning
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import com.metabol.app.domain.model.Range
import com.metabol.app.domain.model.UserProfile
import com.metabol.app.domain.model.WeightForecast
import com.metabol.app.domain.model.WeightGoalResult
import com.metabol.app.ui.theme.Metabol
import com.metabol.app.ui.theme.MetabolText
import com.metabol.app.ui.theme.Shape
import com.metabol.app.ui.theme.Size
import com.metabol.app.ui.theme.Spacing
import kotlinx.coroutines.delay

private enum class ProjectionMode(val label: String) { FORECAST("Previsão"), GOAL("Meta por prazo") }

/**
 * Aba "Projeção": perfil biométrico + dois modos.
 * - Previsão: quanto um protocolo de jejum deve fazer perder em N dias.
 * - Meta por prazo: o que é preciso para perder X kg em Y dias, com trava de segurança clínica.
 * Cálculos em [WeightProjectionEngine]; o perfil é salvo automaticamente quando válido.
 */
@Composable
fun ProjectionContent(profile: UserProfile?, onSaveProfile: (UserProfile) -> Unit, modifier: Modifier = Modifier) {
    var age by rememberSaveable { mutableStateOf(profile?.age?.toString() ?: "") }
    var height by rememberSaveable { mutableStateOf(profile?.heightCm?.let { num(it) } ?: "") }
    var weight by rememberSaveable { mutableStateOf(profile?.weightKg?.let { num(it) } ?: "") }
    var sex by rememberSaveable { mutableStateOf(profile?.sex ?: BiologicalSex.FEMALE) }
    var activity by rememberSaveable { mutableStateOf(profile?.activity ?: ActivityLevel.LIGHT) }
    var mode by rememberSaveable { mutableStateOf(ProjectionMode.FORECAST) }
    var protocol by rememberSaveable { mutableStateOf(FastingProtocol.P16_8) }
    var days by rememberSaveable { mutableStateOf("30") }
    var targetKg by rememberSaveable { mutableStateOf("5") }
    var targetDays by rememberSaveable { mutableStateOf("60") }

    // O perfil salvo pode chegar depois da primeira composição: preenche os campos ainda vazios.
    LaunchedEffect(profile) {
        if (profile != null && age.isEmpty() && height.isEmpty() && weight.isEmpty()) {
            age = profile.age.toString(); height = num(profile.heightCm); weight = num(profile.weightKg)
            sex = profile.sex; activity = profile.activity
        }
    }

    val parsed = parseProfile(age, height, weight, sex, activity)
    // Salva com um pequeno atraso para não gravar a cada tecla.
    LaunchedEffect(parsed) {
        if (parsed != null && parsed != profile) {
            delay(600)
            onSaveProfile(parsed)
        }
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.section)) {
        GroupSection(
            title = "Seu perfil",
            footer = parsed?.let {
                "Taxa metabólica basal ${WeightProjectionEngine.bmr(it).kcal()} kcal (Mifflin-St Jeor) · " +
                    "gasto total ${WeightProjectionEngine.tdee(it).kcal()} kcal/dia (× ${it.activity.factor.toString().replace('.', ',')})."
            } ?: profileHint(age, height, weight),
            contentPadding = 0.dp,
        ) {
            NumberRow("Idade", age, "anos", integer = true) { age = it }
            Hairline(startInset = Spacing.rowInset)
            NumberRow("Altura", height, "cm") { height = it }
            Hairline(startInset = Spacing.rowInset)
            NumberRow("Peso atual", weight, "kg") { weight = it }
            Hairline(startInset = Spacing.rowInset)
            LabeledSegments("Sexo biológico", BiologicalSex.entries, sex, { it.label }) { sex = it }
            Hairline(startInset = Spacing.rowInset)
            LabeledSegments("Atividade física", ActivityLevel.entries, activity, { it.label }) { activity = it }
        }

        Segmented(ProjectionMode.entries, mode, { it.label }, Modifier.fillMaxWidth()) { mode = it }

        when (mode) {
            ProjectionMode.FORECAST -> {
                GroupSection(title = "Protocolo", contentPadding = 0.dp) {
                    LabeledSegments("Jejum : janela alimentar", FastingProtocol.entries, protocol, { it.label }) { protocol = it }
                    Hairline(startInset = Spacing.rowInset)
                    NumberRow("Duração", days, "dias", integer = true) { days = it }
                }
                val d = days.toIntOrNull()?.takeIf { it in 1..730 }
                when {
                    parsed == null -> NeedsProfile()
                    d == null -> InvalidInput("Informe uma duração entre 1 e 730 dias.")
                    else -> ForecastResult(WeightProjectionEngine.forecast(parsed, protocol, d))
                }
            }
            ProjectionMode.GOAL -> {
                GroupSection(title = "Objetivo", contentPadding = 0.dp) {
                    NumberRow("Perder", targetKg, "kg") { targetKg = it }
                    Hairline(startInset = Spacing.rowInset)
                    NumberRow("Em", targetDays, "dias", integer = true) { targetDays = it }
                }
                val kg = targetKg.toDecimal()?.takeIf { it > 0 && it <= 100 }
                val d = targetDays.toIntOrNull()?.takeIf { it in 1..730 }
                when {
                    parsed == null -> NeedsProfile()
                    kg == null || d == null -> InvalidInput("Informe a meta em kg (até 100) e o prazo em dias (1 a 730).")
                    else -> GoalResult(WeightProjectionEngine.goal(parsed, kg, d))
                }
            }
        }

        Text(
            "Projeções são estimativas matemáticas (1 kg de gordura ≈ 7.700 kcal) e não consideram adaptação " +
                "metabólica. O jejum intermitente restringe o horário das refeições: o resultado depende da " +
                "qualidade e da quantidade do que você come na janela alimentar. Não substitui o acompanhamento " +
                "de um nutricionista ou médico.",
            style = MetabolText.caption1,
            color = Metabol.colors.tertiaryLabel,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.m),
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Resultados
// ---------------------------------------------------------------------------------------------

@Composable
private fun ForecastResult(f: WeightForecast) {
    val c = Metabol.colors
    GroupSection(title = "Previsão", contentPadding = Spacing.l) {
        Text("Perda estimada", style = MetabolText.footnote, color = c.secondaryLabel)
        RangeHeadline(f.totalLossKg, "kg")
        Spacer(Modifier.height(Spacing.xs))
        Text(
            "Com base no seu perfil, um protocolo de jejum de ${f.protocol.fastingHours}h por ${f.days} dias prevê " +
                "uma perda estimada entre ${f.totalLossKg.min.fmt1()} kg e ${f.totalLossKg.max.fmt1()} kg.",
            style = MetabolText.subheadline,
            color = c.label,
        )
        Spacer(Modifier.height(Spacing.m))
        Hairline()
        DetailRow("Déficit diário", "${f.dailyDeficit.min.kcal()}–${f.dailyDeficit.max.kcal()} kcal")
        Hairline()
        DetailRow("Consumo na janela alimentar", "${f.dailyIntake.min.kcal()}–${f.dailyIntake.max.kcal()} kcal/dia")
        Hairline()
        DetailRow("Gordura (déficit ÷ 7.700)", "${f.fatLossKg.min.fmt1()}–${f.fatLossKg.max.fmt1()} kg")
        Hairline()
        DetailRow("Retenção hídrica inicial", "${f.waterLossKg.min.fmt1()}–${f.waterLossKg.max.fmt1()} kg")
        Spacer(Modifier.height(Spacing.s))
        Text(
            "Para chegar a esse número, a janela de ${24 - f.protocol.fastingHours}h precisa somar entre " +
                "${f.dailyIntake.min.kcal()} e ${f.dailyIntake.max.kcal()} kcal por dia — ${(f.protocol.minDeficit * 100).toInt()}% a " +
                "${(f.protocol.maxDeficit * 100).toInt()}% abaixo do seu gasto de ${f.tdee.kcal()} kcal.",
            style = MetabolText.footnote,
            color = c.secondaryLabel,
        )
        if (f.intakeBelowFloor) {
            Spacer(Modifier.height(Spacing.m))
            WarningNote(
                "No limite mais intenso deste protocolo o consumo ficaria abaixo de ${f.intakeFloor.kcal()} kcal/dia, " +
                    "o mínimo recomendado. Prefira a parte de cima da faixa ou um protocolo mais leve.",
            )
        }
    }
}

@Composable
private fun GoalResult(g: WeightGoalResult) {
    val c = Metabol.colors
    when (g) {
        is WeightGoalResult.Viable -> GroupSection(title = "Plano", contentPadding = Spacing.l) {
            Pill("Meta segura", c.green)
            Spacer(Modifier.height(Spacing.s))
            Text("Coma no máximo", style = MetabolText.footnote, color = c.secondaryLabel)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(g.maxDailyIntake.kcal(), style = MetabolText.numeralLarge, color = c.label)
                Text(" kcal/dia", style = MetabolText.title3, color = c.secondaryLabel, modifier = Modifier.padding(bottom = 4.dp))
            }
            Text(
                "na janela alimentar, com o protocolo ${g.protocol.label} (${g.protocol.fastingHours}h de jejum).",
                style = MetabolText.subheadline,
                color = c.label,
            )
            Spacer(Modifier.height(Spacing.m))
            Hairline()
            DetailRow("Déficit necessário", "${g.requiredDailyDeficit.kcal()} kcal/dia")
            Hairline()
            DetailRow("Ritmo", "${g.weeklyLossKg.fmt1()} kg/semana")
            Hairline()
            DetailRow("Gasto total (GET)", "${g.tdee.kcal()} kcal/dia")
            if (g.weeklyLossKg < 0.5) {
                Spacer(Modifier.height(Spacing.s))
                Text(
                    "Ritmo leve: dá para manter com folga. Se quiser chegar antes, o limite saudável é cerca de 1 kg por semana.",
                    style = MetabolText.footnote,
                    color = c.secondaryLabel,
                )
            }
        }
        is WeightGoalResult.Aggressive -> {
            GroupSection(title = "Atenção", contentPadding = Spacing.l) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Warning, contentDescription = null, tint = c.orange, modifier = Modifier.size(Size.icon))
                    Spacer(Modifier.width(Spacing.xs))
                    Text("Meta agressiva demais", style = MetabolText.headline, color = c.label)
                }
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    buildString {
                        append("Perder ${g.targetKg.fmt1()} kg em ${g.days} dias exige um déficit de cerca de ")
                        append("${g.requiredDailyDeficit.kcal()} kcal por dia")
                        if (g.belowIntakeFloor) {
                            append(
                                if (g.requiredDailyIntake > 0) ", ou seja, comer só ${g.requiredDailyIntake.kcal()} kcal/dia"
                                else ", mais do que você gasta no dia inteiro",
                            )
                        }
                        append(". O seguro é 500 a 1.000 kcal por dia (0,5 a 1 kg por semana). ")
                        append("Acima disso aumentam a perda de massa magra, o efeito rebote e a fadiga. ")
                        append("Seu esforço vale mais num plano que você consegue manter.")
                    },
                    style = MetabolText.subheadline,
                    color = c.label,
                )
            }
            val cp = g.counterProposal
            if (cp == null) {
                GroupSection(title = "Contraproposta", contentPadding = Spacing.l) {
                    Text(
                        "Com o seu gasto atual de ${g.tdee.kcal()} kcal, não há espaço para um déficit seguro só com " +
                            "alimentação sem ficar abaixo de ${g.intakeFloor.kcal()} kcal/dia. Aumentar a atividade física " +
                            "eleva o gasto; procure um nutricionista para montar o plano.",
                        style = MetabolText.subheadline,
                        color = c.label,
                    )
                }
            } else {
                GroupSection(title = "Contraproposta realista", contentPadding = Spacing.l) {
                    Text("Em ${g.days} dias, com segurança", style = MetabolText.footnote, color = c.secondaryLabel)
                    RangeHeadline(cp.lossInPeriodKg, "kg")
                    Text(
                        "usando o protocolo ${cp.protocol.label} e consumindo cerca de ${cp.dailyIntake.kcal()} kcal/dia " +
                            "na janela alimentar.",
                        style = MetabolText.subheadline,
                        color = c.label,
                    )
                    Spacer(Modifier.height(Spacing.m))
                    Hairline()
                    DetailRow(
                        "Prazo ideal para ${g.targetKg.fmt1()} kg",
                        if (cp.idealWeeks.first == cp.idealWeeks.last) "${cp.idealWeeks.first} semanas"
                        else "${cp.idealWeeks.first} a ${cp.idealWeeks.last} semanas",
                    )
                    Hairline()
                    DetailRow("Déficit saudável", "${cp.healthyDailyDeficit.min.kcal()}–${cp.healthyDailyDeficit.max.kcal()} kcal/dia")
                    Hairline()
                    DetailRow("Gasto total (GET)", "${g.tdee.kcal()} kcal/dia")
                }
            }
        }
    }
}

@Composable
private fun RangeHeadline(r: Range, unit: String) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text("${r.min.fmt1()}–${r.max.fmt1()}", style = MetabolText.numeralLarge, color = Metabol.colors.label)
        Text(" $unit", style = MetabolText.title3, color = Metabol.colors.secondaryLabel, modifier = Modifier.padding(bottom = 4.dp))
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    ListRow {
        Text(label, style = MetabolText.subheadline, color = Metabol.colors.secondaryLabel, modifier = Modifier.weight(1f).padding(vertical = Spacing.s))
        Spacer(Modifier.width(Spacing.s))
        Text(value, style = MetabolText.subheadline.copy(fontFeatureSettings = "tnum"), color = Metabol.colors.label, textAlign = TextAlign.End)
    }
}

@Composable
private fun WarningNote(text: String) {
    val c = Metabol.colors
    Row(
        Modifier.fillMaxWidth().clip(Shape.small).background(c.orange.copy(alpha = 0.12f)).padding(Spacing.s),
    ) {
        Icon(Icons.Outlined.Warning, contentDescription = null, tint = c.orange, modifier = Modifier.size(Size.iconSmall).padding(top = 1.dp))
        Spacer(Modifier.width(Spacing.xs))
        Text(text, style = MetabolText.footnote, color = c.label)
    }
}

@Composable
private fun NeedsProfile() = GroupSection(title = null, contentPadding = Spacing.l) {
    Text("Preencha seu perfil", style = MetabolText.headline, color = Metabol.colors.label)
    Text(
        "Idade, altura e peso são necessários para calcular seu gasto energético.",
        style = MetabolText.subheadline,
        color = Metabol.colors.secondaryLabel,
        modifier = Modifier.padding(top = Spacing.xxs),
    )
}

@Composable
private fun InvalidInput(text: String) = GroupSection(title = null, contentPadding = Spacing.l) {
    Text(text, style = MetabolText.subheadline, color = Metabol.colors.secondaryLabel)
}

// ---------------------------------------------------------------------------------------------
// Controles
// ---------------------------------------------------------------------------------------------

/** Linha de formulário no estilo Ajustes do iOS: rótulo à esquerda, número editável e unidade à direita. */
@Composable
private fun NumberRow(label: String, value: String, unit: String, integer: Boolean = false, onChange: (String) -> Unit) {
    val c = Metabol.colors
    ListRow(Modifier.padding(horizontal = Spacing.rowInset)) {
        Text(label, style = MetabolText.body, color = c.label, modifier = Modifier.weight(1f))
        BasicTextField(
            value = value,
            onValueChange = { s -> onChange(s.filter { it.isDigit() || (!integer && (it == ',' || it == '.')) }.take(6)) },
            singleLine = true,
            textStyle = MetabolText.body.copy(color = c.label, textAlign = TextAlign.End, fontFeatureSettings = "tnum"),
            cursorBrush = SolidColor(c.accent),
            keyboardOptions = KeyboardOptions(keyboardType = if (integer) KeyboardType.Number else KeyboardType.Decimal),
            modifier = Modifier.widthIn(min = 64.dp, max = 120.dp).semantics { contentDescription = "$label em $unit" },
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterEnd) {
                    if (value.isEmpty()) Text("—", style = MetabolText.body, color = c.tertiaryLabel)
                    inner()
                }
            },
        )
        Spacer(Modifier.width(6.dp))
        Text(unit, style = MetabolText.body, color = c.secondaryLabel)
    }
}

@Composable
private fun <T> LabeledSegments(label: String, options: List<T>, selected: T, text: (T) -> String, onSelect: (T) -> Unit) {
    Column(Modifier.padding(horizontal = Spacing.rowInset, vertical = Spacing.s)) {
        Text(label, style = MetabolText.footnote, color = Metabol.colors.secondaryLabel)
        Spacer(Modifier.height(6.dp))
        Segmented(options, selected, text, Modifier.fillMaxWidth(), onSelect)
    }
}

/** Controle segmentado no estilo iOS: trilho cinza, segmento escolhido em cápsula clara com sombra leve. */
@Composable
fun <T> Segmented(options: List<T>, selected: T, text: (T) -> String, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    val c = Metabol.colors
    Row(
        modifier
            .height(36.dp)
            .clip(Shape.small)
            .background(c.fill)
            .padding(2.dp)
            .selectableGroup(),
    ) {
        options.forEach { option ->
            val active = option == selected
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(if (active) Modifier.shadow(1.dp, Shape.small) else Modifier)
                    .clip(Shape.small)
                    .background(if (active) (if (c.isDark) Color(0xFF636366) else Color.White) else Color.Transparent)
                    .selectable(selected = active, role = Role.RadioButton, onClick = { onSelect(option) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text(option),
                    style = MetabolText.footnote,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    color = c.label,
                    maxLines = 1,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Utilitários
// ---------------------------------------------------------------------------------------------

private fun String.toDecimal(): Double? = replace(',', '.').toDoubleOrNull()

private fun parseProfile(age: String, height: String, weight: String, sex: BiologicalSex, activity: ActivityLevel): UserProfile? {
    val a = age.toIntOrNull()?.takeIf { it in 18..100 } ?: return null
    val h = height.toDecimal()?.takeIf { it in 120.0..230.0 } ?: return null
    val w = weight.toDecimal()?.takeIf { it in 35.0..300.0 } ?: return null
    return UserProfile(a, sex, h, w, activity)
}

private fun profileHint(age: String, height: String, weight: String): String {
    val a = age.toIntOrNull()
    return when {
        age.isBlank() || height.isBlank() || weight.isBlank() -> "Preencha idade, altura e peso. Os dados ficam só neste aparelho."
        a != null && a < 18 -> "As projeções são para adultos (18 anos ou mais)."
        else -> "Confira os valores: idade 18–100 anos, altura 120–230 cm, peso 35–300 kg."
    }
}

/** 2567.4 → "2.567" */
internal fun Double.kcal(): String = String.format(PtBr, "%,.0f", this)

private fun num(x: Double): String = if (x % 1.0 == 0.0) x.toInt().toString() else x.fmt1()
