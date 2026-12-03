package com.metabol.app.ui.dashboard.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.metabol.app.domain.model.MealAnalysis
import com.metabol.app.ui.theme.MetabolColors
import com.metabol.app.ui.theme.color

private val examples = listOf(
    "2 pães de queijo e 1 café sem açúcar",
    "arroz com feijão, 1 bife e salada",
    "3 ovos mexidos com 1 fatia de queijo",
    "1 tapioca com queijo coalho",
    "1 scoop de whey com 1 banana",
    "açaí na tigela com granola",
)

/** Campo de texto rápido em linguagem natural + pré-visualização ao vivo. */
@Composable
fun QuickMealInput(
    input: String,
    preview: MealAnalysis?,
    isSubmitting: Boolean,
    aiEnabled: Boolean,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel("DIÁRIO DE REFEIÇÕES")
                Spacer(Modifier.weight(1f))
                Tag(if (aiEnabled) "Base local + IA" else "Base local (offline)", if (aiEnabled) MetabolColors.Secondary else MetabolColors.OnSurfaceMuted)
            }
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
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
                    },
                placeholder = { Text("O que você comeu? Ex.: 2 pães de queijo e 1 café sem açúcar") },
                minLines = 2,
                maxLines = 4,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
            )

            if (input.isBlank()) {
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(examples) { example ->
                        SuggestionChip(
                            onClick = { onInputChange(example) },
                            label = { Text(example, style = MaterialTheme.typography.labelMedium) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }

            AnimatedVisibility(visible = preview != null && input.isNotBlank()) {
                preview?.let { LivePreview(it, aiEnabled) }
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onSubmit,
                enabled = input.isNotBlank() && !isSubmitting,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(horizontal = 16.dp),
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Analisando…")
                } else {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Registrar refeição e iniciar jejum")
                }
            }
        }
    }
}

@Composable
private fun LivePreview(analysis: MealAnalysis, aiEnabled: Boolean) {
    val m = analysis.metrics
    Column(Modifier.padding(top = 14.dp)) {
        if (analysis.items.isNotEmpty()) {
            Text("Reconhecido", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            analysis.items.forEach { item ->
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    Text(
                        "• ${item.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "${item.quantityLabel} · ${item.kcal.fmt0()} kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Tag("${m.totalKcal.fmt0()} kcal", MetabolColors.Primary)
                Tag("CG ${m.glycemicLoad.fmt0()}", m.glycemicLoadLevel.color())
                Tag("Insulina ${m.insulinImpact.label.lowercase()}", m.insulinImpact.color())
                if (m.isFastingSafe) Tag("não quebra jejum", MetabolColors.ImpactLow)
            }
        }
        if (analysis.unrecognized.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = MetabolColors.ImpactModerate,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Não encontrado na base: ${analysis.unrecognized.joinToString()}" +
                        if (aiEnabled) " — será analisado pela IA ao registrar." else " — será ignorado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MetabolColors.ImpactModerate,
                )
            }
        }
    }
}
