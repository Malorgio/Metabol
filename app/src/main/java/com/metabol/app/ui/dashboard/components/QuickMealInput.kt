package com.metabol.app.ui.dashboard.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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

/** Seção "Registrar refeição": texto livre, sugestões, pré-visualização ao vivo e ação principal. */
@Composable
fun QuickMealInput(
    input: String,
    preview: MealAnalysis?,
    isSubmitting: Boolean,
    aiEnabled: Boolean,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = "Registrar refeição",
) {
    val c = Metabol.colors
    GroupSection(
        title = title,
        footer = "O jejum começa automaticamente ao registrar. " +
            if (aiEnabled) "Análise pela base local, com IA para itens desconhecidos." else "Análise pela base local, sem internet.",
        modifier = modifier,
    ) {
        BasicTextField(
            value = input,
            onValueChange = onInputChange,
            modifier = Modifier
                .fillMaxWidth()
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
            cursorBrush = SolidColor(c.accent),
            minLines = 2,
            maxLines = 5,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            decorationBox = { inner ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(Shape.control)
                        .background(c.fillSecondary)
                        .padding(horizontal = Spacing.s, vertical = Spacing.s),
                ) {
                    if (input.isEmpty()) {
                        Text("Ex.: 2 ovos mexidos e 1 pão francês", style = MetabolText.body, color = c.tertiaryLabel)
                    }
                    inner()
                }
            },
        )

        if (input.isBlank()) {
            Spacer(Modifier.height(Spacing.s))
            Text("Sugestões", style = MetabolText.footnote, color = c.secondaryLabel)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                items(examples) { example -> SuggestionCapsule(example) { onInputChange(example) } }
            }
        }

        AnimatedVisibility(visible = preview != null && input.isNotBlank()) {
            preview?.let { LivePreview(it, aiEnabled) }
        }

        Spacer(Modifier.height(Spacing.m))
        PrimaryButton(
            text = "Registrar refeição",
            loadingText = "Analisando…",
            onClick = onSubmit,
            enabled = input.isNotBlank(),
            loading = isSubmitting,
        )
    }
}

@Composable
private fun SuggestionCapsule(text: String, onClick: () -> Unit) {
    Box(
        Modifier
            .heightIn(min = 32.dp)
            .clip(Shape.capsule)
            .background(Metabol.colors.fillSecondary)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.s, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MetabolText.footnote, color = Metabol.colors.label)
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
