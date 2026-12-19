package com.sabrina.habittrackerproduction.domain.usecase.habit

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository
import java.util.Locale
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
    operator fun invoke(
        userId: String?,
        currentHabits: List<Habit>,
        replacement: Habit
    ): UpdateHabitResult {
        val current = currentHabits.firstOrNull { it.id == replacement.id }
            ?: return UpdateHabitResult.NotFound

        val normalizedName = replacement.name.normalized()
        if (currentHabits.any {
                it.id != replacement.id && it.name.normalized() == normalizedName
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

    private fun String.normalized(): String =
        trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
}
