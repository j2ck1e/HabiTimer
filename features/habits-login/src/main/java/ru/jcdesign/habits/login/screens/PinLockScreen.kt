package ru.jcdesign.habits.login.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.jcdesign.habits.login.PinScreenState


@Preview
@Composable
private fun PinLockScreenPreview() {
    MaterialTheme {
        PinLockScreen(
            state = PinScreenState.Setup,
            onPinCompleted = {},
        )
    }
}


@Composable
fun PinLockScreen(
    modifier: Modifier = Modifier,
    pinLength: Int = 4,
    state: PinScreenState,
    onPinCompleted: (String) -> Unit,
) {
    var pin by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        pin = ""
    }
    val title = when (state) {

        is PinScreenState.Setup -> "Create PIN"
        is PinScreenState.Confirm, is PinScreenState.Mismatch -> "Confirm PIN"
        is PinScreenState.Enter, is PinScreenState.WrongPin -> "Enter PIN"
        is PinScreenState.Success -> ""
    }

    val errorMessage = when (state) {
        is PinScreenState.WrongPin -> state.message
        is PinScreenState.Mismatch -> state.message
        else -> null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
        )

        if (errorMessage != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Spacer(Modifier.height(40.dp))

        PinDots(
            pin = pin,
            pinLength = pinLength,
        )

        Spacer(Modifier.height(48.dp))

        PinPad(
            onNumberClick = { number ->
                if (pin.length < pinLength) {
                    pin += number

                    if (pin.length == pinLength) {
                        onPinCompleted(pin)
                    }
                }
            },
            onDeleteClick = {
                pin = pin.dropLast(1)
            },
        )
    }
}

@Composable
private fun PinDots(
    pin: String,
    pinLength: Int,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        repeat(pinLength) { index ->

            val filled = index < pin.length

            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(
                        if (filled) {
                            MaterialTheme.colorScheme.onBackground
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    )
            )
        }
    }
}

@Composable
private fun PinPad(
    onNumberClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
) {

    val buttons = listOf(
        "1", "2", "3",
        "4", "5", "6",
        "7", "8", "9",
        "", "0", "delete",
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        buttons.chunked(3).forEach { row ->

            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {

                row.forEach { item ->

                    PinButton(
                        value = item,
                        onClick = {
                            when (item) {
                                "delete" -> onDeleteClick()
                                else -> onNumberClick(item)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PinButton(
    value: String,
    onClick: () -> Unit,
) {

    if (value.isEmpty()) {
        Box(Modifier.size(68.dp))
        return
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.85f else 1f,
        animationSpec = tween(100),
    )

    Surface(
        modifier = Modifier
            .size(68.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = CircleShape,
        tonalElevation = 2.dp,
        onClick = onClick,
        color = MaterialTheme.colorScheme.onBackground,
        interactionSource = interactionSource,
    ) {

        Box(
            contentAlignment = Alignment.Center,
        ) {

            when (value) {

                "delete" -> {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.background,
                    )
                }

                else -> {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.background,
                    )
                }
            }
        }
    }
}
