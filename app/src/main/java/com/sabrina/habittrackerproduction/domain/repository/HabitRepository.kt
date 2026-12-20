package com.sabrina.habittrackerproduction.domain.repository

import com.sabrina.habittrackerproduction.domain.model.Habit
import kotlinx.coroutines.flow.Flow

/** Storage-independent contract consumed by the presentation layer. */
interface HabitRepository {
    fun observe(userId: String): Flow<List<Habit>>
    suspend fun save(userId: String, habits: List<Habit>)
    suspend fun deleteUserData(userId: String)
}
