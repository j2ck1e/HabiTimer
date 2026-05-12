package com.jcdesign.habits.dashboard

import com.jcdesign.data.HabitsRepository
import com.jcdesign.data.model.Habit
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

