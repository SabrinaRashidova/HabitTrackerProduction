package com.sabrina.habittrackerproduction.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import androidx.compose.ui.res.stringResource
import com.sabrina.habittrackerproduction.R

@Composable
internal fun TopBar(onProfile: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(HabitColors.green), contentAlignment = Alignment.Center) { Text("✦", color = HabitColors.gold, fontSize = 20.sp) }
            Text(stringResource(R.string.app_name), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink, letterSpacing = (-0.3).sp)
        }
        Box(Modifier.size(42.dp).clip(CircleShape).background(HabitColors.paleGreen).clickable(onClick = onProfile), contentAlignment = Alignment.Center) {
            Text("🌱", fontSize = 21.sp)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
internal fun GreetingBlock(date: LocalDate, progress: Float, completed: Int, total: Int) {
    val appLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val animated by animateFloatAsState(progress, label = "daily-progress")
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        val dateFormatter = remember(appLocale) {
            java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d", appLocale)
        }
        Text(date.format(dateFormatter).uppercase(appLocale), color = HabitColors.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Text(stringResource(if (date == LocalDate.now()) R.string.make_today_count else R.string.show_up_for_yourself), color = HabitColors.ink, fontSize = 35.sp, lineHeight = 39.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.2).sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f).height(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                Box(Modifier.fillMaxWidth(animated).fillMaxHeight().clip(CircleShape).background(HabitColors.gold))
            }
            Text(
                text = if (total == 0) "—" else "$completed/$total",
                color = HabitColors.green,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
internal fun WeekPicker(
    start: LocalDate,
    selected: LocalDate,
    canMoveForward: Boolean,
    onSelect: (LocalDate) -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onOpenCalendar: () -> Unit,
    onGoToToday: () -> Unit
) {
    val appLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val dateFormatter = remember(appLocale) { java.time.format.DateTimeFormatter.ofPattern("MMM d", appLocale) }
    val previousWeekDescription = stringResource(R.string.previous_week)
    val nextWeekDescription = stringResource(R.string.next_week)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.week_range, start.format(dateFormatter), start.plusDays(6).format(dateFormatter)),
                modifier = Modifier.weight(1f),
                color = HabitColors.muted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(onClick = onPreviousWeek) {
                Text("‹", Modifier.semantics { contentDescription = previousWeekDescription }, color = HabitColors.green, fontSize = 25.sp)
            }
            IconButton(onClick = onNextWeek, enabled = canMoveForward) {
                Text("›", Modifier.semantics { contentDescription = nextWeekDescription }, color = if (canMoveForward) HabitColors.green else HabitColors.muted, fontSize = 25.sp)
            }
            TextButton(onClick = onOpenCalendar, contentPadding = PaddingValues(horizontal = 8.dp)) {
                Text(stringResource(R.string.calendar), color = HabitColors.green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            if (selected != LocalDate.now()) {
                TextButton(onClick = onGoToToday, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Text(stringResource(R.string.today), color = HabitColors.green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        (0..6).forEach { offset ->
            val date = start.plusDays(offset.toLong())
            val active = date == selected
            Column(Modifier.width(42.dp).clip(RoundedCornerShape(18.dp)).background(if (active) HabitColors.green else Color.Transparent)
                .clickable { onSelect(date) }.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(date.dayOfWeek.getDisplayName(TextStyle.SHORT, appLocale), fontSize = 11.sp, color = if (active) Color.White.copy(alpha = .75f) else HabitColors.muted, fontWeight = FontWeight.Medium, maxLines = 1)
                Text(date.dayOfMonth.toString(), fontSize = 14.sp, color = if (active) Color.White else HabitColors.ink, fontWeight = FontWeight.Bold)
                Box(Modifier.size(4.dp).clip(CircleShape).background(if (date == LocalDate.now() && !active) HabitColors.gold else if (active) Color.White.copy(alpha = .8f) else Color.Transparent))
            }
        }
        }
    }
}

@Composable
internal fun FocusCard() {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(HabitColors.paleGold).padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface.copy(alpha = .8f)), contentAlignment = Alignment.Center) { Text("☀", fontSize = 19.sp, color = HabitColors.gold) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(stringResource(R.string.gentle_reminder), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
            Text(stringResource(R.string.consistency_reminder), fontSize = 12.sp, color = HabitColors.muted)
        }
    }
}

@Composable
internal fun HabitCard(
    habit: Habit,
    checked: Boolean,
    canToggleCompletion: Boolean = true,
    onToggle: (() -> Unit)?,
    onDelete: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null
) {
    val scale by animateFloatAsState(if (checked) 1.015f else 1f, label = "habit-check")
    val cardColor by animateColorAsState(
        if (checked) HabitColors.paleGreen else MaterialTheme.colorScheme.surface,
        label = "habit-card-color"
    )
    var menuExpanded by remember(habit.id) { mutableStateOf(false) }
    var confirmDelete by remember(habit.id) { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().scale(scale).animateContentSize().clip(RoundedCornerShape(22.dp))
            .background(cardColor)
            .then(
                if (canToggleCompletion && onToggle != null) {
                    Modifier.clickable(onClick = { onToggle() })
                } else {
                    Modifier
                }
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(16.dp))
                .background(Color(habit.color).copy(alpha = .14f)),
            contentAlignment = Alignment.Center
        ) { Text(habit.emoji, fontSize = 23.sp) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                habit.localizedDisplayName(),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (checked) HabitColors.muted else HabitColors.ink,
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    stringResource(habit.category.localizedCategory()),
                    fontSize = 9.sp,
                    letterSpacing = .8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(habit.color)
                )
                Text("·", fontSize = 12.sp, color = HabitColors.muted)
                Text(habit.reminder, fontSize = 11.sp, color = HabitColors.muted)
            }
        }
        if (onToggle != null) {
            Box(
                Modifier.size(29.dp).clip(CircleShape)
                    .background(if (checked) HabitColors.green else MaterialTheme.colorScheme.surface)
                    .then(if (!checked) Modifier.background(Color.Transparent) else Modifier),
                contentAlignment = Alignment.Center
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { onToggle() },
                    enabled = canToggleCompletion,
                    modifier = Modifier.size(29.dp),
                    colors = CheckboxDefaults.colors(
                        checkedColor = HabitColors.green,
                        uncheckedColor = MaterialTheme.colorScheme.outlineVariant,
                        checkmarkColor = Color.White
                    )
                )
            }
        }
        if (onDelete != null || onEdit != null) {
            Box {
                TextButton(
                    onClick = { menuExpanded = true },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(30.dp)
                ) {
                    Text("⋮", fontSize = 20.sp, color = HabitColors.muted)
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    if (onEdit != null) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.edit_habit)) },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                    }
                    if (onDelete != null) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.delete_habit), color = MaterialTheme.colorScheme.error) },
                        onClick = {
                            menuExpanded = false
                            confirmDelete = true
                        }
                    )
                    }
                }
            }
        }
    }

    if (confirmDelete && onDelete != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_habit_confirmation_title)) },
            text = { Text(stringResource(R.string.delete_habit_confirmation_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    }
                ) {
                    Text(stringResource(R.string.delete_habit), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@androidx.annotation.StringRes
private fun String.localizedCategory(): Int = when (uppercase(Locale.ROOT)) {
    "WELLNESS" -> R.string.category_wellness
    "LEARNING" -> R.string.category_learning
    "FITNESS" -> R.string.category_fitness
    "MINDFULNESS" -> R.string.category_mindfulness
    else -> R.string.category
}

@Composable
internal fun Habit.localizedDisplayName(): String = when {
    id == "water" && name == "Drink water" -> stringResource(R.string.starter_habit_water)
    id == "reading" && name == "Read 20 pages" -> stringResource(R.string.starter_habit_reading)
    id == "move" && name == "Move your body" -> stringResource(R.string.starter_habit_movement)
    id == "journal" && name == "Evening journal" -> stringResource(R.string.starter_habit_journal)
    else -> name
}

@Composable
internal fun EmptyState(onAdd: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surface).padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("🌿", fontSize = 34.sp); Text(stringResource(R.string.make_room_for_ritual), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
        Text(stringResource(R.string.future_self_thanks), fontSize = 13.sp, color = HabitColors.muted)
        Button(onClick = onAdd, colors = ButtonDefaults.buttonColors(containerColor = HabitColors.green)) { Text(stringResource(R.string.create_habit)) }
    }
}

