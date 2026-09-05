package ru.jcdesign.habits.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.jcdesign.habits.common.HabitUi
import javax.inject.Inject

@HiltViewModel
class HabitFormViewModel @Inject constructor(
    private val addHabitUseCase: AddHabitUseCase,
    private val getHabitByIdUseCase: GetHabitByIdUseCase,
    private val updateHabitUseCase: UpdateHabitUseCase,
) : ViewModel() {

    private val _form = MutableStateFlow(
        HabitFormUi(
            title = "",
            description = "",
            startTimeMillis = System.currentTimeMillis(),
            isEditMode = false,
            isSaved = false,
        )
    )
    val form: StateFlow<HabitFormUi> = _form.asStateFlow()

    fun onTitleChange(value: String) {
        _form.value = _form.value.copy(title = value)
    }

    fun onDescriptionChange(value: String) {
        _form.value = _form.value.copy(description = value)
    }

    fun onStartDateChange(millis: Long) {
        _form.value = _form.value.copy(startTimeMillis = millis)
    }

    fun getHabitById(id: Long) {
        viewModelScope.launch {
            val loaded = getHabitByIdUseCase(id)
            _form.value = HabitFormUi(
                id = loaded.id,
                title = loaded.title,
                description = loaded.description,
                startTimeMillis = loaded.startTimeMillis,
                isEditMode = true,
                isSaved = false,
            )
        }
    }

    fun saveHabit() {
        val current = _form.value
        viewModelScope.launch {
            val habitUi = current.toHabitUi()
            if (current.isEditMode) {
                updateHabitUseCase(habitUi)
            } else {
                addHabitUseCase(habitUi)
            }
            _form.value = current.copy(isSaved = true)
        }
    }
}

private fun HabitFormUi.toHabitUi(): HabitUi = HabitUi(
    id = id,
    title = title,
    description = description,
    startTimeMillis = startTimeMillis,
)
