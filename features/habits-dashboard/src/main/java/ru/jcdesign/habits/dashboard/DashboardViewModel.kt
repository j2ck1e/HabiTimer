package ru.jcdesign.habits.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.jcdesign.habits.common.HabitUi

@HiltViewModel
class DashboardViewModel @Inject constructor(
    getAllHabitsUseCase: GetAllHabitsUseCase,
) : ViewModel() {

    val state: StateFlow<DashboardUiState> = getAllHabitsUseCase()
        .map { habits -> habits.toDashboardUiState() }
        .catch { emit(DashboardUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), DashboardUiState.Loading)

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

internal fun List<HabitUi>.toDashboardUiState(): DashboardUiState =
    if (isEmpty()) {
        DashboardUiState.Empty
    } else {
        DashboardUiState.Content(sortedBy(HabitUi::startTimeMillis))
    }
