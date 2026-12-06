package com.sabrina.habittrackerproduction.ui.viewmodel

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.util.Locale

data class HabitTrackerUiState(
    val habits: List<Habit>,
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedTab: Int = 0,
    val isAddHabitDialogVisible: Boolean = false
)

/** Owns screen state and user actions; survives Activity recreation. */
class HabitTrackerViewModel(private val repository: HabitRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HabitTrackerUiState(habits = repository.load()))
    val uiState: StateFlow<HabitTrackerUiState> = _uiState.asStateFlow()
    private val eventsChannel = Channel<HabitTrackerEvent>(capacity = Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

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
        val current = _uiState.value
        val normalizedName = habit.name.normalizedHabitName()
        val duplicate = current.habits.any { it.name.normalizedHabitName() == normalizedName }
        if (duplicate) {
            _uiState.value = current.copy(isAddHabitDialogVisible = false)
            viewModelScope.launch { eventsChannel.send(HabitTrackerEvent.ShowMessage("A habit with that name already exists.")) }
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

sealed interface HabitTrackerEvent {
    data class ShowMessage(val message: String) : HabitTrackerEvent
}

private fun String.normalizedHabitName(): String =
    trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
