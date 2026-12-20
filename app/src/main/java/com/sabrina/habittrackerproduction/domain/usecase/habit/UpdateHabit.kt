package com.sabrina.habittrackerproduction.domain.usecase.habit

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.model.normalizedHabitName
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository
import javax.inject.Inject

sealed interface UpdateHabitResult {
    data class Updated(val habits: List<Habit>) : UpdateHabitResult
    data object Duplicate : UpdateHabitResult
    data object NotFound : UpdateHabitResult
}

/** Updates habit details while retaining the original identity and completion history. */
class UpdateHabit @Inject constructor(
    private val repository: HabitRepository
) {
    suspend operator fun invoke(
        userId: String?,
        currentHabits: List<Habit>,
        replacement: Habit
    ): UpdateHabitResult {
        val current = currentHabits.firstOrNull { it.id == replacement.id }
            ?: return UpdateHabitResult.NotFound

        val normalizedName = replacement.name.normalizedHabitName()
        if (currentHabits.any {
                it.id != replacement.id && it.name.normalizedHabitName() == normalizedName
            }
        ) {
            return UpdateHabitResult.Duplicate
        }

        val updatedHabit = replacement.copy(completions = current.completions)
        val updatedHabits = currentHabits.map { habit ->
            if (habit.id == current.id) updatedHabit else habit
        }
        userId?.let { repository.save(it, updatedHabits) }
        return UpdateHabitResult.Updated(updatedHabits)
    }
}
