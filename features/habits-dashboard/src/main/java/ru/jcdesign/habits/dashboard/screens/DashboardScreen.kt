package ru.jcdesign.habits.dashboard.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import ru.jcdesign.habits.common.HabitUi
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habitimer.ui.theme.Typography
import ru.jcdesign.habits.dashboard.DashboardViewModel
import ru.jcdesign.habits.dashboard.DashboardUiState
import ru.jcdesign.habits.dashboard.R

private const val PREVIEW_START_OFFSET_MILLIS = 5 * 24 * 60 * 60 * 1000L
private val APP_TITLE_MAX_FONT_SIZE = 54.sp
private val APP_TITLE_MIN_FONT_SIZE = 24.sp

@Preview(name = "Light Theme")
@Composable
private fun DashboardScreenPreview() {
    HabiTimerTheme(darkTheme = false) {
        DashboardContent(
            state = DashboardUiState.Content(listOf(
                HabitUi(
                    1,
                    "Зарядка",
                    "Каждое утро",
                    System.currentTimeMillis() - PREVIEW_START_OFFSET_MILLIS,
                ),
                HabitUi(
                    2,
                    "Чтение",
                    "30 мин",
                    System.currentTimeMillis() - PREVIEW_START_OFFSET_MILLIS,
                ),
            )),
            onAddHabitClick = { },
            onItemClick = { },
            onAboutClick = { },
        )
    }
}

@Preview(name = "Dark Theme")
@Composable
private fun DashboardScreenDarkPreview() {
    HabiTimerTheme(darkTheme = true) {
        DashboardContent(
            state = DashboardUiState.Content(listOf(
                HabitUi(
                    1,
                    "Зарядка",
                    "Каждое утро",
                    System.currentTimeMillis() - PREVIEW_START_OFFSET_MILLIS,
                ),
                HabitUi(
                    2,
                    "Чтение",
                    "30 мин",
                    System.currentTimeMillis() - PREVIEW_START_OFFSET_MILLIS,
                ),
            )),
            onAddHabitClick = { },
            onItemClick = { },
            onAboutClick = { },
        )
    }
}

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
    onAddHabitClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    onAboutClick: () -> Unit = { },
) {
    val state by viewModel.state.collectAsState()
    DashboardContent(
        state = state,
        onAddHabitClick = onAddHabitClick,
        onItemClick = onItemClick,
        onAboutClick = onAboutClick,
        modifier = modifier,
    )
}

@Composable
private fun DashboardContent(
    state: DashboardUiState,
    onAddHabitClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DashboardHeader(onAboutClick = onAboutClick)
        HabitsPanel(
            state = state,
            onAddHabitClick = onAddHabitClick,
            onItemClick = onItemClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DashboardHeader(
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val titleColor = if (isDark) {
        MaterialTheme.colorScheme.onBackground
    } else {
        MaterialTheme.colorScheme.primary
    }
    val subtitleColor = if (isDark) {
        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
    } else {
        MaterialTheme.colorScheme.onBackground
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            IconButton(
                onClick = onAboutClick,
                modifier = Modifier.padding(end = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = stringResource(R.string.dashboard_about),
                    tint = titleColor
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp)
                .padding(top = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AutoSizeAppTitle(color = titleColor)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.dashboard_tagline),
                style = MaterialTheme.typography.bodySmall,
                color = subtitleColor,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AutoSizeAppTitle(
    color: Color,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val textMeasurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val availableWidth = with(density) { maxWidth.roundToPx() }
        val baseStyle = Typography.titleLarge.copy(fontSize = APP_TITLE_MAX_FONT_SIZE)
        val measuredWidth = textMeasurer.measure(
            text = stringResource(R.string.dashboard_app_title),
            style = baseStyle,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            constraints = Constraints(),
        ).size.width
        val fittedFontSize = if (measuredWidth > availableWidth) {
            (APP_TITLE_MAX_FONT_SIZE.value * availableWidth / measuredWidth)
                .coerceAtLeast(APP_TITLE_MIN_FONT_SIZE.value)
                .sp
        } else {
            APP_TITLE_MAX_FONT_SIZE
        }

        Text(
            text = stringResource(R.string.dashboard_app_title),
            style = baseStyle.copy(fontSize = fittedFontSize),
            color = color,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
        )
    }
}

@Composable
private fun HabitsPanel(
    state: DashboardUiState,
    onAddHabitClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val panelContentColor = if (isDark) {
        MaterialTheme.colorScheme.background
    } else {
        MaterialTheme.colorScheme.onPrimary
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 20.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val habits = (state as? DashboardUiState.Content)?.habitUis.orEmpty()
            HabitsToolbar(
                onAddHabitClick = onAddHabitClick,
                contentColor = panelContentColor,
                habitsCount = habits.size
            )
            Spacer(modifier = Modifier.height(16.dp))
            when (state) {
                DashboardUiState.Loading -> Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = panelContentColor)
                }
                DashboardUiState.Error -> ErrorHabitsPlaceholder(panelContentColor, Modifier.weight(1f))
                DashboardUiState.Empty -> EmptyHabitsPlaceholder(panelContentColor, Modifier.weight(1f))
                is DashboardUiState.Content -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = habits, key = { it.id }) { habit ->
                            HabitCard(habit = habit, onClick = { onItemClick(habit.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorHabitsPlaceholder(contentColor: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.dashboard_error),
            color = contentColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(24.dp),
        )
    }
}

@Composable
private fun HabitsToolbar(
    onAddHabitClick: () -> Unit,
    contentColor: Color,
    habitsCount: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.dashboard_my_habits),
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor
            )
            if (habitsCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(contentColor.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = habitsCount.toString(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = contentColor
                    )
                }
            }
        }
        IconButton(
            onClick = onAddHabitClick,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(contentColor.copy(alpha = 0.14f))
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.dashboard_add_habit),
                tint = contentColor
            )
        }
    }
}

@Composable
private fun EmptyHabitsPlaceholder(
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = contentColor
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.dashboard_empty_title),
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.dashboard_empty_message),
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}
