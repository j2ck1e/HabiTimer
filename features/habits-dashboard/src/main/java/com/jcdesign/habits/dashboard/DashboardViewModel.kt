package com.jcdesign.habits.dashboard

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DashboardViewModel : ViewModel() {
    private val _habits = MutableStateFlow<DashboardUiState>(DashboardUiState.Empty)
    val habits: StateFlow<DashboardUiState>
        get() = _habits.asStateFlow()
}