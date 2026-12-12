package ru.jcdesign.habits.form.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.jcdesign.habitimer.ui.components.ChronoMicroLabel
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habits.form.R
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs

private const val RECENT_PRESET_THRESHOLD_MS = 120_000L

@Composable
internal fun StartDateTimeSection(
    startTimeMillis: Long,
    onChange: (Long) -> Unit,
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ChronoMicroLabel(text = stringResource(R.string.form_start_point_label))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DateTimeTile(
                label = stringResource(R.string.form_date_label),
                value = startTimeMillis.formatStartDate(),
                iconRes = R.drawable.ic_calendar,
                onClick = { showDatePicker = true },
                modifier = Modifier.weight(1f),
            )
            DateTimeTile(
                label = stringResource(R.string.form_time_label),
                value = startTimeMillis.formatStartTime(),
                iconRes = R.drawable.ic_clock,
                onClick = { showTimePicker = true },
                modifier = Modifier.weight(1f),
            )
        }
        QuickTimePresetsRow(startTimeMillis = startTimeMillis, onSelect = onChange)
    }

    if (showDatePicker) {
        StartDatePickerDialog(
            initialMillis = startTimeMillis,
            onDismiss = { showDatePicker = false },
            onConfirm = { date ->
                onChange(mergeDate(startTimeMillis, date))
                showDatePicker = false
            },
        )
    }
    if (showTimePicker) {
        StartTimePickerDialog(
            initialMillis = startTimeMillis,
            onDismiss = { showTimePicker = false },
            onConfirm = { time ->
                onChange(mergeTime(startTimeMillis, time))
                showTimePicker = false
            },
        )
    }
}

@Composable
private fun DateTimeTile(
    label: String,
    value: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = HabiTimerTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = label,
                tint = colors.accent,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                    maxLines = 1,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.text,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickTimePresetsRow(
    startTimeMillis: Long,
    onSelect: (Long) -> Unit,
) {
    val colors = HabiTimerTheme.colors
    val zone = ZoneId.systemDefault()
    val now = System.currentTimeMillis()
    val todayMidnight = LocalDate.now(zone).atStartOfDay(zone).toInstant().toEpochMilli()
    val yesterdayMidnight = LocalDate.now(zone).minusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()

    val presets = listOf(
        Triple(
            stringResource(R.string.form_preset_now),
            abs(now - startTimeMillis) <= RECENT_PRESET_THRESHOLD_MS,
            { onSelect(System.currentTimeMillis()) },
        ),
        Triple(
            stringResource(R.string.form_preset_today),
            startTimeMillis == todayMidnight,
            { onSelect(todayMidnight) },
        ),
        Triple(
            stringResource(R.string.form_preset_yesterday),
            startTimeMillis == yesterdayMidnight,
            { onSelect(yesterdayMidnight) },
        ),
    )

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        presets.forEach { (label, selected, action) ->
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .background(if (selected) colors.accentSoft else colors.surface)
                    .border(
                        width = 1.dp,
                        color = if (selected) colors.accent else colors.border,
                        shape = CircleShape,
                    )
                    .clickable(role = Role.Button, onClick = action)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (selected) colors.accentText else colors.muted,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}
