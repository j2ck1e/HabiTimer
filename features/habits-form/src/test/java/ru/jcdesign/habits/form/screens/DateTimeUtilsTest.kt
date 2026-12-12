package ru.jcdesign.habits.form.screens

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

class DateTimeUtilsTest {

    @Test
    fun toUtcDateMillisPreservesLocalDateInPositiveOffsetAfterMidnight() {
        val moscow = ZoneId.of("Europe/Moscow") // UTC+3
        val localMillis = LocalDate.of(2026, 5, 10)
            .atTime(LocalTime.of(0, 30))
            .atZone(moscow)
            .toInstant()
            .toEpochMilli()

        val utcMidnight = toUtcDateMillis(localMillis, moscow)

        assertEquals(LocalDate.of(2026, 5, 10), utcMillisToLocalDate(utcMidnight))
    }

    @Test
    fun utcMillisToLocalDateDoesNotShiftBackInNegativeOffset() {
        val utcMillis = LocalDate.of(2026, 5, 10)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()

        assertEquals(LocalDate.of(2026, 5, 10), utcMillisToLocalDate(utcMillis))
    }

    @Test
    fun mergeDateAndMergeTimePreserveOtherComponent() {
        val zone = ZoneId.of("America/New_York")
        val initial = LocalDate.of(2026, 5, 10)
            .atTime(LocalTime.of(14, 45))
            .atZone(zone)
            .toInstant()
            .toEpochMilli()

        val dateChanged = mergeDate(initial, LocalDate.of(2026, 4, 20), zone)
        assertEquals("20.04.2026", dateChanged.formatStartDate(zone))
        assertEquals("14:45", dateChanged.formatStartTime(zone))

        val timeChanged = mergeTime(dateChanged, LocalTime.of(8, 15), zone)
        assertEquals("20.04.2026", timeChanged.formatStartDate(zone))
        assertEquals("08:15", timeChanged.formatStartTime(zone))
    }
}
