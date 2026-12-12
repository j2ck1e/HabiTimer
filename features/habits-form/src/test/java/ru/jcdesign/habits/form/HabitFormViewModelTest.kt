package ru.jcdesign.habits.form

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.jcdesign.habits.HabitsRepository
import ru.jcdesign.habits.database.HabitsDatabase
import ru.jcdesign.habits.database.dao.HabitsDao
import ru.jcdesign.habits.database.models.HabitDBO

@OptIn(ExperimentalCoroutinesApi::class)
class HabitFormViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private val dao = FakeHabitsDao()
    private val repository = HabitsRepository(HabitsDatabase(dao))
    private var nowMillis = 1_000_000L

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): HabitFormViewModel = HabitFormViewModel(
        addHabitUseCase = AddHabitUseCase(repository),
        getHabitByIdUseCase = GetHabitByIdUseCase(repository),
        updateHabitUseCase = UpdateHabitUseCase(repository),
        nowProvider = { nowMillis },
    )

    @Test
    fun saveHabitTrimsFieldsAndBlocksBlankOrFutureStart() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.onTitleChange("   ")
        viewModel.saveHabit()
        advanceUntilIdle()
        assertFalse(viewModel.form.value.isSaved)
        assertTrue(dao.items.isEmpty())

        viewModel.onTitleChange("  Reading  ")
        viewModel.onDescriptionChange("  30 min  ")
        viewModel.onStartDateChange(nowMillis + 60_000L)
        viewModel.saveHabit()
        advanceUntilIdle()
        assertFalse(viewModel.form.value.isSaved)

        viewModel.onStartDateChange(nowMillis - 10_000L)
        viewModel.saveHabit()
        advanceUntilIdle()
        assertTrue(viewModel.form.value.isSaved)
        assertEquals(1, dao.items.size)
        assertEquals("Reading", dao.items.first().title)
        assertEquals("30 min", dao.items.first().description)
    }

    @Test
    fun repeatedGetHabitByIdDoesNotOverwriteUnsavedUserEdits() = runTest(testDispatcher) {
        dao.items.add(HabitDBO(id = 42L, title = "Old", description = "Desc", startTimeMillis = 500_000L))
        val viewModel = createViewModel()

        viewModel.getHabitById(42L)
        advanceUntilIdle()
        assertEquals("Old", viewModel.form.value.title)
        assertTrue(viewModel.form.value.isEditMode)

        viewModel.onTitleChange("Edited Title")
        // Simulate recomposition / config change triggering LaunchedEffect(habitId) again
        viewModel.getHabitById(42L)
        advanceUntilIdle()

        assertEquals("Edited Title", viewModel.form.value.title)
    }

    @Test
    fun missingHabitIdDoesNotCrash() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.getHabitById(999L)
        advanceUntilIdle()

        assertFalse(viewModel.form.value.isEditMode)
    }
}

internal class FakeHabitsDao : HabitsDao {
    val items = mutableListOf<HabitDBO>()
    private val flow = MutableStateFlow<List<HabitDBO>>(emptyList())

    override fun getAll(): Flow<List<HabitDBO>> = flow

    override suspend fun getById(id: Long): HabitDBO? = items.find { it.id == id }

    override suspend fun insert(habit: HabitDBO) {
        val nextId = if (habit.id == 0L) (items.maxOfOrNull { it.id } ?: 0L) + 1L else habit.id
        items.add(habit.copy(id = nextId))
        flow.value = items.toList()
    }

    override suspend fun update(habit: HabitDBO) {
        val index = items.indexOfFirst { it.id == habit.id }
        if (index >= 0) {
            items[index] = habit
            flow.value = items.toList()
        }
    }

    override suspend fun remove(habit: HabitDBO) {
        items.removeAll { it.id == habit.id }
        flow.value = items.toList()
    }

    override suspend fun clean() {
        items.clear()
        flow.value = emptyList()
    }
}
