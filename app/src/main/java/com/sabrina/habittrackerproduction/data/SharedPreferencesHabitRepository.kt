package com.sabrina.habittrackerproduction.data

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.model.starterHabits
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Small local-first store. A replaceable boundary for Room/DataStore when sync or richer queries arrive. */
class SharedPreferencesHabitRepository(context: Context) : HabitRepository {
    private val preferences = context.getSharedPreferences("habit_tracker", Context.MODE_PRIVATE)

    override fun load(): List<Habit> {
        val saved = preferences.getString("habits", null) ?: return starterHabits
        return runCatching {
            val array = JSONArray(saved)
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                val days = item.getJSONArray("days").let { values ->
                    (0 until values.length()).map { values.getInt(it) }.toSet()
                }
                val completions = item.getJSONArray("completions").let { values ->
                    (0 until values.length()).map { values.getString(it) }.toSet()
                }
                Habit(item.getString("id"), item.getString("name"), item.getString("category"),
                    item.getString("emoji"), item.getLong("color"), item.getString("reminder"), days, completions)
            }
        }.getOrDefault(starterHabits)
    }

    override fun save(habits: List<Habit>) {
        val array = JSONArray()
        habits.forEach { habit ->
            array.put(JSONObject().apply {
                put("id", habit.id); put("name", habit.name); put("category", habit.category)
                put("emoji", habit.emoji); put("color", habit.color); put("reminder", habit.reminder)
                put("days", JSONArray(habit.days.sorted())); put("completions", JSONArray(habit.completions.sorted()))
            })
        }
        preferences.edit().putString("habits", array.toString()).apply()
    }
}
