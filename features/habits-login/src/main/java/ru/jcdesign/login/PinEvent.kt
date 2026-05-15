package ru.jcdesign.login

sealed interface PinEvent {

    data object NavigateToDashboard : PinEvent
}