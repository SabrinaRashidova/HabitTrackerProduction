package com.sabrina.habittrackerproduction.ui

import com.sabrina.habittrackerproduction.data.HabitRepository
import com.sabrina.habittrackerproduction.model.Habit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.util.Locale

data class HabitTrackerUiState(
    val habits: List<Habit>,
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedTab: Int = 0,
    val isAddHabitDialogVisible: Boolean = false,
    val snackbarMessage: String? = null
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
    fun clearSnackbarMessage() { _uiState.value = _uiState.value.copy(snackbarMessage = null) }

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
        val current = _uiState.value
        val normalizedName = habit.name.normalizedHabitName()
        val duplicate = current.habits.any { it.name.normalizedHabitName() == normalizedName }
        if (duplicate) {
            _uiState.value = current.copy(
                isAddHabitDialogVisible = false,
                snackbarMessage = "A habit with that name already exists."
            )
            return
        }

        val updated = current.habits + habit
        repository.save(updated)
        _uiState.value = current.copy(habits = updated, isAddHabitDialogVisible = false)
    }

    fun deleteHabit(habitId: String) {
        val updated = _uiState.value.habits.filterNot { it.id == habitId }
        _uiState.value = _uiState.value.copy(habits = updated)
        repository.save(updated)
    }
}

private fun String.normalizedHabitName(): String =
    trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
