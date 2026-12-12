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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dagger.hilt.android.AndroidEntryPoint
import ru.jcdesign.habitimer.about.AboutScreen
import ru.jcdesign.habitimer.navigation.Screens
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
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
                    HabitsNavHost(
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

@Composable
private fun HabitsNavHost(
    modifier: Modifier = Modifier,
    onExitClick: () -> Unit,
) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screens.PinScreen) {
        composable<Screens.PinScreen> {
            NavPinScreen(
                navController = navController,
                modifier = modifier,
                onExitClick = onExitClick,
            )
        }
        composable<Screens.DashBoardScreen> {
            NavDashboardScreen(navController = navController, modifier = modifier)
        }
        composable<Screens.AddHabitScreen> {
            NavAddHabitScreen(navController = navController, modifier = modifier)
        }
        composable<Screens.HabitDetailsScreen> { entry ->
            val data = entry.toRoute<Screens.HabitDetailsScreen>()
            NavHabitDetailsScreen(
                navController = navController,
                habitId = data.habitId,
                modifier = modifier,
            )
        }
        composable<Screens.EditHabitScreen> { entry ->
            val data = entry.toRoute<Screens.EditHabitScreen>()
            NavEditHabitScreen(
                navController = navController,
                habitId = data.habitId,
                modifier = modifier,
            )
        }
        composable<Screens.AboutScreen> {
            AboutScreen(
                modifier = modifier,
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}

@Composable
private fun NavPinScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onExitClick: () -> Unit,
) {
    SetPinScreen(
        modifier = modifier,
        onNavigateToDashboard = {
            navController.navigate(Screens.DashBoardScreen) {
                popUpTo(Screens.PinScreen) {
                    inclusive = true
                }
            }
        },
        onExitClick = onExitClick,
    )
}

@Composable
private fun NavDashboardScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    DashboardScreen(
        modifier = modifier,
        onAddHabitClick = {
            navController.navigate(Screens.AddHabitScreen)
        },
        onItemClick = { habitId ->
            navController.navigate(Screens.HabitDetailsScreen(habitId))
        },
        onAboutClick = {
            navController.navigate(Screens.AboutScreen)
        },
    )
}

@Composable
private fun NavAddHabitScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    HabitFormScreen(
        modifier = modifier,
        onBackClick = { navController.popBackStack() },
        onSaved = { navController.popBackStack() },
    )
}

@Composable
private fun NavHabitDetailsScreen(
    navController: NavHostController,
    habitId: Long,
    modifier: Modifier = Modifier,
) {
    DetailHabitScreen(
        habitId = habitId,
        modifier = modifier,
        actions = DetailScreenActions(
            onBackClick = { navController.popBackStack() },
            onEditClick = { navController.navigate(Screens.EditHabitScreen(habitId = habitId)) },
            onRemoved = { navController.popBackStack() },
        ),
    )
}

@Composable
private fun NavEditHabitScreen(
    navController: NavHostController,
    habitId: Long,
    modifier: Modifier = Modifier,
) {
    HabitFormScreen(
        habitId = habitId,
        modifier = modifier,
        onBackClick = { navController.popBackStack() },
        onSaved = { navController.popBackStack() },
    )
}
