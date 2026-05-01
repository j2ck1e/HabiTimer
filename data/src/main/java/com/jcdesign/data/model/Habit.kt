package com.jcdesign.data.model

data class Habit(
    val id: Long,
    val title: String,
    val description: String,
    val startTimeMillis: Long
)