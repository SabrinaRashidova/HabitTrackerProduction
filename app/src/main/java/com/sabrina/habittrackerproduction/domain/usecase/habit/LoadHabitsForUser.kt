package com.sabrina.habittrackerproduction.domain.usecase.habit

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository
import javax.inject.Inject

/** Loads the habits belonging to one authenticated user. */
class LoadHabitsForUser @Inject constructor(
    private val repository: HabitRepository
) {
    operator fun invoke(userId: String?): List<Habit> = userId?.let(repository::load).orEmpty()
}
