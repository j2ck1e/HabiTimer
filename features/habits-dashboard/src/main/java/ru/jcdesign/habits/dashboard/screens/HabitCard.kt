package ru.jcdesign.habits.dashboard.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import ru.jcdesign.habits.common.HabitUi
import ru.jcdesign.habits.common.ElapsedTimeUi
import ru.jcdesign.habits.common.elapsedTime
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import kotlinx.coroutines.delay
import ru.jcdesign.habits.dashboard.R

private const val PREVIEW_OFFSET_MILLIS = 5 * 24 * 60 * 60 * 1000L
private const val ELAPSED_UPDATE_INTERVAL_MILLIS = 60_000L

@Preview(name = "Light Theme")
@Composable
fun HabitCardPreview() {
    HabiTimerTheme(darkTheme = false) {
        HabitCard(
            habit = HabitUi(
                id = 1,
                title = "Зарядка",
                description = "Каждое утро",
                startTimeMillis = System.currentTimeMillis() - PREVIEW_OFFSET_MILLIS,
            ),
            onClick = {}
        )
    }
}

@Preview(name = "Dark Theme")
@Composable
fun HabitCardDarkPreview() {
    HabiTimerTheme(darkTheme = true) {
        HabitCard(
            habit = HabitUi(
                id = 1,
                title = "Зарядка",
                description = "Каждое утро",
                startTimeMillis = System.currentTimeMillis() - PREVIEW_OFFSET_MILLIS,
            ),
            onClick = {}
        )
    }
}

@Composable
internal fun HabitCard(
    habit: HabitUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(habit.startTimeMillis) {
        while (true) {
            delay(ELAPSED_UPDATE_INTERVAL_MILLIS)
            now = System.currentTimeMillis()
        }
    }
    val elapsed = remember(habit.startTimeMillis, now) { habit.elapsedTime(now) }
    val badge = elapsedBadge(elapsed)
    val colors = resolveHabitCardColors()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.container),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ElapsedBadge(
                value = badge.value,
                unit = badge.unit,
                bgColor = colors.badgeBg,
                textColor = colors.badgeText
            )
            Spacer(modifier = Modifier.width(16.dp))
            HabitInfo(
                title = habit.title,
                description = habit.description,
                titleColor = colors.title,
                descColor = colors.desc,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private data class HabitCardColors(
    val container: Color,
    val title: Color,
    val desc: Color,
    val badgeBg: Color,
    val badgeText: Color,
)

@Composable
private fun resolveHabitCardColors(): HabitCardColors {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return HabitCardColors(
        container = if (isDark) MaterialTheme.colorScheme.background else Color.White,
        title = if (isDark) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.primary,
        desc = if (isDark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
        badgeBg = MaterialTheme.colorScheme.primary,
        badgeText = if (isDark) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onPrimary,
    )
}

private data class ElapsedBadgeData(
    val value: Int,
    val unit: String,
)

@Composable
private fun elapsedBadge(elapsed: ElapsedTimeUi): ElapsedBadgeData = when {
    elapsed.years > 0 -> ElapsedBadgeData(
        elapsed.years,
        pluralStringResource(R.plurals.dashboard_elapsed_years, elapsed.years),
    )
    elapsed.months > 0 -> ElapsedBadgeData(
        elapsed.months,
        pluralStringResource(R.plurals.dashboard_elapsed_months, elapsed.months),
    )
    elapsed.days > 0 -> ElapsedBadgeData(
        elapsed.days,
        pluralStringResource(R.plurals.dashboard_elapsed_days, elapsed.days),
    )
    elapsed.hours > 0 -> ElapsedBadgeData(
        elapsed.hours,
        pluralStringResource(R.plurals.dashboard_elapsed_hours, elapsed.hours),
    )
    else -> ElapsedBadgeData(
        elapsed.minutes,
        pluralStringResource(R.plurals.dashboard_elapsed_minutes, elapsed.minutes),
    )
}

@Composable
private fun ElapsedBadge(
    value: Int,
    unit: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = if (value >= 100) 15.sp else 18.sp,
                    lineHeight = if (value >= 100) 18.sp else 22.sp
                ),
                color = textColor,
                maxLines = 1
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = textColor.copy(alpha = 0.75f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HabitInfo(
    title: String,
    description: String,
    titleColor: Color,
    descColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (description.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = habitDescription(description),
                style = MaterialTheme.typography.bodyMedium,
                color = descColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun habitDescription(description: String): String = description
