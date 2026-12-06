package com.sabrina.habittrackerproduction.ui.components

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.ui.theme.HabitColors

import androidx.compose.animation.animateContentSize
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID

@Composable
internal fun AddHabitDialog(onDismiss: () -> Unit, onCreate: (Habit) -> Unit) {
    var name by remember { mutableStateOf("") }
    var reminder by remember { mutableStateOf("15 min") }
    var selectedDays by remember { mutableStateOf(setOf(1, 2, 3, 4, 5, 6, 7)) }
    var category by remember { mutableStateOf("WELLNESS") }
    val categories = listOf("WELLNESS", "LEARNING", "FITNESS", "MINDFULNESS")
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Create a habit", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Habit name") }, placeholder = { Text("e.g. Take a morning walk") }, singleLine = true)
                OutlinedTextField(value = reminder, onValueChange = { reminder = it }, label = { Text("Daily goal") }, singleLine = true)
                Text("CATEGORY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HabitColors.muted, letterSpacing = 1.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    categories.forEach { item ->
                        FilterChip(selected = category == item, onClick = { category = item }, label = { Text(item.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 10.sp) })
                    }
                }
                Text("REPEAT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HabitColors.muted, letterSpacing = 1.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { index, label ->
                        val day = index + 1
                        val active = day in selectedDays
                        Box(Modifier.size(34.dp).clip(CircleShape).background(if (active) HabitColors.green else Color(0xFFF0F1EC)).clickable {
                            selectedDays = if (active && selectedDays.size > 1) selectedDays - day else selectedDays + day
                        }, contentAlignment = Alignment.Center) { Text(label, color = if (active) Color.White else HabitColors.muted, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }, confirmButton = { Button(onClick = {
            val cleanName = name.trim()
            if (cleanName.isNotEmpty()) onCreate(Habit(UUID.randomUUID().toString(), cleanName, category, "✨", 0xFF7DA879, reminder.trim().ifEmpty { "Daily" }, selectedDays))
        }, enabled = name.trim().isNotEmpty(), colors = ButtonDefaults.buttonColors(containerColor = HabitColors.green)) { Text("Create habit") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = HabitColors.muted) } },
        containerColor = Color.White)
}
