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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID

@Composable
internal fun TopBar(onProfile: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(HabitColors.green), contentAlignment = Alignment.Center) { Text("✦", color = Color.White, fontSize = 20.sp) }
            Text("day by day", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink, letterSpacing = (-0.3).sp)
        }
        Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0xFFE7E9DF)).clickable(onClick = onProfile), contentAlignment = Alignment.Center) {
            Text("🌱", fontSize = 21.sp)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
internal fun GreetingBlock(date: LocalDate, progress: Float, completed: Int, total: Int) {
    val animated by animateFloatAsState(progress, label = "daily-progress")
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(date.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())).uppercase(), color = HabitColors.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Text(if (date == LocalDate.now()) "Make today\ncount." else "Show up for\nyourself.", color = HabitColors.ink, fontSize = 35.sp, lineHeight = 39.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.2).sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f).height(7.dp).clip(CircleShape).background(Color(0xFFE4E7DE))) {
                Box(Modifier.fillMaxWidth(animated).fillMaxHeight().clip(CircleShape).background(HabitColors.green))
            }
            Text("$completed/$total", color = HabitColors.green, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
internal fun WeekPicker(start: LocalDate, selected: LocalDate, onSelect: (LocalDate) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        (0..6).forEach { offset ->
            val date = start.plusDays(offset.toLong())
            val active = date == selected
            Column(Modifier.width(42.dp).clip(RoundedCornerShape(18.dp)).background(if (active) HabitColors.green else Color.Transparent)
                .clickable { onSelect(date) }.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(1), fontSize = 11.sp, color = if (active) Color.White.copy(alpha = .75f) else HabitColors.muted, fontWeight = FontWeight.Medium)
                Text(date.dayOfMonth.toString(), fontSize = 14.sp, color = if (active) Color.White else HabitColors.ink, fontWeight = FontWeight.Bold)
                Box(Modifier.size(4.dp).clip(CircleShape).background(if (date == LocalDate.now() && !active) HabitColors.green else if (active) Color.White.copy(alpha = .8f) else Color.Transparent))
            }
        }
    }
}

@Composable
internal fun FocusCard() {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xFFE8EFE3)).padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = .8f)), contentAlignment = Alignment.Center) { Text("☀", fontSize = 19.sp, color = HabitColors.green) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("A gentle reminder", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF36543A))
            Text("Consistency beats intensity. Keep going.", fontSize = 12.sp, color = Color(0xFF58715A))
        }
    }
}

@Composable
internal fun HabitCard(
    habit: Habit,
    checked: Boolean,
    onToggle: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val scale by animateFloatAsState(if (checked) 1.015f else 1f, label = "habit-check")
    val cardColor by animateColorAsState(if (checked) Color(0xFFEAF2E8) else Color.White, label = "habit-card-color")
    var menuExpanded by remember(habit.id) { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().scale(scale).animateContentSize().clip(RoundedCornerShape(22.dp)).background(cardColor).clickable(onClick = onToggle).padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(Color(habit.color).copy(alpha = .14f)), contentAlignment = Alignment.Center) { Text(habit.emoji, fontSize = 23.sp) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                habit.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (checked) HabitColors.muted else HabitColors.ink,
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(habit.category, fontSize = 9.sp, letterSpacing = .8.sp, fontWeight = FontWeight.Bold, color = Color(habit.color))
                Text("·", fontSize = 12.sp, color = HabitColors.muted)
                Text(habit.reminder, fontSize = 11.sp, color = HabitColors.muted)
            }
        }
        Box(Modifier.size(29.dp).clip(CircleShape).background(if (checked) HabitColors.green else Color.White).then(if (!checked) Modifier.background(Color.Transparent) else Modifier), contentAlignment = Alignment.Center) {
            Checkbox(checked = checked, onCheckedChange = { onToggle() }, modifier = Modifier.size(29.dp), colors = CheckboxDefaults.colors(checkedColor = HabitColors.green, uncheckedColor = Color(0xFFD9DDD5), checkmarkColor = Color.White))
        }
        if (onDelete != null) {
            Box {
                TextButton(onClick = { menuExpanded = true }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(30.dp)) {
                    Text("⋮", fontSize = 20.sp, color = HabitColors.muted)
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Delete habit", color = MaterialTheme.colorScheme.error) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
internal fun WeeklyInsight(habits: List<Habit>) {
    val done = habits.sumOf { it.completions.count { date -> runCatching { LocalDate.parse(date).isAfter(LocalDate.now().minusDays(7)) }.getOrDefault(false) } }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xFF252C26)).padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("THIS WEEK", fontSize = 10.sp, color = Color(0xFFB8C9B4), fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
            Text("You showed up $done times", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text("Every check-in is a vote for who you want to be.", fontSize = 11.sp, color = Color(0xFFB6BDB5))
        }
        Text("✦", fontSize = 26.sp, color = Color(0xFFD5E5B9))
    }
}

@Composable
internal fun EmptyState(onAdd: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White).padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("🌿", fontSize = 34.sp); Text("Make room for a new ritual", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
        Text("Start small. Your future self will thank you.", fontSize = 13.sp, color = HabitColors.muted)
        Button(onClick = onAdd, colors = ButtonDefaults.buttonColors(containerColor = HabitColors.green)) { Text("Create a habit") }
    }
}

