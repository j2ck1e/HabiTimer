package ru.jcdesign.habitimer.navigation

import kotlinx.serialization.Serializable

sealed interface Screens {
    @Serializable
    object PinScreen: Screens

    @Serializable
    object DashBoardScreen: Screens
}
