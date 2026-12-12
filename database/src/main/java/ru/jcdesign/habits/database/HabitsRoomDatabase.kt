package ru.jcdesign.habits.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ru.jcdesign.habits.database.dao.HabitsDao
import ru.jcdesign.habits.database.models.HabitDBO

class HabitsDatabase private constructor(
    val habitsDao: HabitsDao,
    @Suppress("unused")
    private val database: HabitsRoomDatabase?,
) {
    constructor(habitsDao: HabitsDao) : this(habitsDao = habitsDao, database = null)

    internal constructor(database: HabitsRoomDatabase) : this(
        habitsDao = database.habitsDao(),
        database = database,
    )
}

@Database(
    entities = [HabitDBO::class],
    version = 1,
    exportSchema = true,
)
internal abstract class HabitsRoomDatabase : RoomDatabase() {
    abstract fun habitsDao(): HabitsDao
}

fun HabitsDatabase(applicationContext: Context): HabitsDatabase {
    val habitsRoomDatabase = Room.databaseBuilder(
        checkNotNull(applicationContext.applicationContext),
        HabitsRoomDatabase::class.java,
        "habits_db",
    )
        .addMigrations(*HabitsDatabaseMigrations.all)
        .build()
    return HabitsDatabase(habitsRoomDatabase)
}
