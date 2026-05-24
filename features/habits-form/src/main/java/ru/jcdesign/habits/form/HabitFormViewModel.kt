package ru.jcdesign.habits.form

import androidx.compose.runtime.MutableState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HabitFormViewModel @Inject constructor(
    private val addHabitUseCase: AddHabitUseCase,
    private val getHabitByIdUseCase: GetHabitByIdUseCase,
    private val updateHabitUseCase: UpdateHabitUseCase,
) : ViewModel() {

    val habit = MutableStateFlow<HabitUi?>(null)
    fun addHabit(habit: HabitUi) {
        viewModelScope.launch {
            addHabitUseCase(habit)
        }
    }

    fun getHabitById(id: Long) {
        viewModelScope.launch {
            habit.value = getHabitByIdUseCase(id)
        }
    }

    fun updateHabit(habit: HabitUi) {
        viewModelScope.launch {
            updateHabitUseCase(habit)
        }
    }
}