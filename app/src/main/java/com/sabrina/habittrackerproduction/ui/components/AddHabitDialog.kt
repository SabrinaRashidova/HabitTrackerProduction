package com.sabrina.habittrackerproduction.ui.components

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID
import java.time.LocalDate
import androidx.compose.ui.res.stringResource
import com.sabrina.habittrackerproduction.R

@Composable
internal fun AddHabitDialog(
    habit: Habit? = null,
    hasDuplicateNameError: Boolean = false,
    onDismiss: () -> Unit,
    onNameChanged: () -> Unit,
    onSave: (Habit) -> Unit
) {
    var name by remember(habit?.id) { mutableStateOf(habit?.name.orEmpty()) }
    var reminder by remember(habit?.id) { mutableStateOf(habit?.reminder ?: "15 min") }
    var selectedDays by remember(habit?.id) { mutableStateOf(habit?.days ?: setOf(1, 2, 3, 4, 5, 6, 7)) }
    var category by remember(habit?.id) { mutableStateOf(habit?.category ?: "WELLNESS") }
    val isEditing = habit != null
    val categories = listOf("WELLNESS", "LEARNING", "FITNESS", "MINDFULNESS")
    AlertDialog(onDismissRequest = onDismiss, title = { Text(stringResource(if (isEditing) R.string.edit_habit else R.string.create_habit), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        onNameChanged()
                    },
                    label = { Text(stringResource(R.string.habit_name)) },
                    placeholder = { Text(stringResource(R.string.habit_name_example)) },
                    singleLine = true,
                    isError = hasDuplicateNameError,
                    supportingText = if (hasDuplicateNameError) {
                        { Text(stringResource(R.string.duplicate_habit)) }
                    } else {
                        null
                    }
                )
                OutlinedTextField(value = reminder, onValueChange = { reminder = it }, label = { Text(stringResource(R.string.daily_goal)) }, singleLine = true)
                Text(stringResource(R.string.category), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HabitColors.muted, letterSpacing = 1.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    categories.forEach { item ->
                        FilterChip(selected = category == item, onClick = { category = item }, label = { Text(stringResource(item.toCategoryString()), fontSize = 10.sp) })
                    }
                }
                Text(stringResource(R.string.repeat), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HabitColors.muted, letterSpacing = 1.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { index, label ->
                        val day = index + 1
                        val active = day in selectedDays
                        Box(Modifier.size(34.dp).clip(CircleShape).background(if (active) HabitColors.green else MaterialTheme.colorScheme.surfaceVariant).clickable {
                            selectedDays = if (active && selectedDays.size > 1) selectedDays - day else selectedDays + day
                        }, contentAlignment = Alignment.Center) { Text(label, color = if (active) Color.White else HabitColors.muted, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }, confirmButton = { Button(onClick = {
            val cleanName = name.trim()
            if (cleanName.isNotEmpty()) {
                val savedHabit = habit?.copy(
                    name = cleanName,
                    category = category,
                    reminder = reminder.trim().ifEmpty { "Daily" },
                    days = selectedDays
                ) ?: Habit(
                    id = UUID.randomUUID().toString(),
                    name = cleanName,
                    category = category,
                    emoji = "✨",
                    color = 0xFF7DA879,
                    reminder = reminder.trim().ifEmpty { "Daily" },
                    days = selectedDays,
                    startDate = LocalDate.now()
                )
                onSave(savedHabit)
            }
        }, enabled = name.trim().isNotEmpty(), colors = ButtonDefaults.buttonColors(containerColor = HabitColors.green)) { Text(stringResource(if (isEditing) R.string.update_habit else R.string.create_habit_action)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = HabitColors.muted) } },
        containerColor = MaterialTheme.colorScheme.surface)
}

@androidx.annotation.StringRes
private fun String.toCategoryString(): Int = when (this) {
    "WELLNESS" -> R.string.category_wellness
    "LEARNING" -> R.string.category_learning
    "FITNESS" -> R.string.category_fitness
    else -> R.string.category_mindfulness
}
