package ru.jcdesign.habits.form.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ru.jcdesign.habits.form.HabitFormUi
import ru.jcdesign.habits.form.HabitFormViewModel
import ru.jcdesign.habits.form.R
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

@Preview
@Composable
private fun HabitFormScreenPreview() {
    HabiTimerTheme {
        HabitFormContent(
            form = HabitFormUi(
                title = "",
                description = "",
                startTimeMillis = System.currentTimeMillis(),
                isEditMode = false,
                isSaved = false,
            ),
            onTitleChange = {},
            onDescriptionChange = {},
            onStartDateChange = {},
            onSave = {},
        )
    }
}

@Composable
fun HabitFormScreen(
    habitId: Long = 0L,
    modifier: Modifier = Modifier,
    viewModel: HabitFormViewModel = hiltViewModel(),
    onSaved: () -> Unit = {},
) {
    val form by viewModel.form.collectAsState()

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
        onTitleChange = viewModel::onTitleChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onStartDateChange = viewModel::onStartDateChange,
        onSave = viewModel::saveHabit,
        modifier = modifier,
    )
}

@Composable
private fun HabitFormContent(
    form: HabitFormUi,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onStartDateChange: (Long) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = if (form.isEditMode) {
                stringResource(R.string.form_edit_screen_title)
            } else {
                stringResource(R.string.form_screen_title)
            },
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = form.title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.form_title_label)) },
                singleLine = true,
            )

            OutlinedTextField(
                value = form.description,
                onValueChange = onDescriptionChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.form_description_label)) },
                maxLines = 3,
            )

            StartDateTimeSection(
                startTimeMillis = form.startTimeMillis,
                onChange = onStartDateChange,
            )
        }

        OutlinedButton(
            onClick = onSave,
            enabled = form.title.isNotBlank(),
        ) {
            Text(stringResource(R.string.form_save))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StartDateTimeSection(
    startTimeMillis: Long,
    onChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.form_date_label),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DateTimeField(
                value = startTimeMillis.formatStartDate(),
                iconRes = R.drawable.ic_calendar,
                onClick = { showDatePicker = true },
                modifier = Modifier.weight(1f),
            )
            DateTimeField(
                value = startTimeMillis.formatStartTime(),
                iconRes = R.drawable.ic_clock,
                onClick = { showTimePicker = true },
                modifier = Modifier.weight(1f),
            )
        }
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
private fun DateTimeField(
    value: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.onBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.background,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.End,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StartDatePickerDialog(
    initialMillis: Long,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val picked = state.selectedDateMillis
                    if (picked != null) {
                        val date = Instant.ofEpochMilli(picked)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        onConfirm(date)
                    }
                    onDismiss()
                },
            ) {
                Text(stringResource(R.string.dialog_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StartTimePickerDialog(
    initialMillis: Long,
    onDismiss: () -> Unit,
    onConfirm: (LocalTime) -> Unit,
) {
    val zone = ZoneId.systemDefault()
    val currentTime = remember(initialMillis) {
        Instant.ofEpochMilli(initialMillis).atZone(zone).toLocalTime()
    }
    val state = rememberTimePickerState(
        initialHour = currentTime.hour,
        initialMinute = currentTime.minute,
        is24Hour = true,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(LocalTime.of(state.hour, state.minute))
                },
            ) {
                Text(stringResource(R.string.dialog_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
        text = {
            TimePicker(state = state)
        },
    )
}
