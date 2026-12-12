package ru.jcdesign.habitimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dagger.hilt.android.AndroidEntryPoint
import ru.jcdesign.habitimer.about.AboutScreen
import ru.jcdesign.habitimer.navigation.DetailPaneContainer
import ru.jcdesign.habitimer.navigation.HabitDetailPlaceholder
import ru.jcdesign.habitimer.navigation.HabitsNavigator
import ru.jcdesign.habitimer.navigation.Screens
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habits.dashboard.screens.DashboardActions
import ru.jcdesign.habits.dashboard.screens.DashboardScreen
import ru.jcdesign.habits.form.screens.DetailHabitScreen
import ru.jcdesign.habits.form.screens.DetailScreenActions
import ru.jcdesign.habits.form.screens.HabitFormScreen
import ru.jcdesign.habits.login.screens.SetPinScreen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HabiTimerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                ) { innerPadding ->
                    HabitsNavDisplay(
                        modifier = Modifier
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding),
                        onExitClick = ::finishAndRemoveTask,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun HabitsNavDisplay(
    modifier: Modifier = Modifier,
    onExitClick: () -> Unit,
) {
    val backStack = rememberNavBackStack(Screens.PinScreen)
    val navigator = remember(backStack) { HabitsNavigator(backStack) }

    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val directive = remember(windowAdaptiveInfo) {
        calculatePaneScaffoldDirective(windowAdaptiveInfo)
            .copy(horizontalPartitionSpacerSize = 0.dp)
    }
    val isMultiPane = directive.maxHorizontalPartitions > 1
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(directive = directive)

    NavDisplay(
        backStack = backStack,
        onBack = navigator::goBack,
        modifier = modifier.fillMaxSize(),
        sceneStrategies = listOf(listDetailStrategy),
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = habitsEntryProvider(
            navigator = navigator,
            isMultiPane = isMultiPane,
            onExitClick = onExitClick,
        ),
    )
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun habitsEntryProvider(
    navigator: HabitsNavigator,
    isMultiPane: Boolean,
    onExitClick: () -> Unit,
): (NavKey) -> NavEntry<NavKey> = entryProvider {
    entry<Screens.PinScreen> {
        SetPinScreen(
            onNavigateToDashboard = navigator::onPinVerified,
            onExitClick = onExitClick,
        )
    }
    entry<Screens.DashBoardScreen>(
        metadata = ListDetailSceneStrategy.listPane(
            detailPlaceholder = {
                HabitDetailPlaceholder(showStartDivider = isMultiPane)
            },
        ),
    ) {
        DashboardScreen(
            selectedHabitId = if (isMultiPane) navigator.selectedHabitId() else null,
            actions = DashboardActions(
                onAddHabitClick = navigator::openAddHabit,
                onItemClick = navigator::openHabitDetails,
                onAboutClick = navigator::openAbout,
            ),
        )
    }
    registerHabitDetailEntries(navigator = navigator, isMultiPane = isMultiPane)
    entry<Screens.AboutScreen> {
        AboutScreen(onBackClick = navigator::goBack)
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun EntryProviderScope<NavKey>.registerHabitDetailEntries(
    navigator: HabitsNavigator,
    isMultiPane: Boolean,
) {
    entry<Screens.AddHabitScreen>(metadata = ListDetailSceneStrategy.detailPane()) {
        DetailPaneContainer(showStartDivider = isMultiPane) {
            HabitFormScreen(onBackClick = navigator::goBack, onSaved = navigator::goBack)
        }
    }
    entry<Screens.HabitDetailsScreen>(metadata = ListDetailSceneStrategy.detailPane()) { key ->
        DetailPaneContainer(showStartDivider = isMultiPane) {
            DetailHabitScreen(
                habitId = key.habitId,
                actions = DetailScreenActions(
                    onBackClick = navigator::goBack,
                    onEditClick = { navigator.openEditHabit(key.habitId) },
                    onRemoved = { navigator.onHabitRemoved(key.habitId) },
                    showBackButton = !isMultiPane,
                ),
            )
        }
    }
    entry<Screens.EditHabitScreen>(metadata = ListDetailSceneStrategy.detailPane()) { key ->
        DetailPaneContainer(showStartDivider = isMultiPane) {
            HabitFormScreen(
                habitId = key.habitId,
                onBackClick = navigator::goBack,
                onSaved = navigator::goBack,
            )
        }
    }
}
