package com.sabrina.habittrackerproduction.ui.components

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.ui.format.localizedDisplayName
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import androidx.compose.ui.res.stringResource
import com.sabrina.habittrackerproduction.R
import com.sabrina.habittrackerproduction.ui.animation.StaggeredEntrance

@Composable
internal fun HabitFormDialog(
    habit: Habit? = null,
    hasDuplicateNameError: Boolean = false,
    onDismiss: () -> Unit,
    onNameChanged: () -> Unit,
    onSave: (Habit) -> Unit
) {
    val initialName = habit?.localizedDisplayName().orEmpty()
    var name by remember(habit?.id) { mutableStateOf(initialName) }
    var reminder by remember(habit?.id) { mutableStateOf(habit?.reminder ?: "15 min") }
    var selectedDays by remember(habit?.id) { mutableStateOf(habit?.days ?: setOf(1, 2, 3, 4, 5, 6, 7)) }
    var category by remember(habit?.id) { mutableStateOf(habit?.category ?: "WELLNESS") }
    var emoji by remember(habit?.id) { mutableStateOf(habit?.emoji ?: "💧") }
    var hasCustomEmoji by remember(habit?.id) { mutableStateOf(habit != null) }
    var iconMenuExpanded by remember(habit?.id) { mutableStateOf(false) }
    val appLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val isEditing = habit != null
    val categories = listOf("WELLNESS", "LEARNING", "FITNESS", "MINDFULNESS")
    AlertDialog(onDismissRequest = onDismiss, title = { Text(stringResource(if (isEditing) R.string.edit_habit else R.string.create_habit), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                StaggeredEntrance(0, modifier = Modifier.fillMaxWidth()) { OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        onNameChanged()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.habit_name)) },
                    placeholder = { Text(stringResource(R.string.habit_name_example)) },
                    singleLine = true,
                    isError = hasDuplicateNameError,
                    supportingText = if (hasDuplicateNameError) {
                        { Text(stringResource(R.string.duplicate_habit)) }
                    } else {
                        null
                    }
                ) }
                StaggeredEntrance(1, modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = reminder, onValueChange = { reminder = it }, label = { Text(stringResource(R.string.daily_goal)) }, singleLine = true)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.habit_icon), modifier = Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = HabitColors.muted)
                    Box {
                        OutlinedButton(onClick = { iconMenuExpanded = true }) {
                            Text(emoji, fontSize = 21.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.choose_habit_icon))
                        }
                        DropdownMenu(
                            expanded = iconMenuExpanded,
                            onDismissRequest = { iconMenuExpanded = false },
                            modifier = Modifier.width(272.dp).heightIn(max = 250.dp)
                        ) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                habitIconOptions.forEach { option ->
                                    val iconDescription = stringResource(R.string.select_habit_icon, option)
                                    Box(
                                        Modifier.size(44.dp)
                                            .clip(CircleShape)
                                            .background(if (emoji == option) HabitColors.paleGreen else Color.Transparent)
                                            .clickable(role = Role.Button) {
                                                emoji = option
                                                hasCustomEmoji = true
                                                iconMenuExpanded = false
                                            }
                                            .semantics {
                                                contentDescription = iconDescription
                                                selected = emoji == option
                                            },
                                        contentAlignment = Alignment.Center
                                    ) { Text(option, fontSize = 23.sp) }
                                }
                            }
                        }
                    }
                }
                StaggeredEntrance(2) { Text(stringResource(R.string.category), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HabitColors.muted, letterSpacing = 1.sp) }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = {
                                category = item
                                if (!hasCustomEmoji) emoji = item.defaultHabitIcon()
                            },
                            label = {
                                Text(
                                    stringResource(item.toCategoryString()),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
                Text(stringResource(R.string.repeat), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HabitColors.muted, letterSpacing = 1.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    DayOfWeek.values().forEach { weekDay ->
                        val day = weekDay.value
                        val label = weekDay.getDisplayName(TextStyle.SHORT, appLocale)
                        val active = day in selectedDays
                        val dayColor by animateColorAsState(
                            targetValue = if (active) HabitColors.green else MaterialTheme.colorScheme.surfaceVariant,
                            animationSpec = tween(180),
                            label = "repeat-day-color-$day"
                        )
                        val dayScale by animateFloatAsState(
                            targetValue = if (active) 1f else .96f,
                            animationSpec = spring(dampingRatio = .55f, stiffness = 520f),
                            label = "repeat-day-scale-$day"
                        )
                        Box(
                            Modifier.weight(1f).scale(dayScale).heightIn(min = 40.dp).clip(CircleShape)
                                .background(dayColor)
                                .clickable {
                                    selectedDays = if (active && selectedDays.size > 1) selectedDays - day else selectedDays + day
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (active) Color.White else HabitColors.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }, confirmButton = { Button(onClick = {
            val cleanName = name.trim()
            if (cleanName.isNotEmpty()) {
                val savedHabit = habit?.copy(
                    name = if (cleanName == initialName) habit.name else cleanName,
                    category = category,
                    reminder = reminder.trim().ifEmpty { "Daily" },
                    days = selectedDays,
                    emoji = emoji
                ) ?: Habit(
                    id = UUID.randomUUID().toString(),
                    name = cleanName,
                    category = category,
                    emoji = emoji,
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

private val habitIconOptions = listOf(
    "💧", "📚", "🏃", "✍️", "🧘", "🌱", "🧠", "💪", "🥗", "😴",
    "🎯", "🧹", "🎨", "💻", "🚶", "🧑‍💻", "🎵", "🪴", "🍎", "☀️"
)

private fun String.defaultHabitIcon(): String = when (this) {
    "LEARNING" -> "📚"
    "FITNESS" -> "🏃"
    "MINDFULNESS" -> "🧘"
    else -> "💧"
}

@androidx.annotation.StringRes
private fun String.toCategoryString(): Int = when (this) {
    "WELLNESS" -> R.string.category_wellness
    "LEARNING" -> R.string.category_learning
    "FITNESS" -> R.string.category_fitness
    else -> R.string.category_mindfulness
}
