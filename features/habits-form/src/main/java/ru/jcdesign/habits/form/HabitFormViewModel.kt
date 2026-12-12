package ru.jcdesign.habits.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.jcdesign.habits.common.HabitUi

@HiltViewModel
class HabitFormViewModel internal constructor(
    private val addHabitUseCase: AddHabitUseCase,
    private val getHabitByIdUseCase: GetHabitByIdUseCase,
    private val updateHabitUseCase: UpdateHabitUseCase,
    private val nowProvider: () -> Long,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {

    @Inject
    constructor(
        addHabitUseCase: AddHabitUseCase,
        getHabitByIdUseCase: GetHabitByIdUseCase,
        updateHabitUseCase: UpdateHabitUseCase,
        savedStateHandle: SavedStateHandle,
    ) : this(
        addHabitUseCase = addHabitUseCase,
        getHabitByIdUseCase = getHabitByIdUseCase,
        updateHabitUseCase = updateHabitUseCase,
        nowProvider = System::currentTimeMillis,
        savedStateHandle = savedStateHandle,
    )

    private var loadedHabitId: Long?
        get() = savedStateHandle[KEY_LOADED_HABIT_ID]
        set(value) {
            savedStateHandle[KEY_LOADED_HABIT_ID] = value
        }

    private val _form = MutableStateFlow(
        HabitFormUi(
            id = savedStateHandle[KEY_ID] ?: 0L,
            title = savedStateHandle[KEY_TITLE] ?: "",
            description = savedStateHandle[KEY_DESCRIPTION] ?: "",
            startTimeMillis = savedStateHandle[KEY_START_TIME] ?: nowProvider().also {
                savedStateHandle[KEY_START_TIME] = it
            },
            isEditMode = savedStateHandle[KEY_IS_EDIT] ?: false,
            isSaved = false,
        ),
    )
    val form: StateFlow<HabitFormUi> = _form.asStateFlow()

    fun onTitleChange(value: String) {
        savedStateHandle[KEY_TITLE] = value
        _form.update { it.copy(title = value) }
    }

    fun onDescriptionChange(value: String) {
        savedStateHandle[KEY_DESCRIPTION] = value
        _form.update { it.copy(description = value) }
    }

    fun onStartDateChange(millis: Long) {
        savedStateHandle[KEY_START_TIME] = millis
        _form.update { it.copy(startTimeMillis = millis) }
    }

    fun getHabitById(id: Long) {
        if (loadedHabitId == id) return
        loadedHabitId = id
        viewModelScope.launch {
            val loaded = getHabitByIdUseCase(id) ?: return@launch
            savedStateHandle[KEY_ID] = loaded.id
            savedStateHandle[KEY_TITLE] = loaded.title
            savedStateHandle[KEY_DESCRIPTION] = loaded.description
            savedStateHandle[KEY_START_TIME] = loaded.startTimeMillis
            savedStateHandle[KEY_IS_EDIT] = true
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
        viewModelScope.launch {
            val current = _form.value
            val trimmedTitle = current.title.trim()
            if (trimmedTitle.isEmpty() || current.startTimeMillis > nowProvider()) {
                return@launch
            }

            val habitUi = HabitUi(
                id = current.id,
                title = trimmedTitle,
                description = current.description.trim(),
                startTimeMillis = current.startTimeMillis,
            )
            if (current.isEditMode) {
                updateHabitUseCase(habitUi)
            } else {
                addHabitUseCase(habitUi)
            }
            _form.update { it.copy(isSaved = true) }
        }
    }

    companion object {
        private const val KEY_LOADED_HABIT_ID = "form_loaded_habit_id"
        private const val KEY_ID = "form_id"
        private const val KEY_TITLE = "form_title"
        private const val KEY_DESCRIPTION = "form_description"
        private const val KEY_START_TIME = "form_start_time"
        private const val KEY_IS_EDIT = "form_is_edit"
    }
}
