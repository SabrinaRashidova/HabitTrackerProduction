package com.sabrina.habittrackerproduction.data

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.model.starterHabits
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository
import androidx.core.content.edit

import android.content.Context

/** Small local-first store. A replaceable boundary for Room/DataStore when sync or richer queries arrive. */
class SharedPreferencesHabitRepository(context: Context) : HabitRepository {
    private val preferences = context.getSharedPreferences("habit_tracker", Context.MODE_PRIVATE)

    override fun load(userId: String): List<Habit> {
        val userKey = "habits_$userId"
        val saved = preferences.getString(userKey, null)
        if (saved != null) return HabitJsonCodec.decode(saved).getOrDefault(starterHabits)

        // Preserve pre-authentication local data for the first account that signs in.
        val legacy = preferences.getString(LEGACY_HABITS_KEY, null) ?: return starterHabits
        val migratedHabits = HabitJsonCodec.decode(legacy).getOrNull() ?: return starterHabits
        save(userId, migratedHabits)
        preferences.edit { remove(LEGACY_HABITS_KEY) }
        return migratedHabits
    }

    override fun save(userId: String, habits: List<Habit>) {
        preferences.edit { putString("habits_$userId", HabitJsonCodec.encode(habits)) }
    }

    private companion object {
        const val LEGACY_HABITS_KEY = "habits"
    }
}
