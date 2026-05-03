package com.jcdesign.habits.dashboard

import com.jcdesign.data.HabitsRepository

class CleanHabitsUseCase(
    private val repository: HabitsRepository
) {
    suspend operator fun invoke() {
        repository.clean()
    }
}