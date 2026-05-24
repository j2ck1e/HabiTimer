package ru.jcdesign.habits.form.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habits.form.HabitFormViewModel
import ru.jcdesign.habits.common.HabitUi

@Preview
@Composable
private fun DetailHabitScreenPreview() {
    HabiTimerTheme {
        DetailHabitContent(
            habit = HabitUi(
                0,
                "Зарядка",
                "Каждое утро",
                System.currentTimeMillis() - 5 * 24 * 60 * 60 * 1000L,
            )
        )
    }
}

@Composable
fun DetailHabitScreen(
    habitId: Long,
    modifier: Modifier = Modifier,
    viewModel: HabitFormViewModel = hiltViewModel(),
    onEditButtonClick: () -> Unit = { },
) {
    LaunchedEffect(habitId) {
        viewModel.getHabitById(habitId)
    }
    val habit = viewModel.habit.collectAsState().value
    DetailHabitContent(
        habit = habit,
        modifier = modifier,
        onEditButtonClick = onEditButtonClick
    )
}

@Composable
private fun DetailHabitContent(
    habit: HabitUi?,
    modifier: Modifier = Modifier,
    onEditButtonClick: () -> Unit = { },
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "HabitId: ${habit?.title}"
        )
    }

}