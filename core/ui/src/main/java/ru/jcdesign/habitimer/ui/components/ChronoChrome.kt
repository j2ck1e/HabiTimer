package ru.jcdesign.habitimer.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme

private const val DISABLED_ACTION_ALPHA = 0.45f
private const val PILL_BORDER_ALPHA = 0.35f
private const val TOP_BAR_SIDE_INSET_DP = 56

@Composable
fun ChronoMicroLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = HabiTimerTheme.colors.muted,
    textAlign: TextAlign = TextAlign.Start,
) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        textAlign = textAlign,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun ChronoTopBar(
    modifier: Modifier = Modifier,
    leadingAction: (@Composable () -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    centerContent: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
    ) {
        if (leadingAction != null) {
            Box(modifier = Modifier.align(Alignment.CenterStart)) {
                leadingAction()
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = TOP_BAR_SIDE_INSET_DP.dp),
            contentAlignment = Alignment.Center,
        ) {
            centerContent()
        }
        if (trailingAction != null) {
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                trailingAction()
            }
        }
    }
}

@Composable
fun ChronoCircleIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color = HabiTimerTheme.colors.border,
    content: @Composable () -> Unit,
) {
    val colors = HabiTimerTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        shape = CircleShape,
        color = colors.surface,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
fun ChronoActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = HabiTimerTheme.colors
    val elevation = if (colors.isDark) 2.dp else 2.dp

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(54.dp)
            .alpha(if (enabled) 1f else DISABLED_ACTION_ALPHA),
        shape = CircleShape,
        color = colors.actionContainer,
        contentColor = colors.actionContent,
        border = BorderStroke(1.dp, colors.actionBorder),
        shadowElevation = if (enabled) elevation else 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.actionContent,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ChronoBadgePill(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = HabiTimerTheme.colors
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(colors.accentSoft)
            .border(1.dp, colors.accent.copy(alpha = PILL_BORDER_ALPHA), CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.accentText,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
