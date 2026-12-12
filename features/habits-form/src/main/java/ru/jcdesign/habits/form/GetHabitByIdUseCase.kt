package ru.jcdesign.habits.form

import jakarta.inject.Inject
import ru.jcdesign.habits.HabitsRepository
import ru.jcdesign.habits.common.HabitUi
import ru.jcdesign.habits.common.toHabitUi

class GetHabitByIdUseCase @Inject constructor(
    private val repository: HabitsRepository,
) {
    suspend operator fun invoke(id: Long): HabitUi? =
        repository.getById(id)?.toHabitUi()
}
