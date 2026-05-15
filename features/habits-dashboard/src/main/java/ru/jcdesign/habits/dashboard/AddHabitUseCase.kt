package ru.jcdesign.habits.dashboard

import ru.jcdesign.habits.HabitsRepository
import javax.inject.Inject

class AddHabitUseCase @Inject constructor(
    private val repository: HabitsRepository
) {
    suspend operator fun invoke(habit: HabitUi) {
        repository.insert(habit.toHabit())
    }
}