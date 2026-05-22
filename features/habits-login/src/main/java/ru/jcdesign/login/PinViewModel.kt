package ru.jcdesign.login

import androidx.lifecycle.ViewModel
import ru.jcdesign.security.PinRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject

@HiltViewModel
class PinViewModel @Inject constructor(
    private val pinRepository: PinRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<PinScreenState>(PinScreenState.Setup)
    val state: StateFlow<PinScreenState>
        get() = _state

    private val _events = Channel<PinEvent>(Channel.BUFFERED)
    val events: Flow<PinEvent> = _events.receiveAsFlow()

    private var firstPin: String? = null

    init {
        if (pinRepository.isPinSet()) {
            _state.value = PinScreenState.Enter
        }
    }

    fun onNewPinEntered(pin: String) {
        if (pin.length < MIN_PIN_LENGTH) return
        firstPin = pin
        _state.value = PinScreenState.Confirm
    }

    fun onPinConfirmed(pin: String) {
        if (pin == firstPin) {
            pinRepository.savePin(pin)
            _state.value = PinScreenState.Success
            _events.trySend(PinEvent.NavigateToDashboard)
        } else {
            _state.value = PinScreenState.Mismatch("PIN codes do not match")
        }
    }

    fun onPinEntered(pin: String) {
        if (pinRepository.verifyPin(pin)) {
            _state.value = PinScreenState.Success
            _events.trySend(PinEvent.NavigateToDashboard)
        } else {
            _state.value = PinScreenState.WrongPin("Wrong PIN")
        }
    }

    fun clearError() {
        _state.value = when {
            firstPin != null -> PinScreenState.Confirm
            pinRepository.isPinSet() -> PinScreenState.Enter
            else -> PinScreenState.Setup
        }
    }

    companion object {
        private const val MIN_PIN_LENGTH = 4
    }
}