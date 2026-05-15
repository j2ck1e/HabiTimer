package ru.jcdesign.habits.dashboard

import ru.jcdesign.habits.HabitsRepository
import javax.inject.Inject

class CleanHabitsUseCase @Inject constructor(
    private val repository: HabitsRepository
) {
    suspend operator fun invoke() {
        repository.clean()
    }
}