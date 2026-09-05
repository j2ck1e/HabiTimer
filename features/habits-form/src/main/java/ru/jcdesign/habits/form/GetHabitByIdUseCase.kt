package ru.jcdesign.habits.form

import ru.jcdesign.habits.common.HabitUi
import ru.jcdesign.habits.common.toHabitUi
import ru.jcdesign.habits.HabitsRepository
import javax.inject.Inject

class GetHabitByIdUseCase @Inject constructor(
    private val repository: HabitsRepository
) {
    suspend operator fun invoke(id: Long): HabitUi =
        repository.getById(id).toHabitUi()

}
