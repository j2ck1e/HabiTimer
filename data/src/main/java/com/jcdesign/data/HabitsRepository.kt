package com.jcdesign.data

import com.jcdesign.data.model.Habit
import com.jcdesign.habits.database.HabitsDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.collections.map

class HabitsRepository(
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
}