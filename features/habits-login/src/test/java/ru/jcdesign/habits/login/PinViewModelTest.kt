package ru.jcdesign.habits.login

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.jcdesign.security.PinRepository
import ru.jcdesign.security.PinStorage

@OptIn(ExperimentalCoroutinesApi::class)
class PinViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun threeWrongAttemptsStartLockoutAndPersistAcrossRecreation() = runTest(testDispatcher) {
        val storage = FakeStorage()
        val repository = PinRepository(storage)
        repository.savePin("1234")
        val viewModel = PinViewModel(repository, testDispatcher)
        runCurrent()

        viewModel.onPinEntered("0000")
        runCurrent()
        assertEquals(PinScreenState.WrongPin, viewModel.state.value)

        viewModel.onPinEntered("0000")
        runCurrent()
        assertEquals(PinScreenState.WrongPin, viewModel.state.value)

        viewModel.onPinEntered("0000")
        runCurrent()
        assertTrue(viewModel.state.value is PinScreenState.Locked)

        // New ViewModel instance simulates app restart while still locked out
        val recreated = PinViewModel(PinRepository(storage), testDispatcher)
        runCurrent()
        assertTrue(recreated.state.value is PinScreenState.Locked)

        advanceUntilIdle()
        assertEquals(PinScreenState.Enter, viewModel.state.value)
        assertEquals(PinScreenState.Enter, recreated.state.value)
    }

    @Test
    fun setupAndConfirmPinSavesAndEmitsNavigationEvent() = runTest(testDispatcher) {
        val storage = FakeStorage()
        val repository = PinRepository(storage)
        val viewModel = PinViewModel(repository, testDispatcher)
        runCurrent()
        assertEquals(PinScreenState.Setup, viewModel.state.value)

        viewModel.onNewPinEntered("5678")
        assertEquals(PinScreenState.Confirm, viewModel.state.value)

        viewModel.onPinConfirmed("0000")
        assertEquals(PinScreenState.Mismatch, viewModel.state.value)

        viewModel.clearError()
        assertEquals(PinScreenState.Confirm, viewModel.state.value)

        viewModel.onPinConfirmed("5678")
        runCurrent()
        assertEquals(PinScreenState.Success, viewModel.state.value)
        assertEquals(PinEvent.NavigateToDashboard, viewModel.events.first())
        assertTrue(repository.verifyPin("5678"))
    }

    private class FakeStorage : PinStorage {
        private val values = mutableMapOf<String, String>()
        override fun save(key: String, value: String) {
            values[key] = value
        }

        override fun get(key: String): String? = values[key]
        override fun remove(key: String) {
            values.remove(key)
        }

        override fun contains(key: String): Boolean = key in values
    }
}
