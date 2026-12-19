package com.sabrina.habittrackerproduction.ui

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.model.isScheduledOn
import com.sabrina.habittrackerproduction.ui.components.AddHabitDialog
import com.sabrina.habittrackerproduction.ui.components.EmptyState
import com.sabrina.habittrackerproduction.ui.components.FocusCard
import com.sabrina.habittrackerproduction.ui.components.GreetingBlock
import com.sabrina.habittrackerproduction.ui.components.HabitCard
import com.sabrina.habittrackerproduction.ui.components.TopBar
import com.sabrina.habittrackerproduction.ui.components.WeekPicker
import com.sabrina.habittrackerproduction.ui.screens.InsightsScreen
import com.sabrina.habittrackerproduction.ui.screens.ProfileScreen
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import com.sabrina.habittrackerproduction.ui.viewmodel.HabitTrackerEvent
import com.sabrina.habittrackerproduction.ui.viewmodel.HabitTrackerViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneOffset
import androidx.compose.runtime.saveable.rememberSaveable
import com.sabrina.habittrackerproduction.ui.settings.SettingsSheet
import androidx.compose.ui.res.stringResource
import com.sabrina.habittrackerproduction.R

@Composable
internal fun HabitTrackerScreen(
    viewModel: HabitTrackerViewModel,
    userEmail: String?,
    onSignOut: () -> Unit,
    languageTag: String,
    darkTheme: Boolean,
    onLanguageSelected: (String) -> Unit,
    onDarkThemeChanged: (Boolean) -> Unit
) {
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val habits = state.habits
    val duplicateHabitMessage = stringResource(R.string.duplicate_habit)
    val selectedDate = state.selectedDate
    val canToggleCompletion = selectedDate == LocalDate.now()
    val scheduledHabits = habits.filter { it.isScheduledOn(selectedDate) }
    val completed = scheduledHabits.count { selectedDate.toString() in it.completions }
    val progress = if (scheduledHabits.isEmpty()) 0f else completed.toFloat() / scheduledHabits.size

    androidx.compose.runtime.LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                HabitTrackerEvent.ShowDuplicateHabitMessage -> snackbarHostState.showSnackbar(duplicateHabitMessage)
            }
        }
    }

    Scaffold(
        containerColor = HabitColors.canvas,
        bottomBar = { HabitNavigationBar(state.selectedTab, viewModel::selectTab) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when (state.selectedTab) {
            0 -> TodayScreen(
                habits = scheduledHabits,
                hasHabitsInAccount = habits.isNotEmpty(),
                selectedDate = selectedDate,
                canToggleCompletion = canToggleCompletion,
                completed = completed,
                progress = progress,
                modifier = Modifier.fillMaxSize().padding(padding),
                onDateSelected = viewModel::selectDate,
                onHabitToggle = viewModel::toggleCompletion,
                onHabitDelete = viewModel::deleteHabit,
                onHabitEdit = viewModel::showEditHabitDialog,
                onAddHabit = viewModel::showAddHabitDialog,
                onProfile = { viewModel.selectTab(2) }
            )
            1 -> InsightsScreen(habits, Modifier.fillMaxSize().padding(padding))
            else -> ProfileScreen(
                habits = habits,
                email = userEmail,
                onSignOut = onSignOut,
                onOpenSettings = { showSettings = true },
                modifier = Modifier.fillMaxSize().padding(padding)
            )
        }
    }

    if (state.isAddHabitDialogVisible) {
        AddHabitDialog(
            habit = state.habitBeingEdited,
            onDismiss = viewModel::dismissAddHabitDialog,
            onSave = viewModel::saveHabit
        )
    }

    if (showSettings) {
        SettingsSheet(
            languageTag = languageTag,
            darkTheme = darkTheme,
            onLanguageSelected = onLanguageSelected,
            onDarkThemeChanged = onDarkThemeChanged,
            onDismiss = { showSettings = false }
        )
    }
}

@Composable
private fun HabitNavigationBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
        listOf(R.string.today to "⌂", R.string.insights to "◒", R.string.you to "○").forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                icon = { Text(item.second, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                label = { Text(stringResource(item.first), fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = HabitColors.green,
                    selectedTextColor = HabitColors.green,
                    indicatorColor = HabitColors.paleGreen,
                    unselectedIconColor = HabitColors.muted,
                    unselectedTextColor = HabitColors.muted
                )
            )
        }
    }
}

@Composable
private fun TodayScreen(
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
    onProfile: () -> Unit
) {
    val weekStart = LocalDate.now().with(java.time.DayOfWeek.MONDAY)
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item { TopBar(onProfile) }
        item { GreetingBlock(selectedDate, progress, completed, habits.size) }
        item {
            WeekPicker(
                start = selectedDate.with(java.time.DayOfWeek.MONDAY),
                selected = selectedDate,
                canMoveForward = selectedDate.with(java.time.DayOfWeek.MONDAY).isBefore(weekStart),
                onSelect = onDateSelected,
                onPreviousWeek = { onDateSelected(selectedDate.minusWeeks(1)) },
                onNextWeek = { onDateSelected(minOf(selectedDate.plusWeeks(1), LocalDate.now())) },
                onOpenCalendar = { showCalendar = true },
                onGoToToday = { onDateSelected(LocalDate.now()) }
            )
        }
        item { FocusCard() }
        item { HabitListHeader(selectedDate, onAddHabit) }
        if (habits.isEmpty()) {
            item {
                if (hasHabitsInAccount) NoHabitsScheduledState()
                else EmptyState(onAddHabit)
            }
        }
        items(habits, key = Habit::id) { habit ->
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
        TextButton(onClick = onAddHabit) { Text(stringResource(R.string.add), color = HabitColors.green, fontWeight = FontWeight.SemiBold) }
    }
}
