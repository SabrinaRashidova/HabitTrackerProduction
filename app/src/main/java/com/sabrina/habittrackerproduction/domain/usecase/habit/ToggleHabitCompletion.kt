package com.sabrina.habittrackerproduction.domain.usecase.habit

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.model.isScheduledOn
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository
import java.time.LocalDate
import javax.inject.Inject

/** Applies a completion toggle for a date and persists the resulting list. */
class ToggleHabitCompletion @Inject constructor(
    private val repository: HabitRepository
) {
    suspend operator fun invoke(
        userId: String?,
        habits: List<Habit>,
        habitId: String,
        date: LocalDate
    ): List<Habit> {
        val habitToToggle = habits.firstOrNull { it.id == habitId } ?: return habits
        if (!habitToToggle.isScheduledOn(date)) return habits
        val dateKey = date.toString()

        val updated = habits.map { habit ->
            if (habit.id != habitId) habit
            else habit.copy(completions = if (dateKey in habit.completions) habit.completions - dateKey else habit.completions + dateKey)
        }
        userId?.let { repository.save(it, updated) }
        return updated
    }
}
