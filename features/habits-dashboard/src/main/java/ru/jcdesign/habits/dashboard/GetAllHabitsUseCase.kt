package ru.jcdesign.habits.dashboard

import ru.jcdesign.habits.HabitsRepository
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetAllHabitsUseCase @Inject constructor(
    private val repository: HabitsRepository
) {
    operator fun invoke() = repository.getAll()
        .map { habits ->
            habits.map {
                it.toHabitUi()
            }
        }
}

