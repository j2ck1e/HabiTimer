package ru.jcdesign.habits.form.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import ru.jcdesign.habitimer.ui.components.ChronoActionButton
import ru.jcdesign.habitimer.ui.components.ChronoBadgePill
import ru.jcdesign.habitimer.ui.components.ChronoCircleIconButton
import ru.jcdesign.habitimer.ui.components.ChronoDetailDial
import ru.jcdesign.habitimer.ui.components.ChronoMicroLabel
import ru.jcdesign.habitimer.ui.components.ChronoTopBar
import ru.jcdesign.habitimer.ui.preview.FormFactorPreviews
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habits.common.ElapsedTimeUi
import ru.jcdesign.habits.common.HabitUi
import ru.jcdesign.habits.common.MilestoneProgressUi
import ru.jcdesign.habits.common.elapsedDays
import ru.jcdesign.habits.common.elapsedTime
import ru.jcdesign.habits.common.milestoneProgress
import ru.jcdesign.habits.form.DetailEvent
import ru.jcdesign.habits.form.DetailUiState
import ru.jcdesign.habits.form.DetailViewModel
import ru.jcdesign.habits.form.R
import java.util.Locale

private const val TICK_MILLIS = 1_000L
private const val PREVIEW_OFFSET_MILLIS = 42L * 24 * 60 * 60 * 1000L
private const val DANGER_BORDER_ALPHA = 0.35f
private const val TWO_PANE_WIDTH_DP = 700
private const val COMPACT_LANDSCAPE_WIDTH_DP = 600
private const val COMPACT_LANDSCAPE_HEIGHT_DP = 560
private const val ULTRA_COMPACT_HEIGHT_DP = 440
private const val MAX_SINGLE_PANE_WIDTH_DP = 580
private const val MAX_TWO_PANE_WIDTH_DP = 960
private const val MAX_ACTION_WIDTH_DP = 480
private const val DIAL_SIZE_DEFAULT_DP = 248
private const val DIAL_SIZE_COMPACT_DP = 192
private const val DIAL_PANE_WEIGHT = 0.46f
private const val INFO_PANE_WEIGHT = 0.54f

data class DetailScreenActions(
    val onBackClick: () -> Unit = {},
    val onEditClick: () -> Unit = {},
    val onRemoved: () -> Unit = {},
    val showBackButton: Boolean = true,
)

@FormFactorPreviews
@Composable
private fun DetailHabitScreenPreview() {
    HabiTimerTheme {
        DetailHabitContent(
            state = DetailUiState.Content(
                HabitUi(
                    id = 1L,
                    title = "Без кофеина",
                    description = "Только травяной чай и чистая вода",
                    startTimeMillis = System.currentTimeMillis() - PREVIEW_OFFSET_MILLIS,
                ),
            ),
            actions = DetailScreenActions(),
            onRemoveClick = {},
        )
    }
}

@Composable
fun DetailHabitScreen(
    habitId: Long,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel(),
    actions: DetailScreenActions = DetailScreenActions(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(habitId) {
        viewModel.load(habitId)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is DetailEvent.HabitRemoved) {
                actions.onRemoved()
            }
        }
    }

    DetailHabitContent(
        state = state,
        actions = actions,
        onRemoveClick = viewModel::removeHabit,
        modifier = modifier,
    )
}

@Composable
private fun DetailHabitContent(
    state: DetailUiState,
    actions: DetailScreenActions,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = HabiTimerTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        when (state) {
            DetailUiState.Loading -> CircularProgressIndicator(
                color = colors.accent,
                modifier = Modifier.align(Alignment.Center),
            )

            DetailUiState.NotFound -> Text(
                text = stringResource(R.string.detail_not_found),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
            )

            is DetailUiState.Content -> DetailHabitLoadedContent(
                habit = state.habit,
                actions = actions,
                onRemoveClick = onRemoveClick,
            )
        }
    }
}

@Composable
private fun DetailHabitLoadedContent(
    habit: HabitUi,
    actions: DetailScreenActions,
    onRemoveClick: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                now = System.currentTimeMillis()
                delay(TICK_MILLIS)
            }
        }
    }

    DetailLoadedScaffold(
        habit = habit,
        nowMillis = now,
        actions = actions,
        onDeleteClick = { showDeleteConfirm = true },
    )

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
private fun DetailLoadedScaffold(
    habit: HabitUi,
    nowMillis: Long,
    actions: DetailScreenActions,
    onDeleteClick: () -> Unit,
) {
    val elapsed = remember(habit.startTimeMillis, nowMillis) { habit.elapsedTime(nowMillis) }
    val milestone = remember(habit.startTimeMillis, nowMillis) { habit.milestoneProgress(nowMillis) }
    val totalDays = remember(habit.startTimeMillis, nowMillis) { habit.elapsedDays(nowMillis).toInt() }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isCompactHeight = maxHeight < ULTRA_COMPACT_HEIGHT_DP.dp
        val useTwoPane = maxWidth >= TWO_PANE_WIDTH_DP.dp ||
            (maxWidth >= COMPACT_LANDSCAPE_WIDTH_DP.dp && maxHeight < COMPACT_LANDSCAPE_HEIGHT_DP.dp)
        val dialSize = if (isCompactHeight) DIAL_SIZE_COMPACT_DP.dp else DIAL_SIZE_DEFAULT_DP.dp
        val verticalPadding = if (isCompactHeight) 8.dp else 16.dp
        val containerMaxWidth = if (useTwoPane) MAX_TWO_PANE_WIDTH_DP.dp else MAX_SINGLE_PANE_WIDTH_DP.dp

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = verticalPadding)
                .widthIn(max = containerMaxWidth)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DetailTopBar(
                showBackButton = actions.showBackButton,
                onBackClick = actions.onBackClick,
                onDeleteClick = onDeleteClick,
            )
            if (useTwoPane) {
                DetailTwoPaneBody(
                    habit = habit,
                    totalDays = totalDays,
                    elapsed = elapsed,
                    milestone = milestone,
                    dialSize = dialSize,
                    onEditClick = actions.onEditClick,
                    modifier = Modifier.weight(1f),
                )
            } else {
                DetailSinglePaneBody(
                    habit = habit,
                    totalDays = totalDays,
                    elapsed = elapsed,
                    milestone = milestone,
                    dialSize = dialSize,
                    onEditClick = actions.onEditClick,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DetailSinglePaneBody(
    habit: HabitUi,
    totalDays: Int,
    elapsed: ElapsedTimeUi,
    milestone: MilestoneProgressUi,
    dialSize: Dp,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DetailHabitHeader(title = habit.title, description = habit.description)
            Spacer(modifier = Modifier.height(24.dp))
            DetailDialReadout(
                totalDays = totalDays,
                elapsed = elapsed,
                milestone = milestone,
                startTimeMillis = habit.startTimeMillis,
                dialSize = dialSize,
            )
            Spacer(modifier = Modifier.height(24.dp))
            MilestoneCard(milestone = milestone)
        }
        val colors = HabiTimerTheme.colors
        ChronoActionButton(
            text = stringResource(R.string.detail_edit),
            onClick = onEditClick,
            modifier = Modifier.widthIn(max = MAX_ACTION_WIDTH_DP.dp).fillMaxWidth(),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    tint = colors.actionIcon,
                    modifier = Modifier.size(18.dp),
                )
            },
        )
    }
}

