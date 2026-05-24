package ru.jcdesign.habits.common

import ru.jcdesign.habits.model.Habit
fun Habit.toHabitUi(): HabitUi {
    return HabitUi(
        id = id,
        title = title,
        description = description,
        startTimeMillis = startTimeMillis
    )
}
fun HabitUi.toHabit(): Habit {
    return Habit(
        id = id,
        title = title,
        description = description,
        startTimeMillis = startTimeMillis
    )

}
fun HabitUi.elapsedTime(): ElapsedTimeUi {
    val millis = maxOf(System.currentTimeMillis() - startTimeMillis, 0L)
    val totalSeconds = millis / 1000
    return ElapsedTimeUi(
        days = (totalSeconds / (24 * 3600)).toInt(),
        hours = ((totalSeconds % (24 * 3600)) / 3600).toInt(),
        minutes = ((totalSeconds % 3600) / 60).toInt(),
        seconds = (totalSeconds % 60).toInt(),
    )
}