package com.jcdesign.habits.dashboard

import com.jcdesign.habits.model.Habit

internal fun Habit.toHabitUi(): HabitUi {
    return HabitUi(
        id = id,
        title = title,
        description = description,
        startTimeMillis = startTimeMillis
    )
}

internal fun HabitUi.toHabit(): Habit {
    return Habit(
        id = id,
        title = title,
        description = description,
        startTimeMillis = startTimeMillis
    )
}