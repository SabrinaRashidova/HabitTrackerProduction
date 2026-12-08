package com.sabrina.habittrackerproduction.domain.usecase.habit

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository
import java.util.Locale
import javax.inject.Inject

sealed interface AddHabitResult {
    data class Added(val habits: List<Habit>) : AddHabitResult
    data object Duplicate : AddHabitResult
}

/** Owns the duplicate-name rule and persists valid additions. */
class AddHabit @Inject constructor(
    private val repository: HabitRepository
) {
    operator fun invoke(userId: String?, currentHabits: List<Habit>, habit: Habit): AddHabitResult {
        val normalizedName = habit.name.normalized()
        if (currentHabits.any { it.name.normalized() == normalizedName }) {
            return AddHabitResult.Duplicate
        }

        val updated = currentHabits + habit
        userId?.let { repository.save(it, updated) }
        return AddHabitResult.Added(updated)
    }

    private fun String.normalized(): String =
        trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
}
