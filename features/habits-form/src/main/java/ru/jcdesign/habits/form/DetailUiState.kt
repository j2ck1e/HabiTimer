package ru.jcdesign.habits.form

import ru.jcdesign.habits.common.HabitUi

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Content(val habit: HabitUi) : DetailUiState
    data object NotFound : DetailUiState
}
