package ru.jcdesign.habits.form.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.jcdesign.habitimer.ui.components.ChronoActionButton
import ru.jcdesign.habitimer.ui.components.ChronoCircleIconButton
import ru.jcdesign.habitimer.ui.components.ChronoHabitCard
import ru.jcdesign.habitimer.ui.components.ChronoHabitCardModel
import ru.jcdesign.habitimer.ui.components.ChronoMicroLabel
import ru.jcdesign.habitimer.ui.components.ChronoTopBar
import ru.jcdesign.habitimer.ui.preview.FormFactorPreviews
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habits.common.HabitUi
import ru.jcdesign.habits.common.elapsedDays
import ru.jcdesign.habits.common.elapsedTime
import ru.jcdesign.habits.common.milestoneProgress
import ru.jcdesign.habits.form.HabitFormUi
import ru.jcdesign.habits.form.HabitFormViewModel
import ru.jcdesign.habits.form.R

private const val PLACEHOLDER_ALPHA = 0.6f
private const val TWO_PANE_WIDTH_DP = 720
private const val COMPACT_LANDSCAPE_WIDTH_DP = 600
private const val COMPACT_LANDSCAPE_HEIGHT_DP = 560
private const val MAX_SINGLE_PANE_WIDTH_DP = 560
private const val MAX_TWO_PANE_WIDTH_DP = 980
private const val MAX_TEXT_FIELD_WIDTH_DP = 488
private const val PREVIEW_PANE_WEIGHT = 0.42f
private const val INPUT_PANE_WEIGHT = 0.58f

private data class HabitFormCallbacks(
    val onBackClick: () -> Unit = {},
    val onTitleChange: (String) -> Unit = {},
    val onDescriptionChange: (String) -> Unit = {},
    val onStartDateChange: (Long) -> Unit = {},
    val onSave: () -> Unit = {},
)

@FormFactorPreviews
@Composable
private fun HabitFormScreenPreview() {
    HabiTimerTheme {
        HabitFormContent(
            form = HabitFormUi(
                title = "Чтение перед сном",
                description = "30 минут бумажной книги без телефона",
                startTimeMillis = System.currentTimeMillis(),
                isEditMode = false,
                isSaved = false,
            ),
            callbacks = HabitFormCallbacks(),
        )
    }
}

@Composable
fun HabitFormScreen(
    habitId: Long = 0L,
    modifier: Modifier = Modifier,
    viewModel: HabitFormViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onSaved: () -> Unit = {},
) {
    val form by viewModel.form.collectAsStateWithLifecycle()

    LaunchedEffect(habitId) {
        if (habitId > 0L) {
            viewModel.getHabitById(habitId)
        }
    }

    LaunchedEffect(form.isSaved) {
        if (form.isSaved) {
            onSaved()
        }
    }

    HabitFormContent(
        form = form,
        callbacks = HabitFormCallbacks(
            onBackClick = onBackClick,
            onTitleChange = viewModel::onTitleChange,
            onDescriptionChange = viewModel::onDescriptionChange,
            onStartDateChange = viewModel::onStartDateChange,
            onSave = viewModel::saveHabit,
        ),
        modifier = modifier,
    )
}

