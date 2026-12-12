package ru.jcdesign.habits.login

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.jcdesign.security.PinRepository

@HiltViewModel
class PinViewModel internal constructor(
    private val pinRepository: PinRepository,
    private val cryptoDispatcher: CoroutineDispatcher,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {

    @Inject
    constructor(
        pinRepository: PinRepository,
        savedStateHandle: SavedStateHandle,
    ) : this(
        pinRepository = pinRepository,
        cryptoDispatcher = Dispatchers.Default,
        savedStateHandle = savedStateHandle,
    )

    private val _state = MutableStateFlow<PinScreenState>(PinScreenState.Loading)
    val state: StateFlow<PinScreenState> = _state.asStateFlow()

    private val _events = Channel<PinEvent>(Channel.BUFFERED)
    val events: Flow<PinEvent> = _events.receiveAsFlow()

    private var firstPin: String?
        get() = savedStateHandle[KEY_FIRST_PIN]
        set(value) {
            savedStateHandle[KEY_FIRST_PIN] = value
        }

    private var isProcessing = false
    private var lockoutJob: Job? = null

    init {
        viewModelScope.launch {
            val (isPinSet, remainingLockout) = withContext(cryptoDispatcher) {
                val pinSet = pinRepository.isPinSet()
                val lockout = if (pinSet) {
                    pinRepository.getRemainingLockoutSeconds(LOCKOUT_SECONDS)
                } else {
                    0
                }
                pinSet to lockout
            }
            when {
                !isPinSet && firstPin != null -> _state.value = PinScreenState.Confirm
                !isPinSet -> _state.value = PinScreenState.Setup
                remainingLockout > 0 -> startLockout(remainingLockout)
                else -> _state.value = PinScreenState.Enter
            }
        }
    }

    fun onNewPinEntered(pin: String) {
        if (pin.length < MIN_PIN_LENGTH || isProcessing) return
        firstPin = pin
        _state.value = PinScreenState.Confirm
    }

    fun onPinConfirmed(pin: String) {
        if (isProcessing) return
        if (pin == firstPin) {
            isProcessing = true
            viewModelScope.launch {
                try {
                    withContext(cryptoDispatcher) {
                        pinRepository.savePin(pin)
                    }
                    _state.value = PinScreenState.Success
                    _events.trySend(PinEvent.NavigateToDashboard)
                } finally {
                    isProcessing = false
                }
            }
        } else {
            _state.value = PinScreenState.Mismatch
        }
    }

    fun onPinEntered(pin: String) {
        if (_state.value is PinScreenState.Locked || isProcessing) return
        isProcessing = true
        viewModelScope.launch {
            try {
                val (verified, lockoutSeconds) = withContext(cryptoDispatcher) {
                    val isValid = pinRepository.verifyPin(pin)
                    val remaining = if (isValid) {
                        0
                    } else {
                        pinRepository.recordFailedAttempt(MAX_ATTEMPTS, LOCKOUT_SECONDS)
                    }
                    isValid to remaining
                }
                when {
                    verified -> {
                        _state.value = PinScreenState.Success
                        _events.trySend(PinEvent.NavigateToDashboard)
                    }
                    lockoutSeconds > 0 -> startLockout(lockoutSeconds)
                    else -> _state.value = PinScreenState.WrongPin
                }
            } finally {
                isProcessing = false
            }
        }
    }

    fun clearError() {
        when (_state.value) {
            PinScreenState.Mismatch -> _state.value = PinScreenState.Confirm
            PinScreenState.WrongPin -> _state.value = PinScreenState.Enter
            else -> Unit
        }
    }

    private fun startLockout(initialSeconds: Int) {
        lockoutJob?.cancel()
        var secondsLeft = initialSeconds
        _state.value = PinScreenState.Locked(secondsLeft)
        lockoutJob = viewModelScope.launch {
            while (secondsLeft > 1) {
                delay(LOCKOUT_TICK_MS)
                secondsLeft--
                _state.value = PinScreenState.Locked(secondsLeft)
            }
            delay(LOCKOUT_TICK_MS)
            withContext(cryptoDispatcher) {
                pinRepository.clearLockout()
            }
            _state.value = PinScreenState.Enter
        }
    }

    companion object {
        private const val KEY_FIRST_PIN = "first_pin"
        private const val MIN_PIN_LENGTH = 4
        private const val MAX_ATTEMPTS = 3
        private const val LOCKOUT_SECONDS = 30
        private const val LOCKOUT_TICK_MS = 1_000L
    }
}
