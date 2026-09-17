package ru.jcdesign.habits.common

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.jcdesign.habits.model.Habit

class MappersTest {
    private val zone = ZoneId.systemDefault()

    @Test
    fun habitMappersPreserveAllFields() {
        val habit = Habit(7L, "Read", "Every day", 123L)

        assertEquals(habit.id, habit.toHabitUi().toHabit().id)
        assertEquals(habit.title, habit.toHabitUi().toHabit().title)
        assertEquals(habit.description, habit.toHabitUi().toHabit().description)
        assertEquals(habit.startTimeMillis, habit.toHabitUi().toHabit().startTimeMillis)
    }

    @Test
    fun elapsedTimeHandlesSecondsMinutesAndFutureStart() {
        val start = LocalDate.now().atStartOfDay(zone).toInstant().toEpochMilli()
        val habit = HabitUi(1L, "", "", start)

        assertEquals(0, habit.elapsedTime(start + 59_000).minutes)
        assertEquals(1, habit.elapsedTime(start + 61_000).minutes)
        assertEquals(0, habit.elapsedTime(start - 1).seconds)
    }

    @Test
    fun elapsedTimeHandlesCalendarMonthsAndDays() {
        val startDate = LocalDate.of(2024, 1, 15)
        val start = startDate.atStartOfDay(zone).toInstant().toEpochMilli()
        val monthLater = startDate.plusMonths(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val dayLater = startDate.plusDays(3).atStartOfDay(zone).toInstant().toEpochMilli()
        val habit = HabitUi(1L, "", "", start)

        assertEquals(1, habit.elapsedTime(monthLater).months)
        assertEquals(3, habit.elapsedTime(dayLater).days)
    }
}
