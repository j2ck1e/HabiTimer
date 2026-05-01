package com.jcdesign.habits.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.jcdesign.habits.database.models.HabitDBO
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitsDao {

    @Query("SELECT * FROM habits")
    fun getAll(): Flow<List<HabitDBO>>

    @Insert
    suspend fun insert(habit: HabitDBO)

    @Delete
    suspend fun remove(habit: HabitDBO)

    @Query("DELETE FROM habits")
    suspend fun clean()
}