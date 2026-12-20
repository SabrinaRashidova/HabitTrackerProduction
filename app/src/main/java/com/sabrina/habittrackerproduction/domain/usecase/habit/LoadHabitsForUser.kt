package com.sabrina.habittrackerproduction.domain.usecase.habit

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject

/** Loads the habits belonging to one authenticated user. */
class LoadHabitsForUser @Inject constructor(
    private val repository: HabitRepository
) {
    operator fun invoke(userId: String?): Flow<List<Habit>> = userId?.let(repository::observe) ?: emptyFlow()
}
