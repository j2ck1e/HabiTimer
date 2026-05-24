package ru.jcdesign.habitimer

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dagger.hilt.android.AndroidEntryPoint
import ru.jcdesign.habitimer.navigation.Screens
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habits.dashboard.screens.DashboardScreen
import ru.jcdesign.habits.form.screens.DetailHabitScreen
import ru.jcdesign.habits.form.screens.HabitFormScreen
import ru.jcdesign.habits.login.screens.SetPinScreen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HabiTimerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = Screens.PinScreen) {
                        composable<Screens.PinScreen> {
                            SetPinScreen(
                                modifier = Modifier.padding(innerPadding),
                                onNavigateToDashboard = {
                                    navController.navigate(Screens.DashBoardScreen) {
                                        popUpTo(Screens.PinScreen) {
                                            inclusive = true
                                        }
                                    }
                                })
                        }
                        composable<Screens.DashBoardScreen> {
                            DashboardScreen(
                                modifier = Modifier.padding(innerPadding),
                                onAddHabitClick = {
                                    Log.i("TAG", "onAddHabitClick()")
                                    navController.navigate(Screens.AddHabitScreen)
                                },
                                onItemClick = {
                                    Log.i("TAG", "onItemClick($it)")
                                    navController.navigate(Screens.HabitDetailsScreen(it))
                                }
                            )
                        }
                        composable<Screens.AddHabitScreen> {
                            HabitFormScreen(
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        composable<Screens.HabitDetailsScreen> {
                            val data = it.toRoute<Screens.HabitDetailsScreen>()
                            DetailHabitScreen(
                                habitId = data.habitId,
                                onEditButtonClick = {
                                    Log.i("TAG", "onEditButtonClick()")
                                    navController.navigate(Screens.EditHabitScreen(habitId = data.habitId))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
