package com.sabrina.habittrackerproduction.domain.usecase.habit

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository
import javax.inject.Inject

/** Applies a completion toggle for a date and persists the resulting list. */
class ToggleHabitCompletion @Inject constructor(
    private val repository: HabitRepository
) {
    operator fun invoke(userId: String?, habits: List<Habit>, habitId: String, date: String): List<Habit> {
        val updated = habits.map { habit ->
            if (habit.id != habitId) habit
            else habit.copy(completions = if (date in habit.completions) habit.completions - date else habit.completions + date)
        }
        userId?.let { repository.save(it, updated) }
        return updated
    }
}
