package ru.jcdesign.habits.form

sealed interface DetailEvent {

    data object HabitRemoved : DetailEvent
}
