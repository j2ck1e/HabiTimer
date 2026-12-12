package ru.jcdesign.habits.form

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.jcdesign.habits.HabitsRepository
import ru.jcdesign.habits.database.HabitsDatabase
import ru.jcdesign.habits.database.models.HabitDBO

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private val dao = FakeHabitsDao()
    private val repository = HabitsRepository(HabitsDatabase(dao))

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): DetailViewModel = DetailViewModel(
        getHabitByIdUseCase = GetHabitByIdUseCase(repository),
        removeHabitUseCase = RemoveHabitUseCase(repository),
    )

    @Test
    fun loadMissingHabitEmitsNotFound() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.load(999L)
        advanceUntilIdle()

        assertEquals(DetailUiState.NotFound, viewModel.state.value)
    }

    @Test
    fun loadAndRemoveHabitDeletesAndEmitsEvent() = runTest(testDispatcher) {
        dao.items.add(HabitDBO(id = 7L, title = "Run", description = "5km", startTimeMillis = 123_000L))
        val viewModel = createViewModel()

        viewModel.load(7L)
        advanceUntilIdle()
        val state = viewModel.state.value
        assertTrue(state is DetailUiState.Content)
        assertEquals("Run", (state as DetailUiState.Content).habit.title)

        viewModel.removeHabit()
        advanceUntilIdle()

        assertEquals(DetailEvent.HabitRemoved, viewModel.events.first())
        assertTrue(dao.items.isEmpty())
    }
}
