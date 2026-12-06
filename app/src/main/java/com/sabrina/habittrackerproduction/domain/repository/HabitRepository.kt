package com.sabrina.habittrackerproduction.domain.repository

import com.sabrina.habittrackerproduction.domain.model.Habit

/** Storage-independent contract consumed by the presentation layer. */
interface HabitRepository {
    fun load(): List<Habit>
    fun save(habits: List<Habit>)
}
