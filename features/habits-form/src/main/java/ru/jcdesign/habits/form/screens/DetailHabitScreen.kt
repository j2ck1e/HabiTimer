package ru.jcdesign.habits.form.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay
import ru.jcdesign.habits.common.ElapsedTimeUi
import ru.jcdesign.habits.common.HabitUi
import ru.jcdesign.habits.common.elapsedTime
import ru.jcdesign.habits.form.DetailEvent
import ru.jcdesign.habits.form.DetailViewModel
import ru.jcdesign.habits.form.R
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import java.util.Locale

private const val TICK_MILLIS = 1_000L

private const val CLOCK_ANCHOR = "88:88:88"

@Preview
@Composable
private fun DetailHabitScreenPreview() {
    HabiTimerTheme {
        DetailHabitContent(
            habit = HabitUi(
                id = 1L,
                title = "Зарядка",
                description = "Каждое утро",
                startTimeMillis = System.currentTimeMillis() - 5 * 24 * 60 * 60 * 1000L,
            ),
            onEditButtonClick = {},
            onRemoveClick = {},
        )
    }
}

@Composable
fun DetailHabitScreen(
    habitId: Long,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel(),
    onEditButtonClick: () -> Unit = {},
    onRemoved: () -> Unit = {},
) {
    val habit by viewModel.habit.collectAsState()

    LaunchedEffect(habitId) {
        viewModel.load(habitId)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is DetailEvent.HabitRemoved) {
                onRemoved()
            }
        }
    }

    DetailHabitContent(
        habit = habit,
        modifier = modifier,
        onEditButtonClick = onEditButtonClick,
        onRemoveClick = viewModel::removeHabit,
    )
}

@Composable
private fun DetailHabitContent(
    habit: HabitUi?,
    modifier: Modifier = Modifier,
    onEditButtonClick: () -> Unit = {},
    onRemoveClick: () -> Unit = {},
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(TICK_MILLIS)
            now = System.currentTimeMillis()
        }
    }

    if (habit == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Box(modifier = modifier.fillMaxSize()) {
        DetailBody(
            habit = habit,
            elapsed = habit.elapsedTime(now),
            onEditClick = onEditButtonClick,
        )
        DeleteButton(
            onClick = { showDeleteConfirm = true },
            modifier = Modifier.align(Alignment.TopEnd),
        )
    }

    if (showDeleteConfirm) {
        DeleteConfirmDialog(
            habitTitle = habit.title,
            onConfirm = {
                showDeleteConfirm = false
                onRemoveClick()
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
}

@Composable
private fun DetailBody(
    habit: HabitUi,
    elapsed: ElapsedTimeUi,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HabitHeader(
            title = habit.title,
            description = habit.description,
        )

        Spacer(modifier = Modifier.weight(1f))

        ElapsedView(
            periodText = elapsedPeriodText(elapsed),
            timeText = elapsedClockText(elapsed),
        )

        Spacer(modifier = Modifier.weight(1f))

        OutlinedButton(onClick = onEditClick) {
            Text(text = stringResource(R.string.detail_edit))
        }
    }
}

@Composable
private fun DeleteButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.padding(top = 16.dp, end = 8.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.Delete,
            contentDescription = stringResource(R.string.detail_delete),
            tint = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun HabitHeader(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
        maxLines = 1,
        softWrap = false,
        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
    )
    if (description.isNotBlank()) {
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = modifier.fillMaxWidth(),
            maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ElapsedView(
    periodText: String,
    timeText: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (periodText.isNotEmpty()) {
            Text(
                text = periodText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = CLOCK_ANCHOR,
                style = MaterialTheme.typography.titleLarge,
                color = Color.Transparent,
            )
            Text(
                text = timeText,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun elapsedPeriodText(elapsed: ElapsedTimeUi): String = buildList {
    if (elapsed.years > 0) add(stringResource(R.string.detail_years_format, elapsed.years))
    if (elapsed.months > 0) add(stringResource(R.string.detail_months_format, elapsed.months))
    if (elapsed.days > 0) add(stringResource(R.string.detail_days_format, elapsed.days))
}.joinToString(separator = " ")

private fun elapsedClockText(elapsed: ElapsedTimeUi): String =
    String.format(Locale.ROOT, "%02d:%02d:%02d", elapsed.hours, elapsed.minutes, elapsed.seconds)

@Composable
private fun DeleteConfirmDialog(
    habitTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.detail_delete_title)) },
        text = { Text(stringResource(R.string.detail_delete_message, habitTitle)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.detail_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}
