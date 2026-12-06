package com.sabrina.habittrackerproduction

import androidx.compose.ui.graphics.Color

data class Habit(
    val id: String,
    val name: String,
    val category: String,
    val emoji: String,
    val color: Long,
    val reminder: String,
    val days: Set<Int>,
    val completions: Set<String> = emptySet()
) {
    val accent: Color get() = Color(color)
}

val starterHabits = listOf(
    Habit("water", "Drink water", "WELLNESS", "💧", 0xFF6487F5, "8 glasses", setOf(1, 2, 3, 4, 5, 6, 7)),
    Habit("reading", "Read 20 pages", "LEARNING", "📚", 0xFFB18AF5, "20 min", setOf(1, 2, 3, 4, 5, 6, 7)),
    Habit("move", "Move your body", "FITNESS", "🏃", 0xFFFF9C70, "30 min", setOf(1, 2, 3, 5, 6)),
    Habit("journal", "Evening journal", "MINDFULNESS", "✍️", 0xFF45BEA0, "5 min", setOf(1, 2, 3, 4, 5, 7))
)
