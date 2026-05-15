package ru.jcdesign.login

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.jcdesign.habitimer.ui.theme.Typography

@Composable
fun SetPinScreen(
    viewModel: PinViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    var pin by remember { mutableStateOf("") }

    val title = when (state) {
        is PinScreenState.Setup -> "Create PIN"
        is PinScreenState.Confirm, is PinScreenState.Mismatch -> "Confirm PIN"
        else -> ""
    }

    val buttonText = when (state) {
        is PinScreenState.Setup -> "Next"
        is PinScreenState.Confirm -> "Confirm"
        is PinScreenState.Mismatch -> "Try again"
        else -> ""
    }

    val errorMessage = (state as? PinScreenState.Mismatch)?.message

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            modifier = Modifier.padding(top = 180.dp),
            text = "HabiTimer",
            style = Typography.titleLarge,
            textAlign = TextAlign.Center
        )

        Text(
            text = "\u201CYour Habits in an App with just one Tap\u201D",
            style = Typography.titleSmall
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = title,
            style = Typography.bodyLarge
        )

        Spacer(modifier = Modifier.padding(vertical = 16.dp))

        OutlinedTextField(
            value = pin,
            onValueChange = { if (it.length <= 6) pin = it },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 75.dp)
        )

        if (errorMessage != null) {
            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 127.dp)
                .padding(horizontal = 75.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            contentPadding = PaddingValues(vertical = 18.dp),
            enabled = pin.length >= 4,
            onClick = {
                when (state) {
                    is PinScreenState.Setup -> viewModel.onNewPinEntered(pin)
                    is PinScreenState.Confirm -> viewModel.onPinConfirmed(pin)
                    is PinScreenState.Mismatch -> {
                        viewModel.clearError()
                        pin = ""
                    }
                    else -> {}
                }
            }
        ) {
            Text(
                text = buttonText,
                style = Typography.bodySmall
            )
        }
    }
}
