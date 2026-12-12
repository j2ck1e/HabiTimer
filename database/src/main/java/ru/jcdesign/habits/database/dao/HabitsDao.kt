package ru.jcdesign.habits.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import ru.jcdesign.habits.database.models.HabitDBO
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitsDao {

    @Query("SELECT * FROM habits")
    fun getAll(): Flow<List<HabitDBO>>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getById(id: Long): HabitDBO?

    @Insert
    suspend fun insert(habit: HabitDBO)

    @Update
    suspend fun update(habit: HabitDBO)

    @Delete
    suspend fun remove(habit: HabitDBO)

    @Query("DELETE FROM habits")
    suspend fun clean()
}