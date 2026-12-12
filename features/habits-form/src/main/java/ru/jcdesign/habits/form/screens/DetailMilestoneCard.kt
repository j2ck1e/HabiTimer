package ru.jcdesign.habits.form.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.jcdesign.habitimer.ui.components.ChronoMicroLabel
import ru.jcdesign.habitimer.ui.theme.ChronoColors
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habits.common.MilestoneNodeUi
import ru.jcdesign.habits.common.MilestoneProgressUi
import ru.jcdesign.habits.common.MilestoneStatus
import ru.jcdesign.habits.form.R

private const val COMPLETED_BORDER_ALPHA = 0.6f
private const val UPCOMING_DOT_ALPHA = 0.45f

@Composable
internal fun MilestoneCard(milestone: MilestoneProgressUi) {
    val colors = HabiTimerTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ChronoMicroLabel(text = stringResource(R.string.detail_milestones_label))
                Text(
                    text = stringResource(
                        R.string.detail_milestone_target,
                        milestone.targetDays,
                        milestone.percent,
                    ),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.accentText,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                milestone.visibleNodes.forEach { node ->
                    MilestoneNode(node = node)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.detail_milestone_remaining, milestone.remainingDays),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
            )
        }
    }
}

private data class MilestoneVisualStyle(
    val container: Color,
    val border: Color,
    val label: Color,
)

private fun milestoneStyle(status: MilestoneStatus, colors: ChronoColors): MilestoneVisualStyle =
    when (status) {
        MilestoneStatus.COMPLETED -> MilestoneVisualStyle(
            container = colors.successSoft,
            border = colors.success.copy(alpha = COMPLETED_BORDER_ALPHA),
            label = colors.text,
        )

        MilestoneStatus.ACTIVE -> MilestoneVisualStyle(
            container = colors.accentSoft,
            border = colors.accent,
            label = colors.accentText,
        )

        MilestoneStatus.UPCOMING -> MilestoneVisualStyle(
            container = colors.surfaceHigh,
            border = colors.border,
            label = colors.muted,
        )
    }

@Composable
private fun MilestoneNode(node: MilestoneNodeUi) {
    val colors = HabiTimerTheme.colors
    val style = milestoneStyle(status = node.status, colors = colors)
    val isActive = node.status == MilestoneStatus.ACTIVE

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(style.container)
                .border(width = if (isActive) 1.5.dp else 1.dp, color = style.border, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            when (node.status) {
                MilestoneStatus.COMPLETED -> Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = colors.success,
                    modifier = Modifier.size(16.dp),
                )

                MilestoneStatus.ACTIVE -> Box(
                    modifier = Modifier.size(8.dp).clip(CircleShape).background(colors.accent),
                )

                MilestoneStatus.UPCOMING -> Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(colors.muted.copy(alpha = UPCOMING_DOT_ALPHA)),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.detail_milestone_node, node.days),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            ),
            color = style.label,
        )
    }
}
