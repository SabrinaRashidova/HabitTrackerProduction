package com.sabrina.habittrackerproduction

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

data class HabitTrackerUiState(
    val habits: List<Habit>,
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedTab: Int = 0,
    val isAddHabitDialogVisible: Boolean = false
)

/** Owns screen state and user actions; survives Activity recreation. */
class HabitTrackerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = HabitRepository(application)
    private val _uiState = MutableStateFlow(HabitTrackerUiState(habits = repository.load()))
    val uiState: StateFlow<HabitTrackerUiState> = _uiState.asStateFlow()

    fun selectDate(date: LocalDate) { _uiState.value = _uiState.value.copy(selectedDate = date) }
    fun selectTab(tab: Int) { _uiState.value = _uiState.value.copy(selectedTab = tab) }
    fun showAddHabitDialog() { _uiState.value = _uiState.value.copy(isAddHabitDialogVisible = true) }
    fun dismissAddHabitDialog() { _uiState.value = _uiState.value.copy(isAddHabitDialogVisible = false) }

    fun toggleCompletion(habitId: String) {
        val current = _uiState.value
        val dateKey = current.selectedDate.toString()
        val updated = current.habits.map { habit ->
            if (habit.id != habitId) habit
            else habit.copy(completions = if (dateKey in habit.completions) habit.completions - dateKey else habit.completions + dateKey)
        }
        _uiState.value = current.copy(habits = updated)
        repository.save(updated)
    }

    fun addHabit(habit: Habit) {
        val updated = _uiState.value.habits + habit
        repository.save(updated)
        _uiState.value = _uiState.value.copy(habits = updated, isAddHabitDialogVisible = false)
    }
}
