package com.jcdesign.habits.dashboard

import com.jcdesign.data.HabitsRepository

class GetAllHabitsUseCase(
    private val repository: HabitsRepository
) {
    operator fun invoke() = repository.getAll()
}