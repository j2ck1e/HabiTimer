package ru.jcdesign.habits.common

import java.time.Duration
import java.time.Instant
import java.time.Period
import java.time.ZoneId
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

fun HabitUi.elapsedTime(nowMillis: Long = System.currentTimeMillis()): ElapsedTimeUi {
    val zone = ZoneId.systemDefault()
    val start = Instant.ofEpochMilli(startTimeMillis).atZone(zone)
    val now = Instant.ofEpochMilli(nowMillis).atZone(zone)
    if (!now.isAfter(start)) {
        return ElapsedTimeUi(0, 0, 0, 0, 0, 0)
    }
    var period = Period.between(start.toLocalDate(), now.toLocalDate())
    var anchor = start.plus(period)
    if (anchor.isAfter(now)) {
        period = period.minusDays(1)
        anchor = start.plus(period)
    }
    val remainingSeconds = Duration.between(anchor.toInstant(), now.toInstant()).seconds
    return ElapsedTimeUi(
        years = period.years,
        months = period.months,
        days = period.days,
        hours = (remainingSeconds / SECONDS_PER_HOUR).toInt(),
        minutes = (remainingSeconds % SECONDS_PER_HOUR / SECONDS_PER_MINUTE).toInt(),
        seconds = (remainingSeconds % SECONDS_PER_MINUTE).toInt(),
    )
}

fun HabitUi.elapsedDays(nowMillis: Long = System.currentTimeMillis()): Long =
    maxOf(nowMillis - startTimeMillis, 0L) / MILLIS_PER_DAY

private const val SECONDS_PER_HOUR = 3600
private const val SECONDS_PER_MINUTE = 60
private const val MILLIS_PER_DAY = 86_400_000L
