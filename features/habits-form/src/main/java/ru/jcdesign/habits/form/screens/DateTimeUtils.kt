package ru.jcdesign.habits.form.screens

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private val TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm")

internal fun Long.formatStartDate(): String {
    val date = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()
    return date.format(DATE_FORMAT)
}

internal fun Long.formatStartTime(): String {
    val time = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalTime()
    return time.format(TIME_FORMAT)
}

internal fun mergeDate(currentMillis: Long, date: LocalDate): Long {
    val zone = ZoneId.systemDefault()
    val time = Instant.ofEpochMilli(currentMillis).atZone(zone).toLocalTime()
    return date.atTime(time).atZone(zone).toInstant().toEpochMilli()
}

internal fun mergeTime(currentMillis: Long, time: LocalTime): Long {
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(currentMillis).atZone(zone).toLocalDate()
    return date.atTime(time).atZone(zone).toInstant().toEpochMilli()
}
