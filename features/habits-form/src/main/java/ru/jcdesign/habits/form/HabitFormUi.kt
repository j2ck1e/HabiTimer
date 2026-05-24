package ru.jcdesign.habits.form

data class HabitFormUi(
    val title: String,
    val description: String,
    val startTimeMillis: Long,
    val isEditMode: Boolean,
    val isSaved: Boolean,
)