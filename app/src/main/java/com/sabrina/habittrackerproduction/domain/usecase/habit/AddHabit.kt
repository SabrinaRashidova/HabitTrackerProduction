package com.sabrina.habittrackerproduction.domain.usecase.habit

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.model.normalizedHabitName
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository
import javax.inject.Inject

sealed interface AddHabitResult {
    data class Added(val habits: List<Habit>) : AddHabitResult
    data object Duplicate : AddHabitResult
}

/** Owns the duplicate-name rule and persists valid additions. */
class AddHabit @Inject constructor(
    private val repository: HabitRepository
) {
    suspend operator fun invoke(userId: String?, currentHabits: List<Habit>, habit: Habit): AddHabitResult {
        val normalizedName = habit.name.normalizedHabitName()
        if (currentHabits.any { it.name.normalizedHabitName() == normalizedName }) {
            return AddHabitResult.Duplicate
        }

        val updated = currentHabits + habit
        userId?.let { repository.save(it, updated) }
        return AddHabitResult.Added(updated)
    }
}
