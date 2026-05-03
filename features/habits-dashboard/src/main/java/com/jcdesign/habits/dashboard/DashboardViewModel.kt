package com.jcdesign.habits.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import jakarta.inject.Provider
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
internal class DashboardViewModel @Inject constructor(
    getAllHabitsUseCase: Provider<GetAllHabitsUseCase>,
    private val addHabitUseCase: AddHabitUseCase,
    private val removeHabitUseCase: RemoveHabitUseCase,
    private val cleanHabitsUseCase: CleanHabitsUseCase

) : ViewModel() {

    private val habits: StateFlow<List<HabitUi>> = getAllHabitsUseCase.get().invoke()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addHabit(habit: HabitUi) {
        viewModelScope.launch {
            addHabitUseCase(habit)
        }
    }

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

