package ru.jcdesign.habitimer.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.jcdesign.habitimer.R
import ru.jcdesign.habitimer.ui.components.ChronoMicroLabel
import ru.jcdesign.habitimer.ui.components.ChronoWatchEmblem
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme

private const val PLACEHOLDER_MAX_WIDTH_DP = 360

@Composable
internal fun DetailPaneContainer(
    showStartDivider: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = HabiTimerTheme.colors
    Row(modifier = modifier.fillMaxSize()) {
        if (showStartDivider) {
            VerticalDivider(
                modifier = Modifier.fillMaxHeight(),
                thickness = 1.dp,
                color = colors.border,
            )
        }
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            content()
        }
    }
}

@Composable
internal fun HabitDetailPlaceholder(
    showStartDivider: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = HabiTimerTheme.colors
    DetailPaneContainer(
        showStartDivider = showStartDivider,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = PLACEHOLDER_MAX_WIDTH_DP.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                ChronoWatchEmblem {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                ChronoMicroLabel(
                    text = stringResource(R.string.detail_placeholder_label),
                    color = colors.accentText,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.detail_placeholder_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.text,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.detail_placeholder_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Preview(name = "Light", widthDp = 640, heightDp = 800)
@Preview(
    name = "Dark",
    widthDp = 640,
    heightDp = 800,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun HabitDetailPlaceholderPreview() {
    HabiTimerTheme {
        HabitDetailPlaceholder(showStartDivider = true)
    }
}
