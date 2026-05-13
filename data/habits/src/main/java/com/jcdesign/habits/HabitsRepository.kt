package com.jcdesign.habits

import com.jcdesign.habits.model.Habit
import com.jcdesign.habits.database.HabitsDatabase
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

    suspend fun insert(habit: Habit) {
        database.habitsDao.insert(habit.toHabitDBO())
    }

    suspend fun remove(habit: Habit) {
        database.habitsDao.remove(habit.toHabitDBO())
    }

    suspend fun clean() {
        database.habitsDao.clean()
    }

}