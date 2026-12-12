package ru.jcdesign.habits.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val getHabitByIdUseCase: GetHabitByIdUseCase,
    private val removeHabitUseCase: RemoveHabitUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    private val _events = Channel<DetailEvent>(Channel.BUFFERED)
    val events: Flow<DetailEvent> = _events.receiveAsFlow()

    fun load(id: Long) {
        viewModelScope.launch {
            val loaded = getHabitByIdUseCase(id)
            _state.value = if (loaded != null) {
                DetailUiState.Content(loaded)
            } else {
                DetailUiState.NotFound
            }
        }
    }

    fun removeHabit() {
        val current = (_state.value as? DetailUiState.Content)?.habit ?: return
        viewModelScope.launch {
            removeHabitUseCase(current)
            _events.trySend(DetailEvent.HabitRemoved)
        }
    }
}
