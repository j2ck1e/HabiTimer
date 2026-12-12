package ru.jcdesign.habits.dashboard.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import ru.jcdesign.habitimer.ui.components.ChronoActionButton
import ru.jcdesign.habitimer.ui.components.ChronoCircleIconButton
import ru.jcdesign.habitimer.ui.components.ChronoMicroLabel
import ru.jcdesign.habitimer.ui.components.ChronoTopBar
import ru.jcdesign.habitimer.ui.components.ChronoWatchEmblem
import ru.jcdesign.habitimer.ui.preview.FormFactorPreviews
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habits.common.HabitUi
import ru.jcdesign.habits.dashboard.DashboardUiState
import ru.jcdesign.habits.dashboard.DashboardViewModel
import ru.jcdesign.habits.dashboard.R

private const val PREVIEW_DAY_MILLIS = 24L * 60 * 60 * 1000L
private const val PREVIEW_LEADER_DAYS = 42L
private const val PREVIEW_SECOND_DAYS = 19L
private const val PREVIEW_THIRD_DAYS = 11L
private const val CLOCK_TICK_MILLIS = 1_000L
private const val GRID_MIN_CELL_DP = 300
private const val MAX_DASHBOARD_WIDTH_DP = 1040
private const val TWO_PANE_MIN_WIDTH_DP = 840
private const val LEADER_PANE_WEIGHT = 0.4f
private const val OTHERS_PANE_WEIGHT = 0.6f
private const val MAX_SINGLE_LEADER_WIDTH_DP = 560

@FormFactorPreviews
@Composable
private fun DashboardScreenPreview() {
    val now = System.currentTimeMillis()
    HabiTimerTheme {
        DashboardContent(
            state = DashboardUiState.Content(
                listOf(
                    HabitUi(
                        id = 1,
                        title = "Без кофеина",
                        description = "Только травяной чай",
                        startTimeMillis = now - PREVIEW_LEADER_DAYS * PREVIEW_DAY_MILLIS,
                    ),
                    HabitUi(
                        id = 2,
                        title = "Без сахара",
                        description = "Никаких сладостей",
                        startTimeMillis = now - PREVIEW_SECOND_DAYS * PREVIEW_DAY_MILLIS,
                    ),
                    HabitUi(
                        id = 3,
                        title = "Утренняя пробежка",
                        description = "5 км в парке",
                        startTimeMillis = now - PREVIEW_THIRD_DAYS * PREVIEW_DAY_MILLIS,
                    ),
                ),
            ),
            onAddHabitClick = {},
            onItemClick = {},
            onAboutClick = {},
        )
    }
}

@FormFactorPreviews
@Composable
private fun DashboardEmptyPreview() {
    HabiTimerTheme {
        DashboardContent(
            state = DashboardUiState.Empty,
            onAddHabitClick = {},
            onItemClick = {},
            onAboutClick = {},
        )
    }
}

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
    onAddHabitClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    onAboutClick: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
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
    val colors = HabiTimerTheme.colors
    val habitsCount = (state as? DashboardUiState.Content)?.habitUis?.size ?: 0
    val lifecycleOwner = LocalLifecycleOwner.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(lifecycleOwner, habitsCount > 0) {
        if (habitsCount > 0) {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    nowMillis = System.currentTimeMillis()
                    delay(CLOCK_TICK_MILLIS)
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize().background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isWide = maxWidth >= TWO_PANE_MIN_WIDTH_DP.dp
        val buttonAlignment = if (isWide) Alignment.BottomEnd else Alignment.BottomCenter

        Box(modifier = Modifier.widthIn(max = MAX_DASHBOARD_WIDTH_DP.dp).fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                DashboardHeader(onAboutClick = onAboutClick)
                DashboardBody(
                    state = state,
                    nowMillis = nowMillis,
                    isWide = isWide,
                    onAddHabitClick = onAddHabitClick,
                    onItemClick = onItemClick,
                    modifier = Modifier.weight(1f),
                )
            }

            ChronoActionButton(
                text = stringResource(R.string.dashboard_new_habit),
                onClick = onAddHabitClick,
                modifier = Modifier.align(buttonAlignment).padding(16.dp),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        tint = colors.actionIcon,
                        modifier = Modifier.size(20.dp),
                    )
                },
            )
        }
    }
}

