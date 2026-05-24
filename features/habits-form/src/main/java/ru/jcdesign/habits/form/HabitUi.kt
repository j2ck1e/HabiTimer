package ru.jcdesign.habits.form

data class HabitUi(
    val id: Long,
    val title: String,
    val description: String,
    val startTimeMillis: Long
)
