package com.sabrina.habittrackerproduction.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.habittrackerproduction.R
import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.ui.components.EmptyState
import com.sabrina.habittrackerproduction.ui.components.FocusCard
import com.sabrina.habittrackerproduction.ui.components.GreetingBlock
import com.sabrina.habittrackerproduction.ui.components.HabitCard
import com.sabrina.habittrackerproduction.ui.components.TopBar
import com.sabrina.habittrackerproduction.ui.components.WeekPicker
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import com.sabrina.habittrackerproduction.ui.animation.StaggeredEntrance
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
internal fun TodayScreen(
    habits: List<Habit>,
    hasHabitsInAccount: Boolean,
    selectedDate: LocalDate,
    canToggleCompletion: Boolean,
    completed: Int,
    progress: Float,
    modifier: Modifier,
    onDateSelected: (LocalDate) -> Unit,
    onHabitToggle: (String) -> Unit,
    onHabitDelete: (String) -> Unit,
    onHabitEdit: (Habit) -> Unit,
    onAddHabit: () -> Unit,
    onAddSuggestion: (Habit) -> Unit,
    onProfile: () -> Unit
) {
    val weekStart = LocalDate.now().with(java.time.DayOfWeek.MONDAY)
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()
    var celebrationId by remember { mutableIntStateOf(0) }
    var previousCompleted by remember { mutableIntStateOf(completed) }
    LaunchedEffect(selectedDate, completed) {
        if (selectedDate == LocalDate.now() && completed > previousCompleted) celebrationId++
        previousCompleted = completed
    }
    Box(modifier) {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
      ) {
        item { StaggeredEntrance(0) { TopBar(onProfile) } }
        item {
            StaggeredEntrance(1, modifier = Modifier.graphicsLayer {
                // Move the hero more slowly than the list for a subtle depth effect.
                val greetingOffset = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == 1 }?.offset ?: 0
                translationY = -greetingOffset * .14f
            }) { GreetingBlock(selectedDate, progress, completed, habits.size) }
        }
        item {
            StaggeredEntrance(2) { WeekPicker(
                start = selectedDate.with(java.time.DayOfWeek.MONDAY),
                selected = selectedDate,
                canMoveForward = selectedDate.with(java.time.DayOfWeek.MONDAY).isBefore(weekStart),
                onSelect = onDateSelected,
                onPreviousWeek = { onDateSelected(selectedDate.minusWeeks(1)) },
                onNextWeek = { onDateSelected(minOf(selectedDate.plusWeeks(1), LocalDate.now())) },
                onOpenCalendar = { showCalendar = true },
                onGoToToday = { onDateSelected(LocalDate.now()) }
            ) }
        }
        item { StaggeredEntrance(3) { FocusCard() } }
        item { StaggeredEntrance(4) { HabitListHeader(selectedDate, onAddHabit) } }
        if (habits.isEmpty()) {
            item {
                if (hasHabitsInAccount) NoHabitsScheduledState()
                else EmptyState(onAddHabit, onAddSuggestion)
            }
        }
        itemsIndexed(habits, key = { _, habit -> habit.id }) { index, habit ->
            StaggeredEntrance(index + 5) {
                HabitCard(
                    habit = habit,
                    checked = selectedDate.toString() in habit.completions,
                    canToggleCompletion = canToggleCompletion,
                    onToggle = { onHabitToggle(habit.id) },
                    onDelete = { onHabitDelete(habit.id) },
                    onEdit = { onHabitEdit(habit) }
                )
            }
        }
      }
      CompletionCelebration(celebrationId)
    }

    if (showCalendar) {
        val today = LocalDate.now()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            yearRange = 1900..today.year,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate() <= LocalDate.now()

                override fun isSelectableYear(year: Int): Boolean = year <= LocalDate.now().year
            }
        )
        DatePickerDialog(
            onDismissRequest = { showCalendar = false },
            confirmButton = {
                TextButton(
                    enabled = datePickerState.selectedDateMillis != null,
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onDateSelected(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                        }
                        showCalendar = false
                    }
                ) { Text(stringResource(R.string.done)) }
            },
            dismissButton = {
                TextButton(onClick = { showCalendar = false }) { Text(stringResource(R.string.cancel)) }
            }
        ) {
            DatePicker(state = datePickerState, showModeToggle = false)
        }
    }
}

