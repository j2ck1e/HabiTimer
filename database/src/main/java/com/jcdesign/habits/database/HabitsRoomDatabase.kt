package com.jcdesign.habits.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.jcdesign.habits.database.dao.HabitsDao
import com.jcdesign.habits.database.models.HabitDBO


class HabitsDatabase internal constructor(private val database: HabitsRoomDatabase) {
    val habitsDao: HabitsDao
        get() = database.habitsDao()
}

@Database(
    entities = [HabitDBO::class],
    version = 1,
    exportSchema = false
)
internal abstract class HabitsRoomDatabase : RoomDatabase() {
    abstract fun habitsDao(): HabitsDao
}

fun HabitsDatabase(applicationContext: Context): HabitsDatabase {
    val habitsRoomDatabase = Room.databaseBuilder(
        checkNotNull(applicationContext.applicationContext),
        HabitsRoomDatabase::class.java,
        "habits_db"
    ).build()
    return HabitsDatabase(habitsRoomDatabase)
}