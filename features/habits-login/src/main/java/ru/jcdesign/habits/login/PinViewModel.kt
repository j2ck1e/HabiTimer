package ru.jcdesign.habits.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ru.jcdesign.security.PinRepository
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
    private var wrongAttempts = 0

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
            _state.value = PinScreenState.Mismatch
        }
    }

    fun onPinEntered(pin: String) {
        if (_state.value is PinScreenState.Locked) return
        if (pinRepository.verifyPin(pin)) {
            wrongAttempts = 0
            _state.value = PinScreenState.Success
            _events.trySend(PinEvent.NavigateToDashboard)
        } else {
            wrongAttempts++
            if (wrongAttempts >= MAX_ATTEMPTS) {
                startLockout()
            } else {
                _state.value = PinScreenState.WrongPin
            }
        }
    }

    fun clearError() {
        _state.value = when {
            firstPin != null -> PinScreenState.Confirm
            pinRepository.isPinSet() -> PinScreenState.Enter
            else -> PinScreenState.Setup
        }
    }

    private fun startLockout() {
        var secondsLeft = LOCKOUT_SECONDS
        _state.value = PinScreenState.Locked(secondsLeft)
        viewModelScope.launch {
            while (secondsLeft > 1) {
                delay(LOCKOUT_TICK_MS)
                secondsLeft--
                _state.value = PinScreenState.Locked(secondsLeft)
            }
            delay(LOCKOUT_TICK_MS)
            wrongAttempts = 0
            _state.value = PinScreenState.Enter
        }
    }

    companion object {
        private const val MIN_PIN_LENGTH = 4
        private const val MAX_ATTEMPTS = 3
        private const val LOCKOUT_SECONDS = 30
        private const val LOCKOUT_TICK_MS = 1_000L
    }
}