@Composable
private fun CompletionCelebration(trigger: Int) {
    var visible by remember { mutableStateOf(false) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            visible = true
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(1050, easing = FastOutSlowInEasing))
            delay(120)
            visible = false
        }
    }
    if (visible) {
        val phase = progress.value
        val gold = HabitColors.gold
        val green = HabitColors.green
        val particleColors = listOf(HabitColors.gold, HabitColors.green, Color(0xFF9CCB8C), Color(0xFFFFC857), Color(0xFF75A9A0))
        Canvas(Modifier.fillMaxSize()) {
            val centerX = size.width / 2f
            val centerY = size.height * .43f
            val travel = size.minDimension * .32f * phase
            repeat(26) { index ->
                val angle = (index * 137.5f) * (Math.PI.toFloat() / 180f)
                val distance = travel * (.38f + (index % 7) / 10f)
                val x = centerX + cos(angle) * distance
                val y = centerY + sin(angle) * distance + phase * phase * size.height * .12f
                val alpha = (1f - phase).coerceIn(0f, 1f)
                val particleSize = (5f + (index % 4) * 2f) * (1f - phase * .45f)
                if (index % 2 == 0) {
                    drawCircle(particleColors[index % particleColors.size].copy(alpha = alpha), particleSize / 2f, androidx.compose.ui.geometry.Offset(x, y))
                } else {
                    rotate(degrees = phase * 540f + index * 19f, pivot = androidx.compose.ui.geometry.Offset(x, y)) {
                        drawRoundRect(
                            color = particleColors[index % particleColors.size].copy(alpha = alpha),
                            topLeft = androidx.compose.ui.geometry.Offset(x - particleSize / 2, y - particleSize),
                            size = androidx.compose.ui.geometry.Size(particleSize, particleSize * 2),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(particleSize)
                        )
                    }
                }
            }
            val ringRadius = 38.dp.toPx() + phase * 100.dp.toPx()
            drawCircle(gold.copy(alpha = (1f - phase).coerceIn(0f, 1f)), ringRadius, androidx.compose.ui.geometry.Offset(centerX, centerY), style = Stroke(width = 3.dp.toPx()))
        }
        val badgeScale = if (phase < .28f) .72f + phase * 1.25f else 1f - (phase - .28f).coerceAtLeast(0f) * .25f
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Surface(
                modifier = Modifier.size(82.dp).scale(badgeScale).alpha((1f - phase * .72f).coerceIn(0f, 1f)),
                shape = CircleShape,
                color = green,
                shadowElevation = 18.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("✓", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun NoHabitsScheduledState() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = HabitColors.paleGreen
    ) {
        Text(
            text = stringResource(R.string.no_habits_scheduled),
            modifier = Modifier.padding(20.dp),
            color = HabitColors.ink,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun HabitListHeader(date: LocalDate, onAddHabit: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(stringResource(if (date == LocalDate.now()) R.string.your_habits else R.string.habits), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
            Text(stringResource(R.string.little_progress_adds_up), fontSize = 13.sp, color = HabitColors.muted)
            if (date != LocalDate.now()) {
                Text(stringResource(R.string.check_ins_only_today), fontSize = 12.sp, color = HabitColors.muted)
            }
        }
        TextButton(
            onClick = onAddHabit,
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp),
            colors = ButtonDefaults.textButtonColors(contentColor = HabitColors.green)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(Modifier.size(28.dp), shape = CircleShape, color = HabitColors.green, contentColor = MaterialTheme.colorScheme.onPrimary) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("+", modifier = Modifier.offset(y = (-1).dp), fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 18.sp)
                    }
                }
                Text(stringResource(R.string.add_habit_button), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
