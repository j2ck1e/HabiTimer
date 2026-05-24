package ru.jcdesign.habits.form

import ru.jcdesign.habits.HabitsRepository
import ru.jcdesign.habits.model.Habit
import javax.inject.Inject

class GetHabitByIdUseCase @Inject constructor(
    private val repository: HabitsRepository
) {
    suspend operator fun invoke(id: Long): HabitUi =
        repository.getById(id).toHabitUi()

}