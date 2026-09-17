package ru.jcdesign.habits.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import jakarta.inject.Provider
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.jcdesign.habits.common.HabitUi

@HiltViewModel
class DashboardViewModel @Inject constructor(
    getAllHabitsUseCase: Provider<GetAllHabitsUseCase>,
    private val removeHabitUseCase: RemoveHabitUseCase,
    private val cleanHabitsUseCase: CleanHabitsUseCase,
    ) : ViewModel() {

    val state: StateFlow<DashboardUiState> = getAllHabitsUseCase.get().invoke()
        .map { habits -> habits.toDashboardUiState() }
        .catch { emit(DashboardUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.Lazily, DashboardUiState.Loading)


    fun removeHabit(habit: HabitUi) {
        viewModelScope.launch {
            removeHabitUseCase(habit)
        }
    }

    fun clean() {
        viewModelScope.launch {
            cleanHabitsUseCase()
        }
    }
}

internal fun List<HabitUi>.toDashboardUiState(): DashboardUiState =
    if (isEmpty()) DashboardUiState.Empty else DashboardUiState.Content(this)
