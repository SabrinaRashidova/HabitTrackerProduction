package com.sabrina.habittrackerproduction.domain.repository

import com.sabrina.habittrackerproduction.domain.model.Habit

/** Storage-independent contract consumed by the presentation layer. */
interface HabitRepository {
    fun load(userId: String): List<Habit>
    fun save(userId: String, habits: List<Habit>)
}
