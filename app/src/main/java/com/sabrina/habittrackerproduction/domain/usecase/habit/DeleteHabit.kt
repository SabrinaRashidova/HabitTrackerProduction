package com.sabrina.habittrackerproduction.domain.usecase.habit

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository
import javax.inject.Inject

/** Removes one habit and persists the resulting list. */
class DeleteHabit @Inject constructor(
    private val repository: HabitRepository
) {
    suspend operator fun invoke(userId: String?, habits: List<Habit>, habitId: String): List<Habit> {
        val updated = habits.filterNot { it.id == habitId }
        userId?.let { repository.save(it, updated) }
        return updated
    }
}
