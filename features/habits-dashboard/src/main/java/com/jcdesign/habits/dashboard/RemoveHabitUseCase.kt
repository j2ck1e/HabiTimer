package com.jcdesign.habits.dashboard

import com.jcdesign.data.HabitsRepository
import com.jcdesign.data.model.Habit
import kotlinx.coroutines.flow.map

class RemoveHabitUseCase(
    private val repository: HabitsRepository
) {
    suspend operator fun invoke(habit: HabitUi) {
        repository.remove(habit.toHabit())
    }
}

