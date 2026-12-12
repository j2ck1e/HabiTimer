package ru.jcdesign.habits.form.screens

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private val TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm")

internal fun Long.formatStartDate(zone: ZoneId = ZoneId.systemDefault()): String {
    val date = Instant.ofEpochMilli(this).atZone(zone).toLocalDate()
    return date.format(DATE_FORMAT)
}

internal fun Long.formatStartTime(zone: ZoneId = ZoneId.systemDefault()): String {
    val time = Instant.ofEpochMilli(this).atZone(zone).toLocalTime()
    return time.format(TIME_FORMAT)
}

internal fun toUtcDateMillis(localMillis: Long, zone: ZoneId = ZoneId.systemDefault()): Long {
    val localDate = Instant.ofEpochMilli(localMillis).atZone(zone).toLocalDate()
    return localDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
}

internal fun utcMillisToLocalDate(utcMillis: Long): LocalDate =
    Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()

internal fun mergeDate(
    currentMillis: Long,
    date: LocalDate,
    zone: ZoneId = ZoneId.systemDefault(),
): Long {
    val time = Instant.ofEpochMilli(currentMillis).atZone(zone).toLocalTime()
    return date.atTime(time).atZone(zone).toInstant().toEpochMilli()
}

internal fun mergeTime(
    currentMillis: Long,
    time: LocalTime,
    zone: ZoneId = ZoneId.systemDefault(),
): Long {
    val date = Instant.ofEpochMilli(currentMillis).atZone(zone).toLocalDate()
    return date.atTime(time).atZone(zone).toInstant().toEpochMilli()
}
