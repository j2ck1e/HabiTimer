package ru.jcdesign.login.screens

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.jcdesign.login.PinScreenState
import ru.jcdesign.login.PinViewModel

private val TAG = "Pin"

@Composable
fun SetPinScreen(
    viewModel: PinViewModel = viewModel(),
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()

    Log.i(TAG, "SetPinScreen: $state")

    PinLockScreen(
        modifier = modifier,
        state = state,
        onPinCompleted = { pin ->
            when (state) {
                is PinScreenState.Setup -> viewModel.onNewPinEntered(pin)
                is PinScreenState.Confirm -> viewModel.onPinConfirmed(pin)
                is PinScreenState.Mismatch -> {
                    viewModel.clearError()
                    viewModel.onPinConfirmed(pin)
                }

                is PinScreenState.Enter, is PinScreenState.WrongPin -> {
                    viewModel.clearError()
                    viewModel.onPinEntered(pin)
                }

                is PinScreenState.Success -> {}
            }
        },
    )
}
