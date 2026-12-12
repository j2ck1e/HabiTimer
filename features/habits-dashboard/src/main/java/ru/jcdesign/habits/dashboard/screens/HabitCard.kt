package ru.jcdesign.habits.dashboard.screens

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.jcdesign.habitimer.ui.components.ChronoBadgePill
import ru.jcdesign.habitimer.ui.components.ChronoHabitCard
import ru.jcdesign.habitimer.ui.components.ChronoHabitCardModel
import ru.jcdesign.habitimer.ui.components.ChronoHeroDial
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habits.common.ElapsedTimeUi
import ru.jcdesign.habits.common.HabitUi
import ru.jcdesign.habits.common.elapsedDays
import ru.jcdesign.habits.common.elapsedTime
import ru.jcdesign.habits.common.milestoneProgress
import ru.jcdesign.habits.dashboard.R
import java.util.Locale

private const val PREVIEW_OFFSET_MILLIS = 42L * 24 * 60 * 60 * 1000L
private const val HERO_CARD_CORNER_DP = 24

@Preview(name = "Light Theme")
@Preview(name = "Dark Theme", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HeroHabitCardPreview() {
    val now = System.currentTimeMillis()
    HabiTimerTheme {
        HeroHabitCard(
            habit = HabitUi(
                id = 1,
                title = "Без кофеина",
                description = "Только травяной чай и чистая вода",
                startTimeMillis = now - PREVIEW_OFFSET_MILLIS,
            ),
            nowMillis = now,
            onClick = {},
        )
    }
}

@Preview(name = "Light Theme")
@Preview(name = "Dark Theme", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HabitCardPreview() {
    val now = System.currentTimeMillis()
    HabiTimerTheme {
        HabitCard(
            habit = HabitUi(
                id = 2,
                title = "Утренняя пробежка",
                description = "5 км в парке",
                startTimeMillis = now - PREVIEW_OFFSET_MILLIS,
            ),
            nowMillis = now,
            onClick = {},
        )
    }
}

@Composable
internal fun HeroHabitCard(
    habit: HabitUi,
    nowMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
) {
    val colors = HabiTimerTheme.colors
    val elapsed = remember(habit.startTimeMillis, nowMillis) { habit.elapsedTime(nowMillis) }
    val milestone = remember(habit.startTimeMillis, nowMillis) { habit.milestoneProgress(nowMillis) }
    val totalDays = remember(habit.startTimeMillis, nowMillis) { habit.elapsedDays(nowMillis).toInt() }
    val dialBadge = heroDialBadge(totalDays = totalDays, elapsed = elapsed)
    val clockText = remember(elapsed) {
        String.format(Locale.ROOT, "%02d:%02d:%02d", elapsed.hours, elapsed.minutes, elapsed.seconds)
    }

    val milestoneText = stringResource(
        R.string.dashboard_milestone_to_goal,
        milestone.targetDays,
        milestone.percent,
    )

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(HERO_CARD_CORNER_DP.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) colors.accent else colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeroHabitDetails(
                    title = habit.title,
                    clockText = clockText,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(12.dp))
                ChronoHeroDial(
                    progress = milestone.progress,
                    primaryValue = dialBadge.value.toString(),
                    unitLabel = dialBadge.unit,
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = colors.border,
            )
            Text(
                text = milestoneText,
                style = MaterialTheme.typography.labelMedium,
                color = colors.accentText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HeroHabitDetails(
    title: String,
    clockText: String,
    modifier: Modifier = Modifier,
) {
    val colors = HabiTimerTheme.colors
    Column(modifier = modifier) {
        ChronoBadgePill(text = stringResource(R.string.dashboard_leader_badge).uppercase())
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = colors.text,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = clockText,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = colors.accentText,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
internal fun HabitCard(
    habit: HabitUi,
    nowMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
) {
    val elapsed = remember(habit.startTimeMillis, nowMillis) { habit.elapsedTime(nowMillis) }
    val milestone = remember(habit.startTimeMillis, nowMillis) { habit.milestoneProgress(nowMillis) }
    val totalDays = remember(habit.startTimeMillis, nowMillis) { habit.elapsedDays(nowMillis).toInt() }
    val compactCenter = compactDialText(totalDays = totalDays, elapsed = elapsed)

    ChronoHabitCard(
        model = ChronoHabitCardModel(
            title = habit.title,
            description = habit.description,
            milestoneText = stringResource(
                R.string.dashboard_milestone_short,
                milestone.targetDays,
                milestone.percent,
            ),
            dialProgress = milestone.progress,
            dialCenterText = compactCenter,
            isSelected = isSelected,
        ),
        modifier = modifier,
        onClick = onClick,
    )
}

private data class DialBadgeData(
    val value: Int,
    val unit: String,
)

@Composable
private fun heroDialBadge(
    totalDays: Int,
    elapsed: ElapsedTimeUi,
): DialBadgeData = when {
    totalDays > 0 -> DialBadgeData(
        value = totalDays,
        unit = pluralStringResource(R.plurals.dashboard_elapsed_days, totalDays),
    )
    elapsed.hours > 0 -> DialBadgeData(
        value = elapsed.hours,
        unit = pluralStringResource(R.plurals.dashboard_elapsed_hours, elapsed.hours),
    )
    else -> DialBadgeData(
        value = elapsed.minutes,
        unit = pluralStringResource(R.plurals.dashboard_elapsed_minutes, elapsed.minutes),
    )
}

@Composable
private fun compactDialText(
    totalDays: Int,
    elapsed: ElapsedTimeUi,
): String = when {
    totalDays > 0 -> stringResource(R.string.dashboard_unit_day_short, totalDays)
    elapsed.hours > 0 -> stringResource(R.string.dashboard_unit_hour_short, elapsed.hours)
    else -> stringResource(R.string.dashboard_unit_minute_short, elapsed.minutes)
}
