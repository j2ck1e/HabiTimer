package ru.jcdesign.habitimer.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme

private const val HABIT_CARD_CORNER_DP = 20

data class ChronoHabitCardModel(
    val title: String,
    val description: String,
    val milestoneText: String,
    val dialProgress: Float,
    val dialCenterText: String,
    val isTitlePlaceholder: Boolean = false,
    val isSelected: Boolean = false,
)

@Composable
fun ChronoHabitCard(
    model: ChronoHabitCardModel,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = HabiTimerTheme.colors
    val shape = RoundedCornerShape(HABIT_CARD_CORNER_DP.dp)
    val cardColors = CardDefaults.cardColors(containerColor = colors.surface)
    val border = BorderStroke(
        width = if (model.isSelected) 1.5.dp else 1.dp,
        color = if (model.isSelected) colors.accent else colors.border,
    )
    val elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 1.dp)

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            colors = cardColors,
            border = border,
            elevation = elevation,
        ) {
            ChronoHabitCardContent(model = model)
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            colors = cardColors,
            border = border,
            elevation = elevation,
        ) {
            ChronoHabitCardContent(model = model)
        }
    }
}

@Composable
private fun ChronoHabitCardContent(model: ChronoHabitCardModel) {
    val colors = HabiTimerTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChronoMiniDial(
            progress = model.dialProgress,
            centerText = model.dialCenterText,
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = model.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (model.isTitlePlaceholder) colors.muted else colors.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (model.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = model.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = model.milestoneText,
                style = MaterialTheme.typography.labelMedium,
                color = colors.accentText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "›",
            style = MaterialTheme.typography.titleLarge,
            color = colors.accent,
        )
    }
}
