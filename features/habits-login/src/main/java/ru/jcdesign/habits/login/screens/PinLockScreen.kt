package ru.jcdesign.habits.login.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.jcdesign.habitimer.ui.components.ChronoMicroLabel
import ru.jcdesign.habitimer.ui.components.ChronoWatchEmblem
import ru.jcdesign.habitimer.ui.preview.FormFactorPreviews
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habits.login.PinScreenState
import ru.jcdesign.login.R

private const val DISABLED_ALPHA = 0.4f
private const val PRESSED_SCALE = 0.9f
private const val PRESS_ANIM_DURATION_MS = 100
private const val PIN_PAD_COLUMNS = 3
private const val DELETE_KEY = "delete"
private const val EXIT_KEY = "exit"
private const val TWO_PANE_MIN_WIDTH_DP = 600
private const val WIDE_TABLET_MIN_WIDTH_DP = 840
private const val COMPACT_HEIGHT_DP = 560
private const val ULTRA_COMPACT_HEIGHT_DP = 420
private const val MAX_TWO_PANE_WIDTH_DP = 880
private const val KEY_SIZE_DEFAULT_DP = 72
private const val KEY_SIZE_COMPACT_DP = 60
private const val KEY_ROW_SPACING_DEFAULT_DP = 16
private const val KEY_ROW_SPACING_COMPACT_DP = 10
private const val KEY_COL_SPACING_DEFAULT_DP = 24
private const val KEY_COL_SPACING_COMPACT_DP = 18

private data class PinPadMetrics(
    val keySize: Dp,
    val rowSpacing: Dp,
    val colSpacing: Dp,
)

@FormFactorPreviews
@Composable
private fun PinLockScreenPreview() {
    HabiTimerTheme {
        PinLockScreen(
            state = PinScreenState.Enter,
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
    onExitClick: () -> Unit = {},
) {
    val colors = HabiTimerTheme.colors
    var pin by rememberSaveable { mutableStateOf("") }
    val stateKey = state::class.java.name
    var lastStateKey by rememberSaveable { mutableStateOf(stateKey) }

    LaunchedEffect(stateKey) {
        if (lastStateKey != stateKey) {
            lastStateKey = stateKey
            pin = ""
        }
    }

    val title = pinTitleText(state)
    val errorMessage = pinErrorText(state)
    val padEnabled = state !is PinScreenState.Locked &&
        state !is PinScreenState.Loading &&
        state !is PinScreenState.Success
    val handleNumberClick: (String) -> Unit = { number ->
        if (pin.length < pinLength) {
            pin += number
            if (pin.length == pinLength) onPinCompleted(pin)
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize().background(colors.background).padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        val useTwoPane = maxWidth >= TWO_PANE_MIN_WIDTH_DP.dp &&
            (maxHeight < COMPACT_HEIGHT_DP.dp || maxWidth >= WIDE_TABLET_MIN_WIDTH_DP.dp)
        val compact = maxHeight < ULTRA_COMPACT_HEIGHT_DP.dp
        val metrics = PinPadMetrics(
            keySize = if (compact) KEY_SIZE_COMPACT_DP.dp else KEY_SIZE_DEFAULT_DP.dp,
            rowSpacing = if (compact) KEY_ROW_SPACING_COMPACT_DP.dp else KEY_ROW_SPACING_DEFAULT_DP.dp,
            colSpacing = if (compact) KEY_COL_SPACING_COMPACT_DP.dp else KEY_COL_SPACING_DEFAULT_DP.dp,
        )
        val exitEnabled = state !is PinScreenState.Success
        val onDelete = { pin = pin.dropLast(1) }

        if (useTwoPane) {
            PinTwoPaneLayout(
                title, errorMessage, pin, pinLength, padEnabled, exitEnabled,
                metrics, handleNumberClick, onDelete, onExitClick,
            )
        } else {
            PinSinglePaneLayout(
                title, errorMessage, pin, pinLength, padEnabled, exitEnabled,
                metrics, handleNumberClick, onDelete, onExitClick,
            )
        }
    }
}

@Composable
private fun PinSinglePaneLayout(
    title: String,
    errorMessage: String?,
    pin: String,
    pinLength: Int,
    padEnabled: Boolean,
    exitEnabled: Boolean,
    metrics: PinPadMetrics,
    onNumberClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onExitClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically),
    ) {
        PinHeaderSection(title = title, errorMessage = errorMessage, pin = pin, pinLength = pinLength)
        PinPad(
            enabled = padEnabled,
            exitEnabled = exitEnabled,
            metrics = metrics,
            onNumberClick = onNumberClick,
            onDeleteClick = onDeleteClick,
            onExitClick = onExitClick,
        )
    }
}

@Composable
private fun PinTwoPaneLayout(
    title: String,
    errorMessage: String?,
    pin: String,
    pinLength: Int,
    padEnabled: Boolean,
    exitEnabled: Boolean,
    metrics: PinPadMetrics,
    onNumberClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onExitClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .widthIn(max = MAX_TWO_PANE_WIDTH_DP.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PinHeaderSection(title = title, errorMessage = errorMessage, pin = pin, pinLength = pinLength)
        }
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            PinPad(
                enabled = padEnabled,
                exitEnabled = exitEnabled,
                metrics = metrics,
                onNumberClick = onNumberClick,
                onDeleteClick = onDeleteClick,
                onExitClick = onExitClick,
            )
        }
    }
}

