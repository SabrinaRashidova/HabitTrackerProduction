package com.sabrina.habittrackerproduction.ui.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.util.Locale
import javax.inject.Inject

data class HabitTrackerUiState @RequiresApi(Build.VERSION_CODES.O) constructor(
    val habits: List<Habit> = emptyList(),
    val userId: String? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedTab: Int = 0,
    val isAddHabitDialogVisible: Boolean = false
)

/** Owns screen state and user actions; survives Activity recreation. */
@HiltViewModel
class HabitTrackerViewModel @Inject constructor(private val repository: HabitRepository) : ViewModel() {
    @RequiresApi(Build.VERSION_CODES.O)
    private val _uiState = MutableStateFlow(HabitTrackerUiState())
    @RequiresApi(Build.VERSION_CODES.O)
    val uiState: StateFlow<HabitTrackerUiState> = _uiState.asStateFlow()
    private val eventsChannel = Channel<HabitTrackerEvent>(capacity = Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

    @RequiresApi(Build.VERSION_CODES.O)
    fun activateUser(userId: String?) {
        val current = _uiState.value
        if (current.userId == userId) return
        _uiState.value = HabitTrackerUiState(
            habits = userId?.let(repository::load).orEmpty(),
            userId = userId
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun selectDate(date: LocalDate) { _uiState.value = _uiState.value.copy(selectedDate = date) }
    @RequiresApi(Build.VERSION_CODES.O)
    fun selectTab(tab: Int) { _uiState.value = _uiState.value.copy(selectedTab = tab) }
    @RequiresApi(Build.VERSION_CODES.O)
    fun showAddHabitDialog() { _uiState.value = _uiState.value.copy(isAddHabitDialogVisible = true) }
    @RequiresApi(Build.VERSION_CODES.O)
    fun dismissAddHabitDialog() { _uiState.value = _uiState.value.copy(isAddHabitDialogVisible = false) }
    @RequiresApi(Build.VERSION_CODES.O)
    fun toggleCompletion(habitId: String) {
        val current = _uiState.value
        val dateKey = current.selectedDate.toString()
        val updated = current.habits.map { habit ->
            if (habit.id != habitId) habit
            else habit.copy(completions = if (dateKey in habit.completions) habit.completions - dateKey else habit.completions + dateKey)
        }
        _uiState.value = current.copy(habits = updated)
        current.userId?.let { repository.save(it, updated) }
    }

    @RequiresApi(Build.VERSION_CODES.O)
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
        current.userId?.let { repository.save(it, updated) }
        _uiState.value = current.copy(habits = updated, isAddHabitDialogVisible = false)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun deleteHabit(habitId: String) {
        val updated = _uiState.value.habits.filterNot { it.id == habitId }
        _uiState.value = _uiState.value.copy(habits = updated)
        _uiState.value.userId?.let { repository.save(it, updated) }
    }
}

sealed interface HabitTrackerEvent {
    data class ShowMessage(val message: String) : HabitTrackerEvent
}

private fun String.normalizedHabitName(): String =
    trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
