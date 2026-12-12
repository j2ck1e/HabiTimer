package ru.jcdesign.habits.dashboard

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.jcdesign.habits.common.HabitUi

class DashboardUiStateTest {
    @Test
    fun habitsAreOrderedFromLongestDurationToShortest() {
        val habits = listOf(
            HabitUi(id = 2L, title = "Recent", description = "", startTimeMillis = 2_000L),
            HabitUi(id = 3L, title = "Future", description = "", startTimeMillis = 3_000L),
            HabitUi(id = 1L, title = "Oldest", description = "", startTimeMillis = 1_000L),
        )

        val state = habits.toDashboardUiState()

        assertEquals(
            listOf(1L, 2L, 3L),
            (state as DashboardUiState.Content).habitUis.map(HabitUi::id),
        )
    }
}
