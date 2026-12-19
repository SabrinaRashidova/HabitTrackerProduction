package com.sabrina.habittrackerproduction.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.model.isScheduledOn
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import com.sabrina.habittrackerproduction.ui.components.HabitCard
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.TextStyle
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.ui.res.stringResource
import com.sabrina.habittrackerproduction.R

@RequiresApi(Build.VERSION_CODES.O)
@Composable
internal fun InsightsScreen(habits: List<Habit>, modifier: Modifier = Modifier) {
    val appLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val numberFormatter = remember(appLocale) { NumberFormat.getIntegerInstance(appLocale) }
    var period by remember { mutableStateOf("Week") }
    val completed = habits.sumOf { it.completions.size }
    val best = habits.maxByOrNull { it.completions.size }
    LazyColumn(modifier.padding(horizontal = 22.dp), contentPadding = PaddingValues(top = 32.dp, bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item { Text(stringResource(R.string.your_progress), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink); Text(stringResource(R.string.small_steps_seen_over_time), fontSize = 14.sp, color = HabitColors.muted) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("$completed", stringResource(R.string.total_check_ins), "✦", Modifier.weight(1f))
                StatCard("${habits.size}", stringResource(R.string.active_habits), "🌱", Modifier.weight(1f))
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surface).padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(if (period == "Week") R.string.last_7_days else R.string.this_month), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
                    Row {
                        listOf("Week", "Month").forEach { range ->
                            TextButton(onClick = { period = range }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                                Text(stringResource(if (range == "Week") R.string.week else R.string.month), color = if (period == range) HabitColors.green else HabitColors.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                val today = LocalDate.now()
                val values: List<Int>
                val maxValue: Int
                val monthBucketLabels: List<String>
                if (period == "Week") {
                    values = (6 downTo 0).map { offset ->
                        val date = today.minusDays(offset.toLong())
                        habits.sumOf { habit ->
                            if (habit.isScheduledOn(date)) habit.completions.count { it == date.toString() } else 0
                        }
                    }
                    maxValue = (6 downTo 0).maxOfOrNull { offset ->
                        val date = today.minusDays(offset.toLong())
                        habits.count { it.isScheduledOn(date) }
                    }?.coerceAtLeast(1) ?: 1
                    monthBucketLabels = emptyList()
                } else {
                    val monthStart = today.withDayOfMonth(1)
                    val bucketCount = (today.dayOfMonth + 6) / 7
                    val buckets = (0 until bucketCount).map { index ->
                        val start = monthStart.plusDays((index * 7).toLong())
                        val end = minOf(start.plusDays(6), today)
                        generateSequence(start) { it.plusDays(1) }.takeWhile { !it.isAfter(end) }.toList()
                    }
                    values = buckets.map { dates ->
                        habits.sumOf { habit ->
                            dates.sumOf { date ->
                                if (habit.isScheduledOn(date)) habit.completions.count { it == date.toString() } else 0
                            }
                        }
                    }
                    maxValue = buckets.maxOfOrNull { dates ->
                        habits.sumOf { habit -> dates.count { habit.isScheduledOn(it) } }
                    }?.coerceAtLeast(1) ?: 1
                    monthBucketLabels = buckets.map { dates ->
                        "${numberFormatter.format(dates.first().dayOfMonth)}–${numberFormatter.format(dates.last().dayOfMonth)}"
                    }
                }
                Row(Modifier.fillMaxWidth().height(126.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    values.forEachIndexed { index, value ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.width(25.dp).height((15 + 75f * value / maxValue).dp).clip(RoundedCornerShape(8.dp)).background(if (index == values.lastIndex) HabitColors.gold else HabitColors.paleGold))
                            val label = if (period == "Week") today.minusDays((6 - index).toLong()).dayOfWeek.getDisplayName(TextStyle.SHORT, appLocale).take(1) else monthBucketLabels[index]
                            Text(label, fontSize = 10.sp, color = HabitColors.muted)
                        }
                    }
                }
            }
        }
        item { Text(stringResource(R.string.your_strongest_habit), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink) }
        if (best != null) item {
            HabitCard(habit = best, checked = false, canToggleCompletion = false, onToggle = null)
        }
    }
}

@Composable
internal fun ProfileScreen(
    habits: List<Habit>,
    email: String?,
    onSignOut: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settingsLabel = stringResource(R.string.settings)
    Column(modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.your_space), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
            IconButton(onClick = onOpenSettings, modifier = Modifier.clip(RoundedCornerShape(15.dp)).background(HabitColors.paleGold)) {
                Text(
                    "⚙",
                    modifier = Modifier.semantics { contentDescription = settingsLabel },
                    fontSize = 23.sp,
                    color = HabitColors.gold
                )
            }
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surface).padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("🌱", fontSize = 38.sp); Text(stringResource(R.string.growing_at_your_own_pace), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
            Text(email ?: stringResource(R.string.signed_in), fontSize = 13.sp, color = HabitColors.muted)
            Text(stringResource(R.string.habits_on_account, habits.size), fontSize = 13.sp, color = HabitColors.muted)
        }
        Text(stringResource(R.string.profile_quote), fontSize = 16.sp, color = HabitColors.green, lineHeight = 24.sp)
        Button(onClick = onSignOut, colors = ButtonDefaults.buttonColors(containerColor = HabitColors.green)) {
            Text(stringResource(R.string.sign_out))
        }
    }
}

@Composable
internal fun StatCard(value: String, label: String, icon: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(22.dp)).background(MaterialTheme.colorScheme.surface).padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(icon, fontSize = 20.sp, color = HabitColors.gold); Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
        Text(label, fontSize = 9.sp, letterSpacing = .7.sp, fontWeight = FontWeight.Bold, color = HabitColors.muted)
    }
}

