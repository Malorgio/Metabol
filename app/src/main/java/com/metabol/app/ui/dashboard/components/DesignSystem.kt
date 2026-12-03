package com.metabol.app.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.metabol.app.ui.theme.Metabol
import com.metabol.app.ui.theme.MetabolText
import com.metabol.app.ui.theme.Shape
import com.metabol.app.ui.theme.Size
import com.metabol.app.ui.theme.Spacing

/*
 * Primitivos visuais do Metabol. Todas as telas são montadas só com estes blocos,
 * no modelo de "lista agrupada" do iOS: cabeçalho → grupo → rodapé.
 */

/**
 * Seção de lista agrupada: título acima, conteúdo em um [Group], nota de rodapé opcional.
 * [trailing] mostra um dado secundário à direita do título (ex.: horário, contagem).
 */
@Composable
fun GroupSection(
    title: String?,
    modifier: Modifier = Modifier,
    trailing: String? = null,
    footer: String? = null,
    contentPadding: Dp = Spacing.m,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        if (title != null) {
            Row(
                Modifier.fillMaxWidth().padding(start = Spacing.xxs, end = Spacing.xxs, bottom = Spacing.xs),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    title,
                    style = MetabolText.title3,
                    color = Metabol.colors.label,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                if (trailing != null) {
                    Text(trailing, style = MetabolText.subheadline, color = Metabol.colors.secondaryLabel)
                }
            }
        }
        Group(contentPadding = contentPadding, content = content)
        if (footer != null) {
            Text(
                footer,
                style = MetabolText.footnote,
                color = Metabol.colors.secondaryLabel,
                modifier = Modifier.padding(start = Spacing.rowInset, end = Spacing.rowInset, top = Spacing.xs),
            )
        }
    }
}

/** Contêiner elevado sobre o fundo da tela. Sem sombra nem borda: a separação vem do tom. */
@Composable
fun Group(
    modifier: Modifier = Modifier,
    contentPadding: Dp = Spacing.m,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(Shape.group)
            .background(Metabol.colors.groupedSurface)
            .padding(contentPadding),
        content = content,
    )
}

/** Separador fino, recuado à esquerda como nas listas do iOS. */
@Composable
fun Hairline(modifier: Modifier = Modifier, startInset: Dp = 0.dp) {
    Box(
        modifier
            .padding(start = startInset)
            .fillMaxWidth()
            .height(Size.hairline)
            .background(Metabol.colors.separator),
    )
}

/** Separador vertical para dividir colunas de métricas. */
@Composable
fun VerticalHairline(modifier: Modifier = Modifier) {
    Box(modifier.width(Size.hairline).fillMaxHeight().background(Metabol.colors.separator))
}

/** Linha de lista com altura mínima de toque e conteúdo alinhado ao centro. */
@Composable
fun ListRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = Size.rowMinHeight).height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = horizontalArrangement,
        content = content,
    )
}

/** Ponto de cor (status, legenda). */
@Composable
fun Dot(color: Color, size: Dp = 8.dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size).clip(CircleShape).background(color))
}

/**
 * Pílula de status com fundo tingido. Use com moderação: no máximo uma por bloco,
 * para estados que precisam ser vistos de relance ("Não quebra o jejum").
 */
@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier
            .clip(Shape.capsule)
            .background(color.copy(alpha = if (Metabol.colors.isDark) 0.18f else 0.14f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        style = MetabolText.footnote,
        fontWeight = FontWeight.SemiBold,
        color = color,
        maxLines = 1,
    )
}

/** Valor com rótulo acima e qualificador colorido abaixo (ex.: "Carga glicêmica / 18,4 / Moderada"). */
@Composable
fun Metric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    qualifier: String? = null,
    qualifierColor: Color = Metabol.colors.secondaryLabel,
) {
    Column(modifier) {
        Text(label, style = MetabolText.footnote, color = Metabol.colors.secondaryLabel, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, style = MetabolText.title2.copy(fontFeatureSettings = "tnum"), color = Metabol.colors.label)
            if (unit != null) {
                Text(
                    " $unit",
                    style = MetabolText.subheadline,
                    color = Metabol.colors.secondaryLabel,
                    modifier = Modifier.padding(bottom = 3.dp),
                )
            }
        }
        if (qualifier != null) {
            Text(qualifier, style = MetabolText.footnote, fontWeight = FontWeight.SemiBold, color = qualifierColor)
        }
    }
}

/** Botão principal, preenchido com a cor de ação. Escurece levemente ao pressionar. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingText: String = text,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val c = Metabol.colors
    Box(
        modifier
            .fillMaxWidth()
            .height(Size.buttonHeight)
            .alpha(if (pressed) 0.75f else 1f)
            .clip(Shape.control)
            .background(if (enabled || loading) c.accent else c.fill)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled && !loading,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = c.onAccent)
                Spacer(Modifier.width(Spacing.xs))
            }
            Text(
                if (loading) loadingText else text,
                style = MetabolText.headline,
                color = if (enabled || loading) c.onAccent else c.tertiaryLabel,
            )
        }
    }
}

/** Nota informativa discreta, dentro de um grupo. */
@Composable
fun InfoNote(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(Shape.small)
            .background(Metabol.colors.fillSecondary)
            .padding(Spacing.s),
    ) {
        Icon(
            Icons.Outlined.Info,
            contentDescription = null,
            tint = Metabol.colors.secondaryLabel,
            modifier = Modifier.size(Size.iconSmall).padding(top = 1.dp),
        )
        Spacer(Modifier.width(Spacing.xs))
        Text(text, style = MetabolText.footnote, color = Metabol.colors.secondaryLabel)
    }
}

/**
 * Alerta modal no padrão iOS: título e mensagem centralizados, ações lado a lado
 * separadas por linhas finas. A ação de cancelar é a padrão (em negrito); a destrutiva fica em vermelho.
 */
@Composable
fun ConfirmAlert(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "Cancelar",
    destructive: Boolean = true,
) {
    val c = Metabol.colors
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .widthIn(min = 270.dp, max = 300.dp)
                .clip(Shape.alert)
                .background(if (c.isDark) Color(0xFF2C2C2E) else Color(0xFFF7F7F7)),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(start = Spacing.m, end = Spacing.m, top = Spacing.l, bottom = Spacing.m),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    title,
                    style = MetabolText.headline,
                    color = c.label,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(Spacing.xxs))
                Text(message, style = MetabolText.footnote, color = c.label, textAlign = TextAlign.Center)
            }
            Hairline()
            Row(Modifier.fillMaxWidth().height(Size.minTouch)) {
                AlertAction(dismissLabel, c.blue, bold = true, onClick = onDismiss, modifier = Modifier.weight(1f))
                VerticalHairline()
                AlertAction(
                    confirmLabel,
                    if (destructive) c.destructive else c.blue,
                    bold = false,
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun AlertAction(text: String, color: Color, bold: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Box(
        modifier.fillMaxHeight().clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MetabolText.body, fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal, color = color)
    }
}
