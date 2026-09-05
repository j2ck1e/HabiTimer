package ru.jcdesign.habits.login.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import ru.jcdesign.habits.login.PinScreenState
import ru.jcdesign.habits.login.PinViewModel

@Composable
fun SetPinScreen(
    viewModel: PinViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
    onNavigateToDashboard: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { onNavigateToDashboard() }
    }

    PinLockScreen(
        modifier = modifier,
        state = state,
        onPinCompleted = { pin ->
            when (state) {
                is PinScreenState.Setup -> viewModel.onNewPinEntered(pin)
                is PinScreenState.Confirm, is PinScreenState.Mismatch -> {
                    viewModel.clearError()
                    viewModel.onPinConfirmed(pin)
                }

                is PinScreenState.Enter, is PinScreenState.WrongPin -> {
                    viewModel.clearError()
                    viewModel.onPinEntered(pin)
                }

                is PinScreenState.Locked, is PinScreenState.Success -> {}
            }
        },
    )
}