@Composable
private fun PinHeaderSection(
    title: String,
    errorMessage: String?,
    pin: String,
    pinLength: Int,
) {
    val colors = HabiTimerTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ChronoWatchEmblem {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        ChronoMicroLabel(text = stringResource(R.string.pin_brand_subtitle))
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.text,
            maxLines = 1,
            softWrap = false,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = errorMessage.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = colors.danger,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
        Spacer(modifier = Modifier.height(24.dp))
        PinDots(pin = pin, pinLength = pinLength)
    }
}

@Composable
private fun pinTitleText(state: PinScreenState): String = when (state) {
    is PinScreenState.Setup -> stringResource(R.string.pin_title_create)
    is PinScreenState.Confirm, is PinScreenState.Mismatch -> stringResource(R.string.pin_title_confirm)
    is PinScreenState.Enter, is PinScreenState.WrongPin, is PinScreenState.Locked ->
        stringResource(R.string.pin_title_enter)
    is PinScreenState.Loading, is PinScreenState.Success -> ""
}

@Composable
private fun pinErrorText(state: PinScreenState): String? = when (state) {
    is PinScreenState.WrongPin -> stringResource(R.string.pin_error_wrong)
    is PinScreenState.Mismatch -> stringResource(R.string.pin_error_mismatch)
    is PinScreenState.Locked -> stringResource(R.string.pin_error_locked, state.secondsLeft)
    else -> null
}

@Composable
private fun PinDots(
    pin: String,
    pinLength: Int,
) {
    val colors = HabiTimerTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        repeat(pinLength) { index ->
            val filled = index < pin.length
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (filled) colors.accentSoft else colors.surface)
                    .border(
                        width = 1.2.dp,
                        color = if (filled) colors.accent else colors.border,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (filled) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(colors.accentText),
                    )
                }
            }
        }
    }
}

@Composable
private fun PinPad(
    enabled: Boolean,
    exitEnabled: Boolean,
    metrics: PinPadMetrics,
    onNumberClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onExitClick: () -> Unit,
) {
    val buttons = listOf(
        "1", "2", "3",
        "4", "5", "6",
        "7", "8", "9",
        EXIT_KEY, "0", DELETE_KEY,
    )

    Column(verticalArrangement = Arrangement.spacedBy(metrics.rowSpacing)) {
        buttons.chunked(size = PIN_PAD_COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(metrics.colSpacing)) {
                row.forEach { item ->
                    val itemEnabled = if (item == EXIT_KEY) exitEnabled else enabled
                    PinButton(
                        value = item,
                        size = metrics.keySize,
                        enabled = itemEnabled,
                        onClick = {
                            when (item) {
                                DELETE_KEY -> onDeleteClick()
                                EXIT_KEY -> onExitClick()
                                else -> onNumberClick(item)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun PinButton(
    value: String,
    size: Dp,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = HabiTimerTheme.colors
    val isAction = value == DELETE_KEY || value == EXIT_KEY
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) PRESSED_SCALE else 1f,
        animationSpec = tween(PRESS_ANIM_DURATION_MS),
    )

    Surface(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else DISABLED_ALPHA
            },
        shape = CircleShape,
        color = if (isAction) colors.surfaceHigh else colors.surface,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = if (colors.isDark || isAction) 0.dp else 1.dp,
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (value) {
                DELETE_KEY -> {
                    Icon(
                        painter = painterResource(R.drawable.ic_backspace),
                        contentDescription = stringResource(R.string.pin_delete_digit),
                        tint = colors.muted,
                    )
                }
                EXIT_KEY -> {
                    Icon(
                        painter = painterResource(R.drawable.ic_exit),
                        contentDescription = stringResource(R.string.pin_exit_app),
                        tint = colors.muted,
                    )
                }
                else -> {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.text,
                    )
                }
            }
        }
    }
}
