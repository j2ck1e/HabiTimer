package com.jcdesign.habits.dashboard

import com.jcdesign.habits.HabitsRepository
import javax.inject.Inject

class RemoveHabitUseCase @Inject constructor(
    private val repository: HabitsRepository
) {
    suspend operator fun invoke(habit: HabitUi) {
        repository.remove(habit.toHabit())
    }
}

