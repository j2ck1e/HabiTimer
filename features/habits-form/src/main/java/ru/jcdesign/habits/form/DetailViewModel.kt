package ru.jcdesign.habits.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ru.jcdesign.habits.common.HabitUi
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val getHabitByIdUseCase: GetHabitByIdUseCase,
    private val removeHabitUseCase: RemoveHabitUseCase,
) : ViewModel() {

    private val _habit = MutableStateFlow<HabitUi?>(null)
    val habit: StateFlow<HabitUi?> = _habit.asStateFlow()

    private val _events = Channel<DetailEvent>(Channel.BUFFERED)
    val events: Flow<DetailEvent> = _events.receiveAsFlow()

    fun load(id: Long) {
        viewModelScope.launch {
            _habit.value = getHabitByIdUseCase(id)
        }
    }

    fun removeHabit() {
        val current = _habit.value ?: return
        viewModelScope.launch {
            removeHabitUseCase(current)
            _events.trySend(DetailEvent.HabitRemoved)
        }
    }
}
