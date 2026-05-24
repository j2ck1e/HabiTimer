package ru.jcdesign.habits.dashboard

import ru.jcdesign.habits.HabitsRepository
import ru.jcdesign.habits.common.HabitUi
import ru.jcdesign.habits.common.toHabit
import javax.inject.Inject

class RemoveHabitUseCase @Inject constructor(
    private val repository: HabitsRepository
) {
    suspend operator fun invoke(habit: HabitUi) {
        repository.remove(habit.toHabit())
    }
}

