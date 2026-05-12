package com.jcdesign.habits.dashboard

import com.jcdesign.data.HabitsRepository
import javax.inject.Inject

class CleanHabitsUseCase @Inject constructor(
    private val repository: HabitsRepository
) {
    suspend operator fun invoke() {
        repository.clean()
    }
}