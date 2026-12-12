package ru.jcdesign.habitimer.navigation

import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HabitsNavigatorTest {

    @Test
    fun onPinVerified_replacesPinWithDashboard() {
        val stack = mutableListOf<NavKey>(Screens.PinScreen)
        val navigator = HabitsNavigator(stack)

        navigator.onPinVerified()

        assertEquals(listOf<NavKey>(Screens.DashBoardScreen), stack)
    }

    @Test
    fun openHabitDetails_replacesPreviousDetailAndEditPanes() {
        val stack = mutableListOf<NavKey>(
            Screens.DashBoardScreen,
            Screens.HabitDetailsScreen(1L),
            Screens.EditHabitScreen(1L),
        )
        val navigator = HabitsNavigator(stack)

        navigator.openHabitDetails(2L)

        assertEquals(
            listOf<NavKey>(Screens.DashBoardScreen, Screens.HabitDetailsScreen(2L)),
            stack,
        )
        assertEquals(2L, navigator.selectedHabitId())
    }

    @Test
    fun openAddHabit_fromDetailKeepsDetailForBackReturn() {
        val stack = mutableListOf<NavKey>(
            Screens.DashBoardScreen,
            Screens.HabitDetailsScreen(1L),
        )
        val navigator = HabitsNavigator(stack)

        navigator.openAddHabit()

        assertEquals(
            listOf<NavKey>(
                Screens.DashBoardScreen,
                Screens.HabitDetailsScreen(1L),
                Screens.AddHabitScreen,
            ),
            stack,
        )
        assertNull(navigator.selectedHabitId())

        navigator.goBack()
        assertEquals(
            listOf<NavKey>(Screens.DashBoardScreen, Screens.HabitDetailsScreen(1L)),
            stack,
        )
    }

    @Test
    fun openEditHabit_pushesOnTopOfDetailAndKeepsSelection() {
        val stack = mutableListOf<NavKey>(
            Screens.DashBoardScreen,
            Screens.HabitDetailsScreen(5L),
        )
        val navigator = HabitsNavigator(stack)

        navigator.openEditHabit(5L)

        assertEquals(
            listOf<NavKey>(
                Screens.DashBoardScreen,
                Screens.HabitDetailsScreen(5L),
                Screens.EditHabitScreen(5L),
            ),
            stack,
        )
        assertEquals(5L, navigator.selectedHabitId())
    }

    @Test
    fun onHabitRemoved_clearsDetailAndEditForRemovedHabit() {
        val stack = mutableListOf<NavKey>(
            Screens.DashBoardScreen,
            Screens.HabitDetailsScreen(3L),
            Screens.EditHabitScreen(3L),
        )
        val navigator = HabitsNavigator(stack)

        navigator.onHabitRemoved(3L)

        assertEquals(listOf<NavKey>(Screens.DashBoardScreen), stack)
        assertNull(navigator.selectedHabitId())
    }

    @Test
    fun goBack_neverEmptiesSingleRootEntry() {
        val stack = mutableListOf<NavKey>(Screens.DashBoardScreen)
        val navigator = HabitsNavigator(stack)

        navigator.goBack()

        assertEquals(listOf<NavKey>(Screens.DashBoardScreen), stack)
    }

    @Test
    fun openAbout_pushesFullScreenWithoutClearingDetailUnderneath() {
        val stack = mutableListOf<NavKey>(
            Screens.DashBoardScreen,
            Screens.HabitDetailsScreen(7L),
        )
        val navigator = HabitsNavigator(stack)

        navigator.openAbout()
        assertEquals(Screens.AboutScreen, stack.last())

        navigator.goBack()
        assertEquals(
            listOf<NavKey>(Screens.DashBoardScreen, Screens.HabitDetailsScreen(7L)),
            stack,
        )
    }
}
