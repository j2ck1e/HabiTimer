package ru.jcdesign.habits.form

data class HabitFormUi(
    val id: Long = 0L,
    val title: String,
    val description: String,
    val startTimeMillis: Long,
    val isEditMode: Boolean,
    val isSaved: Boolean,
)
