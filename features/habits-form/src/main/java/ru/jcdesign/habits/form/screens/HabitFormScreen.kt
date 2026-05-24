package ru.jcdesign.habits.form.screens

import android.widget.Button
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habits.form.HabitFormViewModel
import ru.jcdesign.habits.form.HabitUi
import ru.jcdesign.habits.model.Habit

@Preview
@Composable
private fun HabitFormScreenPreview() {
    HabiTimerTheme {
        HabitFormContent()
    }
}

@Composable
fun HabitFormScreen(
    modifier: Modifier = Modifier,
    viewModel: HabitFormViewModel = hiltViewModel(),
    onButtonClick: () -> Unit = {
        viewModel.addHabit(
            HabitUi(
                0,
                "Зарядка",
                "Каждое утро",
                System.currentTimeMillis() - 5 * 24 * 60 * 60 * 1000L,
            )
        )
    },
) {
    HabitFormContent(
        modifier = modifier,
        onButtonClick = onButtonClick
    )
}

@Composable
private fun HabitFormContent(
    modifier: Modifier = Modifier,
    onButtonClick: () -> Unit = { },
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onButtonClick
        ) {
            Text(text = "Добавить")
        }
    }

}