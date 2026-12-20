package com.sabrina.habittrackerproduction.data

import com.sabrina.habittrackerproduction.domain.model.Habit
import androidx.core.content.edit
import android.content.Context

/** Reads data written by earlier app versions so the Room cache can import it once. */
class LegacySharedPreferencesHabitStore(context: Context) {
    private val preferences = context.getSharedPreferences("habit_tracker", Context.MODE_PRIVATE)

    fun loadIfPresent(userId: String): List<Habit>? {
        val userKey = "habits_$userId"
        preferences.getString(userKey, null)?.let { return HabitJsonCodec.decode(it).getOrNull() }

        val legacy = preferences.getString(LEGACY_HABITS_KEY, null) ?: return null
        val migratedHabits = HabitJsonCodec.decode(legacy).getOrNull() ?: return null
        preferences.edit { putString(userKey, HabitJsonCodec.encode(migratedHabits)) }
        preferences.edit { remove(LEGACY_HABITS_KEY) }
        return migratedHabits
    }

    fun deleteForUser(userId: String) {
        preferences.edit { remove("habits_$userId") }
    }

    private companion object {
        const val LEGACY_HABITS_KEY = "habits"
    }
}
