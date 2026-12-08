package com.sabrina.habittrackerproduction.ui

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.ui.components.AddHabitDialog
import com.sabrina.habittrackerproduction.ui.components.EmptyState
import com.sabrina.habittrackerproduction.ui.components.FocusCard
import com.sabrina.habittrackerproduction.ui.components.GreetingBlock
import com.sabrina.habittrackerproduction.ui.components.HabitCard
import com.sabrina.habittrackerproduction.ui.components.TopBar
import com.sabrina.habittrackerproduction.ui.components.WeekPicker
import com.sabrina.habittrackerproduction.ui.components.WeeklyInsight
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

@Composable
internal fun HabitTrackerScreen(
    viewModel: HabitTrackerViewModel,
    userEmail: String?,
    onSignOut: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val habits = state.habits
    val selectedDate = state.selectedDate
    val completed = habits.count { selectedDate.toString() in it.completions }
    val progress = if (habits.isEmpty()) 0f else completed.toFloat() / habits.size

    androidx.compose.runtime.LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is HabitTrackerEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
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
                habits = habits,
                selectedDate = selectedDate,
                completed = completed,
                progress = progress,
                modifier = Modifier.fillMaxSize().padding(padding),
                onDateSelected = viewModel::selectDate,
                onHabitToggle = viewModel::toggleCompletion,
                onHabitDelete = viewModel::deleteHabit,
                onAddHabit = viewModel::showAddHabitDialog,
                onProfile = { viewModel.selectTab(2) }
            )
            1 -> InsightsScreen(habits, Modifier.fillMaxSize().padding(padding))
            else -> ProfileScreen(
                habits = habits,
                email = userEmail,
                onSignOut = onSignOut,
                modifier = Modifier.fillMaxSize().padding(padding)
            )
        }
    }

    if (state.isAddHabitDialogVisible) {
        AddHabitDialog(
            onDismiss = viewModel::dismissAddHabitDialog,
            onCreate = viewModel::addHabit
        )
    }
}

@Composable
private fun HabitNavigationBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
        listOf("Today" to "⌂", "Insights" to "◒", "You" to "○").forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                icon = { Text(item.second, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                label = { Text(item.first, fontSize = 11.sp) },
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
    selectedDate: LocalDate,
    completed: Int,
    progress: Float,
    modifier: Modifier,
    onDateSelected: (LocalDate) -> Unit,
    onHabitToggle: (String) -> Unit,
    onHabitDelete: (String) -> Unit,
    onAddHabit: () -> Unit,
    onProfile: () -> Unit
) {
    val weekStart = LocalDate.now().with(java.time.DayOfWeek.MONDAY)
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item { TopBar(onProfile) }
        item { GreetingBlock(selectedDate, progress, completed, habits.size) }
        item { WeekPicker(weekStart, selectedDate, onDateSelected) }
        item { FocusCard() }
        item { HabitListHeader(selectedDate, onAddHabit) }
        if (habits.isEmpty()) item { EmptyState(onAddHabit) }
        items(habits, key = Habit::id) { habit ->
            HabitCard(
                habit = habit,
                checked = selectedDate.toString() in habit.completions,
                onToggle = { onHabitToggle(habit.id) },
                onDelete = { onHabitDelete(habit.id) }
            )
        }
        item { WeeklyInsight(habits) }
    }
}

@Composable
private fun HabitListHeader(date: LocalDate, onAddHabit: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(if (date == LocalDate.now()) "Your habits" else "Habits", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
            Text("A little progress adds up.", fontSize = 13.sp, color = HabitColors.muted)
        }
        TextButton(onClick = onAddHabit) { Text("＋  Add", color = HabitColors.green, fontWeight = FontWeight.SemiBold) }
    }
}
