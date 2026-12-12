package ru.jcdesign.habitimer.navigation

import androidx.navigation3.runtime.NavKey

internal class HabitsNavigator(
    private val backStack: MutableList<NavKey>,
) {
    fun onPinVerified() {
        backStack.clear()
        backStack.add(Screens.DashBoardScreen)
    }

    fun openHabitDetails(habitId: Long) {
        val target = Screens.HabitDetailsScreen(habitId)
        if (backStack.lastOrNull() == target) return
        clearDetailPanes()
        backStack.add(target)
    }

    fun openAddHabit() {
        if (backStack.lastOrNull() == Screens.AddHabitScreen) return
        while (backStack.lastOrNull() is Screens.EditHabitScreen ||
            backStack.lastOrNull() == Screens.AddHabitScreen
        ) {
            backStack.removeLastOrNull()
        }
        backStack.add(Screens.AddHabitScreen)
    }

    fun openEditHabit(habitId: Long) {
        val target = Screens.EditHabitScreen(habitId)
        if (backStack.lastOrNull() == target) return
        backStack.add(target)
    }

    fun openAbout() {
        if (backStack.lastOrNull() == Screens.AboutScreen) return
        backStack.add(Screens.AboutScreen)
    }

    fun onHabitRemoved(habitId: Long) {
        backStack.removeAll { key ->
            (key is Screens.HabitDetailsScreen && key.habitId == habitId) ||
                (key is Screens.EditHabitScreen && key.habitId == habitId)
        }
        if (backStack.isEmpty()) {
            backStack.add(Screens.DashBoardScreen)
        }
    }

    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    fun selectedHabitId(): Long? = when (val top = backStack.lastOrNull()) {
        is Screens.HabitDetailsScreen -> top.habitId
        is Screens.EditHabitScreen -> top.habitId
        else -> null
    }

    private fun clearDetailPanes() {
        while (backStack.size > 1 && backStack.last().isDetailPaneKey()) {
            backStack.removeLastOrNull()
        }
    }

    private fun NavKey.isDetailPaneKey(): Boolean =
        this is Screens.HabitDetailsScreen ||
            this is Screens.EditHabitScreen ||
            this == Screens.AddHabitScreen
}
