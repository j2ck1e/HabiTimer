package ru.jcdesign.habits.form

import ru.jcdesign.habits.common.HabitUi
import ru.jcdesign.habits.common.toHabit
import ru.jcdesign.habits.HabitsRepository
import jakarta.inject.Inject

class UpdateHabitUseCase @Inject constructor(
    private val repository: HabitsRepository
) {
    suspend operator fun invoke(habit: HabitUi) {
        repository.update(habit.toHabit())
    }
}
