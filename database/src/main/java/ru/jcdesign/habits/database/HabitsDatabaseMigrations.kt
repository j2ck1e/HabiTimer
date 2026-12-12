package ru.jcdesign.habits.database

import androidx.room.migration.Migration

/**
 * Register every manual Room migration here. Never enable destructive migration fallbacks:
 * user habit data must be preserved when the database schema changes.
 */
internal object HabitsDatabaseMigrations {
    val all: Array<Migration> = emptyArray()
}
