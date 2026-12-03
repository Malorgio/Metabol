package com.metabol.app.ui.dashboard.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.metabol.app.domain.model.Meal
import com.metabol.app.ui.theme.Metabol
import com.metabol.app.ui.theme.MetabolText
import com.metabol.app.ui.theme.Size
import com.metabol.app.ui.theme.Spacing
import com.metabol.app.ui.theme.color

/**
 * Linha do histórico, pensada para ficar dentro de um [Group] com separadores.
 * O ponto colorido indica o impacto insulínico; tocar na linha abre a análise da refeição;
 * a lixeira pede confirmação antes de apagar.
 */
@Composable
fun MealHistoryItem(
    meal: Meal,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val m = meal.metrics
    val clickable = if (onClick != null) Modifier.clickable(onClickLabel = "Ver análise", onClick = onClick) else Modifier
    ListRow(modifier.then(clickable).padding(start = Spacing.rowInset, end = Spacing.xxs)) {
        Dot(m.insulinImpact.color())
        Spacer(Modifier.width(Spacing.s))
        Column(Modifier.weight(1f).padding(vertical = Spacing.s)) {
            Text(
                meal.rawInput.replaceFirstChar { it.uppercase() },
                style = MetabolText.body,
                color = Metabol.colors.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${formatDayTime(meal.timestamp)} · ${m.totalKcal.fmt0()} kcal · CG ${m.glycemicLoad.fmt0()} · " +
                    "impacto ${m.insulinImpact.label.lowercase()}",
                style = MetabolText.footnote,
                color = Metabol.colors.secondaryLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(Size.minTouch)) {
            Icon(
                Icons.Outlined.Delete,
                contentDescription = "Apagar refeição: ${meal.rawInput}",
                tint = Metabol.colors.tertiaryLabel,
                modifier = Modifier.size(Size.icon),
            )
        }
    }
}
