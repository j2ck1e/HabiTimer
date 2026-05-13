package com.jcdesign.habits

import com.jcdesign.habits.model.Habit
import com.jcdesign.habits.database.models.HabitDBO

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