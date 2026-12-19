package com.sabrina.habittrackerproduction.data

import com.sabrina.habittrackerproduction.domain.model.Habit
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

/** Owns the JSON representation used by the local habit store. */
internal object HabitJsonCodec {
    fun encode(habits: List<Habit>): String = JSONArray().apply {
        habits.forEach { habit ->
            put(JSONObject().apply {
                put("id", habit.id)
                put("name", habit.name)
                put("category", habit.category)
                put("emoji", habit.emoji)
                put("color", habit.color)
                put("reminder", habit.reminder)
                put("days", JSONArray(habit.days.sorted()))
                put("completions", JSONArray(habit.completions.sorted()))
                put("startDate", habit.startDate.toString())
            })
        }
    }.toString()

    fun decode(saved: String): Result<List<Habit>> = runCatching {
        val array = JSONArray(saved)
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            val days = item.getJSONArray("days").let { values ->
                (0 until values.length()).map { values.getInt(it) }.toSet()
            }
            val completions = item.getJSONArray("completions").let { values ->
                (0 until values.length()).map { values.getString(it) }.toSet()
            }
            Habit(
                item.getString("id"), item.getString("name"), item.getString("category"),
                item.getString("emoji"), item.getLong("color"), item.getString("reminder"), days, completions,
                if (item.has("startDate")) LocalDate.parse(item.getString("startDate")) else LocalDate.MIN
            )
        }
    }
}
