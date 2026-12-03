package com.metabol.app.ui.dashboard.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metabol.app.domain.model.MealAnalysis
import com.metabol.app.ui.theme.Metabol
import com.metabol.app.ui.theme.MetabolText
import com.metabol.app.ui.theme.Shape
import com.metabol.app.ui.theme.Size
import com.metabol.app.ui.theme.Spacing
import com.metabol.app.ui.theme.color

private val examples = listOf(
    "2 pães de queijo e 1 café sem açúcar",
    "arroz com feijão, 1 bife e salada",
    "3 ovos mexidos com 1 fatia de queijo",
    "1 tapioca com queijo coalho",
    "1 scoop de whey com 1 banana",
    "açaí na tigela com granola",
)

/** Opções de "quando comi" (minutos atrás). */
private val mealTimes = listOf(0 to "Agora", 30 to "30 min atrás", 60 to "1 h atrás", 120 to "2 h atrás")

/**
 * Tela "Registrar": conteúdo rolável (quando, recentes, sugestões e pré-visualização ao vivo)
 * e o compositor fixo embaixo, como num app de mensagens, sempre acima do teclado.
 */
@Composable
fun QuickMealInput(
    input: String,
    preview: MealAnalysis?,
    isSubmitting: Boolean,
    aiEnabled: Boolean,
    recents: List<String>,
    onInputChange: (String) -> Unit,
    onSubmit: (minutesAgo: Int) -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit = {},
) {
    val c = Metabol.colors
    var minutesAgo by rememberSaveable { mutableStateOf(0) }
    val submit = { if (input.isNotBlank() && !isSubmitting) onSubmit(minutesAgo) }
    Column(modifier) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = Spacing.m),
            verticalArrangement = Arrangement.spacedBy(Spacing.l),
        ) {
            header()
            Column {
                ChipLabel("Quando você comeu?")
                FilterChips(mealTimes.map { it.first }, minutesAgo, { m -> mealTimes.first { it.first == m }.second }, { minutesAgo = it })
            }
            if (recents.isNotEmpty() && input.isBlank()) {
                Column {
                    ChipLabel("Recentes")
                    ChipRow(recents, onInputChange)
                }
            }
            if (input.isBlank()) {
                Column {
                    ChipLabel("Sugestões")
                    ChipRow(examples, onInputChange)
                }
            }
            AnimatedVisibility(visible = preview != null && input.isNotBlank()) {
                preview?.let { p ->
                    Group { LivePreview(p, aiEnabled) }
                }
            }
            Text(
                "Registrar inicia o jejum a partir do horário escolhido. " +
                    if (aiEnabled) "Análise pela base local, com IA para itens desconhecidos." else "Análise pela base local, sem internet.",
                style = MetabolText.footnote,
                color = c.secondaryLabel,
                modifier = Modifier.padding(horizontal = Spacing.xxs),
            )
        }
        Composer(input, isSubmitting, onInputChange, submit)
    }
}

@Composable
private fun ChipLabel(text: String) {
    Text(
        text,
        style = MetabolText.headline,
        color = Metabol.colors.label,
        modifier = Modifier.padding(start = Spacing.xxs, bottom = Spacing.xs).semantics { heading() },
    )
}

@Composable
private fun ChipRow(items: List<String>, onPick: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        items(items) { text -> SuggestionCapsule(text) { onPick(text) } }
    }
}

