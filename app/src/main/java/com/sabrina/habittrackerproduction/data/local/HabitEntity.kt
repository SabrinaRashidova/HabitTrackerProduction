package com.sabrina.habittrackerproduction.data.local

import androidx.room.Entity

@Entity(tableName = "habits", primaryKeys = ["userId", "habitId"])
data class HabitEntity(
    val userId: String,
    val habitId: String,
    val position: Int,
    val name: String,
    val category: String,
    val emoji: String,
    val color: Long,
    val reminder: String,
    val days: String,
    val completions: String,
    val startDate: String
)

@Entity(tableName = "habit_sync_state", primaryKeys = ["userId"])
data class HabitSyncStateEntity(
    val userId: String,
    val importedLegacyData: Boolean
)
