package com.jcdesign.habits.dashboard

import com.jcdesign.data.HabitsRepository
import com.jcdesign.data.model.Habit
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RemoveHabitUseCase @Inject constructor(
    private val repository: HabitsRepository
) {
    suspend operator fun invoke(habit: HabitUi) {
        repository.remove(habit.toHabit())
    }
}

