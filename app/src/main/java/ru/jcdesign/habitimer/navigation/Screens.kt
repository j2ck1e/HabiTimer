package ru.jcdesign.habitimer.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Screens : NavKey {
    @Serializable
    data object PinScreen : Screens

    @Serializable
    data object DashBoardScreen : Screens

    @Serializable
    data object AddHabitScreen : Screens

    @Serializable
    data class EditHabitScreen(val habitId: Long) : Screens

    @Serializable
    data class HabitDetailsScreen(val habitId: Long) : Screens

    @Serializable
    data object AboutScreen : Screens
}