@Composable
private fun DetailTwoPaneBody(
    habit: HabitUi,
    totalDays: Int,
    elapsed: ElapsedTimeUi,
    milestone: MilestoneProgressUi,
    dialSize: Dp,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = HabiTimerTheme.colors
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.weight(DIAL_PANE_WEIGHT).fillMaxHeight().verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center,
        ) {
            DetailDialReadout(
                totalDays = totalDays,
                elapsed = elapsed,
                milestone = milestone,
                startTimeMillis = habit.startTimeMillis,
                dialSize = dialSize,
            )
        }
        Column(
            modifier = Modifier.weight(INFO_PANE_WEIGHT).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DetailHabitHeader(title = habit.title, description = habit.description)
                MilestoneCard(milestone = milestone)
            }
            Spacer(modifier = Modifier.height(12.dp))
            ChronoActionButton(
                text = stringResource(R.string.detail_edit),
                onClick = onEditClick,
                modifier = Modifier.widthIn(max = MAX_ACTION_WIDTH_DP.dp).fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = colors.actionIcon,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
        }
    }
}

@Composable
private fun DetailTopBar(
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val colors = HabiTimerTheme.colors
    ChronoTopBar(
        leadingAction = if (showBackButton) {
            {
                ChronoCircleIconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.nav_back),
                        tint = colors.text,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        } else {
            null
        },
        trailingAction = {
            ChronoCircleIconButton(
                onClick = onDeleteClick,
                borderColor = colors.danger.copy(alpha = DANGER_BORDER_ALPHA),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.detail_delete),
                    tint = colors.danger,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
    ) {
        ChronoMicroLabel(
            text = stringResource(R.string.detail_chrono_label),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DetailHabitHeader(
    title: String,
    description: String,
) {
    val colors = HabiTimerTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.text,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        if (description.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun DetailDialReadout(
    totalDays: Int,
    elapsed: ElapsedTimeUi,
    milestone: MilestoneProgressUi,
    startTimeMillis: Long,
    dialSize: Dp,
) {
    val colors = HabiTimerTheme.colors
    val (primaryValue, primaryUnit) = when {
        totalDays > 0 -> totalDays to pluralStringResource(R.plurals.detail_days_unit, totalDays)
        elapsed.hours > 0 -> elapsed.hours to pluralStringResource(R.plurals.detail_hours_unit, elapsed.hours)
        else -> elapsed.minutes to pluralStringResource(R.plurals.detail_minutes_unit, elapsed.minutes)
    }
    val clockText = remember(elapsed) {
        String.format(Locale.ROOT, "%02d:%02d:%02d", elapsed.hours, elapsed.minutes, elapsed.seconds)
    }
    val isCompactDial = dialSize <= DIAL_SIZE_COMPACT_DP.dp
    val typography = MaterialTheme.typography
    val valueStyle = if (isCompactDial) typography.displaySmall else typography.displayMedium
    val startedAtText = stringResource(
        R.string.detail_started_at,
        startTimeMillis.formatStartDate(),
        startTimeMillis.formatStartTime(),
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ChronoDetailDial(progress = milestone.progress, size = dialSize) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ChronoMicroLabel(text = stringResource(R.string.detail_streak_label), color = colors.accentText)
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(text = primaryValue.toString(), style = valueStyle, color = colors.text, maxLines = 1)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = primaryUnit,
                        style = typography.titleMedium,
                        color = colors.muted,
                        maxLines = 1,
                        modifier = Modifier.padding(bottom = if (isCompactDial) 4.dp else 8.dp),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                ChronoBadgePill(text = clockText)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = startedAtText,
            style = typography.bodySmall,
            color = colors.muted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DeleteConfirmDialog(
    habitTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = HabiTimerTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.text,
        textContentColor = colors.muted,
        title = { Text(stringResource(R.string.detail_delete_title)) },
        text = { Text(stringResource(R.string.detail_delete_message, habitTitle)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.detail_delete), color = colors.danger)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.dialog_cancel), color = colors.text)
            }
        },
    )
}
