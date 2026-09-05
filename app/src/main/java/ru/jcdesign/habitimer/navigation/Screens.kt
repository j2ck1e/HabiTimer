package ru.jcdesign.habitimer.navigation

import kotlinx.serialization.Serializable

sealed interface Screens {
    @Serializable
    object PinScreen: Screens

    @Serializable
    object DashBoardScreen: Screens

    @Serializable
    object AddHabitScreen: Screens

    @Serializable
    data class EditHabitScreen(val habitId: Long): Screens

    @Serializable
    data class HabitDetailsScreen(val habitId: Long): Screens

    @Serializable
    object AboutScreen: Screens
}
