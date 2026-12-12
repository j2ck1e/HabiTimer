package ru.jcdesign.habits

import ru.jcdesign.habits.model.Habit
import ru.jcdesign.habits.database.HabitsDatabase
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.collections.map

class HabitsRepository @Inject constructor(
    private val database: HabitsDatabase
) {
    fun getAll(): Flow<List<Habit>> {
        return database.habitsDao
            .getAll()
            .map { habits ->
                habits.map {
                    it.toHabit()
                }
            }
    }

    suspend fun getById(id: Long): Habit? {
        return database.habitsDao.getById(id)?.toHabit()
    }

    suspend fun insert(habit: Habit) {
        database.habitsDao.insert(habit.toHabitDBO())
    }

    suspend fun update(habit: Habit) {
        database.habitsDao.update(habit.toHabitDBO())
    }

    suspend fun remove(habit: Habit) {
        database.habitsDao.remove(habit.toHabitDBO())
    }

    suspend fun clean() {
        database.habitsDao.clean()
    }

}