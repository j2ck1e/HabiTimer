package ru.jcdesign.habits.dashboard.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habitimer.ui.theme.Typography
import ru.jcdesign.habits.dashboard.DashboardViewModel
import ru.jcdesign.habits.dashboard.HabitUi

@Preview
@Composable
private fun DashboardScreenPreview() {
    HabiTimerTheme {
        DashboardContent(
            habits = listOf(
                HabitUi(
                    1,
                    "Зарядка",
                    "Каждое утро",
                    System.currentTimeMillis() - 5 * 24 * 60 * 60 * 1000L,
                ),
                HabitUi(
                    2,
                    "Чтение",
                    "30 мин",
                    System.currentTimeMillis() - 5 * 24 * 60 * 60 * 1000L,
                ),
            ),
            onAddHabitClick = { },
            onItemClick = { },
        )
    }
}

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
    onAddHabitClick: () -> Unit,
    onItemClick: (Long) -> Unit,
) {
    val habitsList by viewModel.habits.collectAsState()
    DashboardContent(
        habits = habitsList,
        onAddHabitClick = onAddHabitClick,
        onItemClick = onItemClick,
        modifier = modifier,
    )
}

@Composable
private fun DashboardContent(
    habits: List<HabitUi>,
    onAddHabitClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            modifier = Modifier
                .padding(top = 104.dp),
            text = "HabiTimer",
            style = Typography.titleLarge
        )
        Text(
            text = "“Your Habits in an App with just one Tap”",
            style = Typography.titleSmall
        )
        Spacer(modifier = Modifier.padding(top = 40.dp))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Text(
                        modifier = Modifier.align(Alignment.Center),
                        text = "My habits",
                        style = Typography.bodyLarge,
                        color = MaterialTheme.colorScheme.background
                    )
                    IconButton(
                        onClick = {
                            onAddHabitClick()
                                                    },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add habit",
                            tint = MaterialTheme.colorScheme.background
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        count = habits.size,
                        key = { index -> habits[index].id }
                    ) { item ->
                        HabitCard(
                            habit = habits[item],
                            onClick = { onItemClick(habits[item].id) }
                        )
                    }
                }
            }
        }
    }
}