@Composable
private fun HabitFormContent(
    form: HabitFormUi,
    callbacks: HabitFormCallbacks,
    modifier: Modifier = Modifier,
) {
    val colors = HabiTimerTheme.colors
    val nowMillis = System.currentTimeMillis()
    val actionText = if (form.isEditMode) {
        stringResource(R.string.form_save)
    } else {
        stringResource(R.string.form_start_action)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        val useTwoPane = maxWidth >= TWO_PANE_WIDTH_DP.dp ||
            (maxWidth >= COMPACT_LANDSCAPE_WIDTH_DP.dp && maxHeight < COMPACT_LANDSCAPE_HEIGHT_DP.dp)
        val containerMaxWidth = if (useTwoPane) MAX_TWO_PANE_WIDTH_DP.dp else MAX_SINGLE_PANE_WIDTH_DP.dp

        Column(
            modifier = Modifier
                .widthIn(max = containerMaxWidth)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FormTopBar(isEditMode = form.isEditMode, onBackClick = callbacks.onBackClick)
            Spacer(modifier = Modifier.height(16.dp))
            if (useTwoPane) {
                HabitFormTwoPane(
                    form = form,
                    nowMillis = nowMillis,
                    actionText = actionText,
                    callbacks = callbacks,
                    modifier = Modifier.weight(1f),
                )
            } else {
                HabitFormSinglePane(
                    form = form,
                    nowMillis = nowMillis,
                    actionText = actionText,
                    callbacks = callbacks,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HabitFormSinglePane(
    form: HabitFormUi,
    nowMillis: Long,
    actionText: String,
    callbacks: HabitFormCallbacks,
    modifier: Modifier = Modifier,
) {
    val colors = HabiTimerTheme.colors
    val startTimeIsInFuture = form.startTimeMillis > nowMillis
    val canSave = form.title.isNotBlank() && !startTimeIsInFuture
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FormLivePreviewSection(form = form, nowMillis = nowMillis)
            FormTextInputs(
                title = form.title,
                description = form.description,
                onTitleChange = callbacks.onTitleChange,
                onDescriptionChange = callbacks.onDescriptionChange,
            )
            StartDateTimeSection(
                startTimeMillis = form.startTimeMillis,
                onChange = callbacks.onStartDateChange,
            )
            if (startTimeIsInFuture) {
                Text(
                    text = stringResource(R.string.form_future_start_error),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.danger,
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        ChronoActionButton(
            text = actionText,
            onClick = callbacks.onSave,
            enabled = canSave,
            modifier = Modifier
                .widthIn(max = MAX_TEXT_FIELD_WIDTH_DP.dp)
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun HabitFormTwoPane(
    form: HabitFormUi,
    nowMillis: Long,
    actionText: String,
    callbacks: HabitFormCallbacks,
    modifier: Modifier = Modifier,
) {
    val colors = HabiTimerTheme.colors
    val startTimeIsInFuture = form.startTimeMillis > nowMillis
    val canSave = form.title.isNotBlank() && !startTimeIsInFuture
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(PREVIEW_PANE_WEIGHT)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FormLivePreviewSection(
                form = form,
                nowMillis = nowMillis,
            )
            if (startTimeIsInFuture) {
                Text(
                    text = stringResource(R.string.form_future_start_error),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.danger,
                )
            }
            ChronoActionButton(
                text = actionText,
                onClick = callbacks.onSave,
                enabled = canSave,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Column(
            modifier = Modifier
                .weight(INPUT_PANE_WEIGHT)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FormTextInputs(
                title = form.title,
                description = form.description,
                onTitleChange = callbacks.onTitleChange,
                onDescriptionChange = callbacks.onDescriptionChange,
            )
            StartDateTimeSection(
                startTimeMillis = form.startTimeMillis,
                onChange = callbacks.onStartDateChange,
            )
        }
    }
}

@Composable
private fun FormTopBar(
    isEditMode: Boolean,
    onBackClick: () -> Unit,
) {
    val colors = HabiTimerTheme.colors
    val microTitle = if (isEditMode) {
        stringResource(R.string.form_chrono_edit)
    } else {
        stringResource(R.string.form_chrono_new)
    }
    val screenTitle = if (isEditMode) {
        stringResource(R.string.form_edit_screen_title)
    } else {
        stringResource(R.string.form_screen_title)
    }

    ChronoTopBar(
        leadingAction = {
            ChronoCircleIconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.nav_back),
                    tint = colors.text,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ChronoMicroLabel(
                text = microTitle,
                color = colors.accentText,
                textAlign = TextAlign.Center,
            )
            Text(
                text = screenTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.text,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun FormLivePreviewSection(
    form: HabitFormUi,
    nowMillis: Long,
) {
    val previewHabit = remember(form.title, form.description, form.startTimeMillis) {
        HabitUi(
            id = 0L,
            title = form.title,
            description = form.description,
            startTimeMillis = form.startTimeMillis,
        )
    }
    val elapsed = remember(previewHabit.startTimeMillis, nowMillis) {
        previewHabit.elapsedTime(nowMillis)
    }
    val milestone = remember(previewHabit.startTimeMillis, nowMillis) {
        previewHabit.milestoneProgress(nowMillis)
    }
    val totalDays = remember(previewHabit.startTimeMillis, nowMillis) {
        previewHabit.elapsedDays(nowMillis).toInt()
    }
    val compactCenter = when {
        totalDays > 0 -> stringResource(R.string.form_preview_days_short, totalDays)
        elapsed.hours > 0 -> stringResource(R.string.form_preview_hours_short, elapsed.hours)
        else -> stringResource(R.string.form_preview_minutes_short, elapsed.minutes)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChronoMicroLabel(text = stringResource(R.string.form_preview_label))
        ChronoHabitCard(
            model = ChronoHabitCardModel(
                title = form.title.ifBlank { stringResource(R.string.form_preview_placeholder) },
                description = form.description,
                milestoneText = stringResource(
                    R.string.form_preview_goal,
                    milestone.targetDays,
                    milestone.percent,
                ),
                dialProgress = milestone.progress,
                dialCenterText = compactCenter,
                isTitlePlaceholder = form.title.isBlank(),
            ),
        )
    }
}

@Composable
private fun FormTextInputs(
    title: String,
    description: String,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
) {
    val colors = HabiTimerTheme.colors
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = colors.surface,
        unfocusedContainerColor = colors.surface,
        focusedBorderColor = colors.accent,
        unfocusedBorderColor = colors.border,
        focusedTextColor = colors.text,
        unfocusedTextColor = colors.text,
        cursorColor = colors.accent,
        focusedPlaceholderColor = colors.muted.copy(alpha = PLACEHOLDER_ALPHA),
        unfocusedPlaceholderColor = colors.muted.copy(alpha = PLACEHOLDER_ALPHA),
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChronoMicroLabel(text = stringResource(R.string.form_title_label))
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            modifier = Modifier
                .widthIn(max = MAX_TEXT_FIELD_WIDTH_DP.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = fieldColors,
            textStyle = MaterialTheme.typography.bodyLarge,
            placeholder = { Text(stringResource(R.string.form_title_placeholder)) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            singleLine = true,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChronoMicroLabel(text = stringResource(R.string.form_description_label))
        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            modifier = Modifier
                .widthIn(max = MAX_TEXT_FIELD_WIDTH_DP.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = fieldColors,
            textStyle = MaterialTheme.typography.bodyMedium,
            placeholder = { Text(stringResource(R.string.form_description_placeholder)) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            minLines = 2,
            maxLines = 4,
        )
    }
}
