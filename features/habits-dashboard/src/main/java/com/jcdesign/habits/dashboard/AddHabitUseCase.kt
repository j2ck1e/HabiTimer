package com.jcdesign.habits.dashboard

import com.jcdesign.data.HabitsRepository
import com.jcdesign.data.model.Habit
import kotlinx.coroutines.flow.map

class AddHabitUseCase(
    private val repository: HabitsRepository
) {
    suspend operator fun invoke(habit: HabitUi) {
        repository.insert(habit.toHabit())
    }
}

private fun HabitUi.toHabit(): Habit {
    return Habit(
        id = id,
        title = title,
        description = description,
        startTimeMillis = startTimeMillis
    )
}