package ru.jcdesign.habits.login.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.jcdesign.habits.login.PinScreenState
import ru.jcdesign.habits.login.PinViewModel

@Composable
fun SetPinScreen(
    modifier: Modifier = Modifier,
    viewModel: PinViewModel = hiltViewModel(),
    onNavigateToDashboard: () -> Unit = {},
    onExitClick: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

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

                is PinScreenState.Loading, is PinScreenState.Locked, is PinScreenState.Success -> Unit
            }
        },
        onExitClick = onExitClick,
    )
}
