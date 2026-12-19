package com.sabrina.habittrackerproduction.ui

import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.model.isScheduledOn
import com.sabrina.habittrackerproduction.ui.components.HabitFormDialog
import com.sabrina.habittrackerproduction.ui.screens.InsightsScreen
import com.sabrina.habittrackerproduction.ui.screens.ProfileScreen
import com.sabrina.habittrackerproduction.ui.screens.TodayScreen
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import com.sabrina.habittrackerproduction.ui.viewmodel.HabitTrackerViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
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
    val habits = state.habits
    val selectedDate = state.selectedDate
    val canToggleCompletion = selectedDate == LocalDate.now()
    val scheduledHabits = habits.filter { it.isScheduledOn(selectedDate) }
    val completed = scheduledHabits.count { selectedDate.toString() in it.completions }
    val progress = if (scheduledHabits.isEmpty()) 0f else completed.toFloat() / scheduledHabits.size

    Scaffold(
        containerColor = HabitColors.canvas,
        bottomBar = { HabitNavigationBar(state.selectedTab, viewModel::selectTab) }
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
        HabitFormDialog(
            habit = state.habitBeingEdited,
            hasDuplicateNameError = state.hasDuplicateHabitName,
            onDismiss = viewModel::dismissAddHabitDialog,
            onNameChanged = viewModel::clearDuplicateHabitNameError,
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
