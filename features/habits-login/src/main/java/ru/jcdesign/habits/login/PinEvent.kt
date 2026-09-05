package ru.jcdesign.habits.login

sealed interface PinEvent {

    data object NavigateToDashboard : PinEvent
}
