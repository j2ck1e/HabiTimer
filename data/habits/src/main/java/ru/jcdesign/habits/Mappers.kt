package ru.jcdesign.habits

import ru.jcdesign.habits.model.Habit
import ru.jcdesign.habits.database.models.HabitDBO

internal fun HabitDBO.toHabit(): Habit {
    return Habit(
        id = id,
        title = title,
        description = description,
        startTimeMillis = startTimeMillis
    )
}

internal fun Habit.toHabitDBO(): HabitDBO {
    return HabitDBO(
        id = id,
        title = title,
        description = description,
        startTimeMillis = startTimeMillis
    )
}