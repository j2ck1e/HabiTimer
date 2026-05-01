package com.jcdesign.habits.database.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitDBO(
    @PrimaryKey(autoGenerate = true) val id: Long,
    @ColumnInfo("title") val title: String,
    @ColumnInfo("description") val description: String,
    @ColumnInfo(name = "start_time_millis") val startTimeMillis: Long
)