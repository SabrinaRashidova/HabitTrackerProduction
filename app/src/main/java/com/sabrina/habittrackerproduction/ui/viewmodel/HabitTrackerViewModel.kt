package com.sabrina.habittrackerproduction.ui.viewmodel

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.usecase.habit.AddHabit
import com.sabrina.habittrackerproduction.domain.usecase.habit.AddHabitResult
import com.sabrina.habittrackerproduction.domain.usecase.habit.DeleteHabit
import com.sabrina.habittrackerproduction.domain.usecase.habit.LoadHabitsForUser
import com.sabrina.habittrackerproduction.domain.usecase.habit.ToggleHabitCompletion
import com.sabrina.habittrackerproduction.domain.usecase.habit.UpdateHabit
import com.sabrina.habittrackerproduction.domain.usecase.habit.UpdateHabitResult

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import javax.inject.Inject

data class HabitTrackerUiState(
    val habits: List<Habit> = emptyList(),
    val userId: String? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedTab: Int = 0,
    val isAddHabitDialogVisible: Boolean = false,
    val habitBeingEdited: Habit? = null,
    val hasDuplicateHabitName: Boolean = false
)

/** Owns screen state and user actions; survives Activity recreation. */
@HiltViewModel
class HabitTrackerViewModel @Inject constructor(
    private val loadHabitsForUserUseCase: LoadHabitsForUser,
    private val addHabitUseCase: AddHabit,
    private val toggleHabitCompletionUseCase: ToggleHabitCompletion,
    private val deleteHabitUseCase: DeleteHabit,
    private val updateHabitUseCase: UpdateHabit
) : ViewModel() {
    private val _uiState = MutableStateFlow(HabitTrackerUiState())
    val uiState: StateFlow<HabitTrackerUiState> = _uiState.asStateFlow()
    fun activateUser(userId: String?) {
        val current = _uiState.value
        if (current.userId == userId) return
        _uiState.value = HabitTrackerUiState(
            habits = loadHabitsForUserUseCase(userId),
            userId = userId
        )
    }

    fun selectDate(date: LocalDate) { _uiState.value = _uiState.value.copy(selectedDate = date) }
    fun selectTab(tab: Int) { _uiState.value = _uiState.value.copy(selectedTab = tab) }
    fun showAddHabitDialog() {
        _uiState.value = _uiState.value.copy(
            isAddHabitDialogVisible = true,
            habitBeingEdited = null,
            hasDuplicateHabitName = false
        )
    }
    fun showEditHabitDialog(habit: Habit) {
        _uiState.value = _uiState.value.copy(
            isAddHabitDialogVisible = true,
            habitBeingEdited = habit,
            hasDuplicateHabitName = false
        )
    }
    fun dismissAddHabitDialog() {
        _uiState.value = _uiState.value.copy(
            isAddHabitDialogVisible = false,
            habitBeingEdited = null,
            hasDuplicateHabitName = false
        )
    }
    fun clearDuplicateHabitNameError() {
        if (_uiState.value.hasDuplicateHabitName) {
            _uiState.value = _uiState.value.copy(hasDuplicateHabitName = false)
        }
    }
    fun toggleCompletion(habitId: String) {
        val current = _uiState.value
        if (current.selectedDate != LocalDate.now()) return
        val updated = toggleHabitCompletionUseCase(
            userId = current.userId,
            habits = current.habits,
            habitId = habitId,
            date = current.selectedDate
        )
        _uiState.value = current.copy(habits = updated)
    }

    fun addHabit(habit: Habit) {
        val current = _uiState.value
        when (val result = addHabitUseCase(current.userId, current.habits, habit)) {
            AddHabitResult.Duplicate -> {
                _uiState.value = current.copy(hasDuplicateHabitName = true)
            }
            is AddHabitResult.Added -> {
                _uiState.value = current.copy(
                    habits = result.habits,
                    isAddHabitDialogVisible = false,
                    habitBeingEdited = null,
                    hasDuplicateHabitName = false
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

        when (val result = updateHabitUseCase(current.userId, current.habits, habit)) {
            is UpdateHabitResult.Updated -> {
                _uiState.value = current.copy(
                    habits = result.habits,
                    isAddHabitDialogVisible = false,
                    habitBeingEdited = null,
                    hasDuplicateHabitName = false
                )
            }
            UpdateHabitResult.Duplicate -> {
                _uiState.value = current.copy(hasDuplicateHabitName = true)
            }
            UpdateHabitResult.NotFound -> dismissAddHabitDialog()
        }
    }

    fun deleteHabit(habitId: String) {
        val current = _uiState.value
        val updated = deleteHabitUseCase(current.userId, current.habits, habitId)
        _uiState.value = current.copy(habits = updated)
    }
}
