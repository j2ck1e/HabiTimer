package ru.jcdesign.habits.login

sealed interface PinScreenState {

    data object Loading : PinScreenState
    data object Setup : PinScreenState
    data object Enter : PinScreenState
    data object Confirm : PinScreenState
    data object WrongPin : PinScreenState
    data object Mismatch : PinScreenState
    data object Success : PinScreenState
    data class Locked(val secondsLeft: Int) : PinScreenState
}