/** Campo de texto + botão de enviar redondo, fixos no rodapé. */
@Composable
private fun Composer(input: String, isSubmitting: Boolean, onInputChange: (String) -> Unit, onSubmit: () -> Unit) {
    val c = Metabol.colors
    Row(
        Modifier
            .fillMaxWidth()
            .softShadow(Shape.hero, 16.dp)
            .clip(Shape.hero)
            .background(c.groupedSurface)
            .padding(start = Spacing.card, end = Spacing.xs, top = Spacing.xs, bottom = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = input,
            onValueChange = onInputChange,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = Spacing.xs)
                // Desktop/teclado físico: Enter registra, Shift+Enter quebra a linha.
                .onPreviewKeyEvent { e ->
                    if (e.key == Key.Enter && e.type == KeyEventType.KeyDown && !e.isShiftPressed) {
                        onSubmit(); true
                    } else {
                        false
                    }
                }
                .semantics { contentDescription = "O que você comeu?" },
            textStyle = MetabolText.body.copy(color = c.label),
            cursorBrush = SolidColor(c.accentText),
            maxLines = 4,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSubmit() }),
            decorationBox = { inner ->
                Box {
                    if (input.isEmpty()) {
                        Text("O que você comeu?", style = MetabolText.body, color = c.secondaryLabel)
                    }
                    inner()
                }
            },
        )
        Spacer(Modifier.width(Spacing.xs))
        val enabled = input.isNotBlank() && !isSubmitting
        Box(
            Modifier
                .size(Size.minTouch)
                .clip(CircleShape)
                .background(if (enabled) c.accentText else c.fill)
                .clickable(enabled = enabled, role = Role.Button, onClickLabel = "Registrar refeição", onClick = onSubmit)
                .semantics { contentDescription = if (isSubmitting) "Analisando…" else "Registrar refeição" },
            contentAlignment = Alignment.Center,
        ) {
            if (isSubmitting) {
                Text("…", style = MetabolText.headline, color = c.onAccent)
            } else {
                Icon(TabIcons.Send, contentDescription = null, tint = if (enabled) c.onAccent else c.tertiaryLabel, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun SuggestionCapsule(text: String, onClick: () -> Unit) {
    Box(
        Modifier
            .heightIn(min = Size.minTouch)
            .clip(Shape.capsule)
            .background(Metabol.colors.groupedSurface)
            .border(1.dp, Metabol.colors.separator, Shape.capsule)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.s, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MetabolText.subheadline, color = Metabol.colors.label)
    }
}

@Composable
private fun LivePreview(analysis: MealAnalysis, aiEnabled: Boolean) {
    val c = Metabol.colors
    val m = analysis.metrics
    Column(Modifier.padding(top = Spacing.m)) {
        if (analysis.items.isNotEmpty()) {
            Text("Reconhecido", style = MetabolText.footnote, color = c.secondaryLabel)
            Spacer(Modifier.height(Spacing.xxs))
            analysis.items.forEachIndexed { i, item ->
                if (i > 0) Hairline()
                Row(Modifier.fillMaxWidth().padding(vertical = Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        item.name,
                        style = MetabolText.subheadline,
                        color = c.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "${item.quantityLabel} · ${item.kcal.fmt0()} kcal",
                        style = MetabolText.subheadline.copy(fontFeatureSettings = "tnum"),
                        color = c.secondaryLabel,
                    )
                }
            }
            Spacer(Modifier.height(Spacing.xs))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${m.totalKcal.fmt0()} kcal",
                    style = MetabolText.subheadline.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.SemiBold,
                    color = c.label,
                )
                Spacer(Modifier.width(Spacing.s))
                SummaryItem("CG ${m.glycemicLoad.fmt0()}", m.glycemicLoadLevel.color())
                Spacer(Modifier.width(Spacing.s))
                SummaryItem("Impacto insulínico ${m.insulinImpact.label.lowercase()}", m.insulinImpact.color())
            }
            if (m.isFastingSafe) {
                Spacer(Modifier.height(Spacing.xs))
                Pill("Não quebra o jejum", c.green)
            }
        }
        if (analysis.unrecognized.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.xs))
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    Icons.Outlined.Warning,
                    contentDescription = null,
                    tint = c.orange,
                    modifier = Modifier.size(Size.iconSmall).padding(top = 1.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Não encontrado: ${analysis.unrecognized.joinToString()}" +
                        if (aiEnabled) ". A IA vai analisar ao registrar." else ". Será ignorado.",
                    style = MetabolText.footnote,
                    color = c.secondaryLabel,
                )
            }
        }
    }
}

@Composable
private fun SummaryItem(text: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Dot(color, size = 6.dp)
        Spacer(Modifier.width(4.dp))
        Text(text, style = MetabolText.subheadline, color = Metabol.colors.secondaryLabel, maxLines = 1)
    }
}
