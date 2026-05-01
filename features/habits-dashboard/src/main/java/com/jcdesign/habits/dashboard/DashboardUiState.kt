package com.jcdesign.habits.dashboard

sealed interface DashboardUiState {
    object Empty: DashboardUiState
    object Loading: DashboardUiState
    data class Content(val habitUis: List<HabitUi>): DashboardUiState
    data class Error(val message: String): DashboardUiState
}