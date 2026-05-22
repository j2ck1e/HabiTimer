package ru.jcdesign.habitimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import dagger.hilt.android.AndroidEntryPoint
import ru.jcdesign.habits.dashboard.HabitUi
import ru.jcdesign.habits.dashboard.screens.DashboardScreen
import ru.jcdesign.login.screens.SetPinScreen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        setContent {
            HabiTimerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SetPinScreen(modifier = Modifier.padding(innerPadding))

//                    var habits by remember { mutableStateOf(emptyList<HabitUi>()) }
//                    LaunchedEffect(Unit) {
//                        habits = listOf(
//                            HabitUi(
//                                id = 1,
//                                title = "Title",
//                                description = "Description",
//                                startTimeMillis = 0L
//                            )
//                        )
//                    }
//
//                    DashboardScreen(
//                        modifier = Modifier.padding(innerPadding),
//                    )
                }
            }
        }
    }
}