@Composable
private fun DashboardHeader(
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = HabiTimerTheme.colors

    ChronoTopBar(
        modifier = modifier.padding(top = 16.dp, bottom = 16.dp),
        trailingAction = {
            ChronoCircleIconButton(onClick = onAboutClick) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = stringResource(R.string.dashboard_about),
                    tint = colors.text,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
    ) {
        Text(
            text = stringResource(R.string.dashboard_app_title),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.text,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DashboardBody(
    state: DashboardUiState,
    nowMillis: Long,
    isWide: Boolean,
    onAddHabitClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = HabiTimerTheme.colors
    when (state) {
        DashboardUiState.Loading -> Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = colors.accent)
        }

        DashboardUiState.Error -> Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.dashboard_error),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(24.dp),
            )
        }

        DashboardUiState.Empty -> EmptyHabitsPlaceholder(
            onAddHabitClick = onAddHabitClick,
            modifier = modifier,
        )

        is DashboardUiState.Content -> DashboardHabitsContent(
            habits = state.habitUis,
            nowMillis = nowMillis,
            isWide = isWide,
            onItemClick = onItemClick,
            modifier = modifier,
        )
    }
}

@Composable
private fun DashboardHabitsContent(
    habits: List<HabitUi>,
    nowMillis: Long,
    isWide: Boolean,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val leader = remember(habits) { habits.minByOrNull { it.startTimeMillis } }
    val others = remember(habits, leader) {
        habits.filter { it.id != leader?.id }
    }

    if (isWide && leader != null && others.isNotEmpty()) {
        DashboardTwoPaneHabits(
            habitsCount = habits.size,
            leader = leader,
            others = others,
            nowMillis = nowMillis,
            onItemClick = onItemClick,
            modifier = modifier,
        )
    } else if (isWide && leader != null) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = MAX_SINGLE_LEADER_WIDTH_DP.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ChronoMicroLabel(
                    text = stringResource(R.string.dashboard_chrono_active_count, habits.size),
                    color = HabiTimerTheme.colors.accentText,
                )
                HeroHabitCard(
                    habit = leader,
                    nowMillis = nowMillis,
                    onClick = { onItemClick(leader.id) },
                )
            }
        }
    } else {
        DashboardHabitsGrid(
            habitsCount = habits.size,
            leader = leader,
            others = others,
            nowMillis = nowMillis,
            onItemClick = onItemClick,
            modifier = modifier,
        )
    }
}

@Composable
private fun DashboardTwoPaneHabits(
    habitsCount: Int,
    leader: HabitUi,
    others: List<HabitUi>,
    nowMillis: Long,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(LEADER_PANE_WEIGHT)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ChronoMicroLabel(
                text = stringResource(R.string.dashboard_chrono_active_count, habitsCount),
                color = HabiTimerTheme.colors.accentText,
            )
            HeroHabitCard(
                habit = leader,
                nowMillis = nowMillis,
                onClick = { onItemClick(leader.id) },
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = GRID_MIN_CELL_DP.dp),
            modifier = Modifier
                .weight(OTHERS_PANE_WEIGHT)
                .fillMaxHeight(),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "others_header", span = { GridItemSpan(maxLineSpan) }) {
                ChronoMicroLabel(text = stringResource(R.string.dashboard_other_habits))
            }
            items(items = others, key = { it.id }) { habit ->
                HabitCard(
                    habit = habit,
                    nowMillis = nowMillis,
                    onClick = { onItemClick(habit.id) },
                )
            }
        }
    }
}

@Composable
private fun DashboardHabitsGrid(
    habitsCount: Int,
    leader: HabitUi?,
    others: List<HabitUi>,
    nowMillis: Long,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = GRID_MIN_CELL_DP.dp),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leader != null) {
            item(key = "chrono_active_header", span = { GridItemSpan(maxLineSpan) }) {
                ChronoMicroLabel(
                    text = stringResource(R.string.dashboard_chrono_active_count, habitsCount),
                    color = HabiTimerTheme.colors.accentText,
                )
            }
            item(key = "leader_${leader.id}", span = { GridItemSpan(maxLineSpan) }) {
                HeroHabitCard(
                    habit = leader,
                    nowMillis = nowMillis,
                    onClick = { onItemClick(leader.id) },
                )
            }
        }
        if (others.isNotEmpty()) {
            item(key = "others_header", span = { GridItemSpan(maxLineSpan) }) {
                ChronoMicroLabel(
                    text = stringResource(R.string.dashboard_other_habits),
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            items(items = others, key = { it.id }) { habit ->
                HabitCard(
                    habit = habit,
                    nowMillis = nowMillis,
                    onClick = { onItemClick(habit.id) },
                )
            }
        }
    }
}

@Composable
private fun EmptyHabitsPlaceholder(
    onAddHabitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = HabiTimerTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 72.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            ChronoWatchEmblem(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onAddHabitClick),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = stringResource(R.string.dashboard_add_habit),
                    tint = colors.accent,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.dashboard_empty_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.text,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.dashboard_empty_message),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
                textAlign = TextAlign.Center,
            )
        }
    }
}
