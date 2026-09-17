package ru.jcdesign.habits.login

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import ru.jcdesign.security.PinRepository
import ru.jcdesign.security.PinStorage

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class PinViewModelTest {
    @Test
    fun threeWrongAttemptsStartLockout() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val storage = FakeStorage()
        val repository = PinRepository(storage)
        repository.savePin("1234")
        val viewModel = PinViewModel(repository)

        viewModel.onPinEntered("0000")
        viewModel.onPinEntered("0000")
        viewModel.onPinEntered("0000")

        assertTrue(viewModel.state.value is PinScreenState.Locked)
        Dispatchers.resetMain()
    }

    private class FakeStorage : PinStorage {
        private val values = mutableMapOf<String, String>()
        override fun save(key: String, value: String) { values[key] = value }
        override fun get(key: String): String? = values[key]
        override fun remove(key: String) { values.remove(key) }
        override fun contains(key: String): Boolean = key in values
    }
}
