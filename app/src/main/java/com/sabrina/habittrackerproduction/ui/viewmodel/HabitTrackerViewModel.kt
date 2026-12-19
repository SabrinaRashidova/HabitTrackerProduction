package com.sabrina.habittrackerproduction.ui.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.usecase.habit.AddHabit
import com.sabrina.habittrackerproduction.domain.usecase.habit.AddHabitResult
import com.sabrina.habittrackerproduction.domain.usecase.habit.DeleteHabit
import com.sabrina.habittrackerproduction.domain.usecase.habit.LoadHabitsForUser
import com.sabrina.habittrackerproduction.domain.usecase.habit.ToggleHabitCompletion
import com.sabrina.habittrackerproduction.domain.usecase.habit.UpdateHabit
import com.sabrina.habittrackerproduction.domain.usecase.habit.UpdateHabitResult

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
import javax.inject.Inject

data class HabitTrackerUiState @RequiresApi(Build.VERSION_CODES.O) constructor(
    val habits: List<Habit> = emptyList(),
    val userId: String? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedTab: Int = 0,
    val isAddHabitDialogVisible: Boolean = false,
    val habitBeingEdited: Habit? = null
)

/** Owns screen state and user actions; survives Activity recreation. */
@HiltViewModel
class HabitTrackerViewModel @Inject constructor(
    private val loadHabitsForUser: LoadHabitsForUser,
    private val addHabit: AddHabit,
    private val toggleHabitCompletion: ToggleHabitCompletion,
    private val deleteHabit: DeleteHabit,
    private val updateHabit: UpdateHabit
) : ViewModel() {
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
            habits = loadHabitsForUser(userId),
            userId = userId
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun selectDate(date: LocalDate) { _uiState.value = _uiState.value.copy(selectedDate = date) }
    @RequiresApi(Build.VERSION_CODES.O)
    fun selectTab(tab: Int) { _uiState.value = _uiState.value.copy(selectedTab = tab) }
    @RequiresApi(Build.VERSION_CODES.O)
    fun showAddHabitDialog() {
        _uiState.value = _uiState.value.copy(isAddHabitDialogVisible = true, habitBeingEdited = null)
    }
    fun showEditHabitDialog(habit: Habit) {
        _uiState.value = _uiState.value.copy(isAddHabitDialogVisible = true, habitBeingEdited = habit)
    }
    @RequiresApi(Build.VERSION_CODES.O)
    fun dismissAddHabitDialog() {
        _uiState.value = _uiState.value.copy(isAddHabitDialogVisible = false, habitBeingEdited = null)
    }
    @RequiresApi(Build.VERSION_CODES.O)
    fun toggleCompletion(habitId: String) {
        val current = _uiState.value
        if (current.selectedDate != LocalDate.now()) return
        val dateKey = current.selectedDate.toString()
        val updated = toggleHabitCompletion(
            userId = current.userId,
            habits = current.habits,
            habitId = habitId,
            date = dateKey,
            dayOfWeek = current.selectedDate.dayOfWeek.value
        )
        _uiState.value = current.copy(habits = updated)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun addHabit(habit: Habit) {
        val current = _uiState.value
        when (val result = addHabit(current.userId, current.habits, habit)) {
            AddHabitResult.Duplicate -> {
                _uiState.value = current.copy(
                    isAddHabitDialogVisible = false,
                    habitBeingEdited = null
                )
                viewModelScope.launch { eventsChannel.send(HabitTrackerEvent.ShowDuplicateHabitMessage) }
            }
            is AddHabitResult.Added -> {
                _uiState.value = current.copy(
                    habits = result.habits,
                    isAddHabitDialogVisible = false,
                    habitBeingEdited = null
                )
            }
        }
    }

    fun saveHabit(habit: Habit) {
        val current = _uiState.value
        if (current.habitBeingEdited == null) {
            addHabit(habit)
            return
        }

        when (val result = updateHabit(current.userId, current.habits, habit)) {
            is UpdateHabitResult.Updated -> {
                _uiState.value = current.copy(
                    habits = result.habits,
                    isAddHabitDialogVisible = false,
                    habitBeingEdited = null
                )
            }
            UpdateHabitResult.Duplicate -> {
                viewModelScope.launch { eventsChannel.send(HabitTrackerEvent.ShowDuplicateHabitMessage) }
            }
            UpdateHabitResult.NotFound -> dismissAddHabitDialog()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun deleteHabit(habitId: String) {
        val current = _uiState.value
        val updated = deleteHabit(current.userId, current.habits, habitId)
        _uiState.value = current.copy(habits = updated)
    }
}

sealed interface HabitTrackerEvent {
    data object ShowDuplicateHabitMessage : HabitTrackerEvent
}
