package ru.jcdesign.login

sealed interface PinScreenState {

    object Setup : PinScreenState
    object Enter : PinScreenState
    object Confirm: PinScreenState
    data class WrongPin(val message: String) : PinScreenState
    data class Mismatch(val message: String) : PinScreenState
    object Success : PinScreenState
}