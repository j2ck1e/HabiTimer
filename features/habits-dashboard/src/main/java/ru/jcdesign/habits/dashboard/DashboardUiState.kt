package ru.jcdesign.habits.dashboard

import ru.jcdesign.habits.common.HabitUi

sealed interface DashboardUiState {
    object Empty: DashboardUiState
    object Loading: DashboardUiState
    data class Content(val habitUis: List<HabitUi>): DashboardUiState
    data object Error: DashboardUiState
}
