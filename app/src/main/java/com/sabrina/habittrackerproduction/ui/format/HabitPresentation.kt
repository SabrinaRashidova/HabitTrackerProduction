package com.sabrina.habittrackerproduction.ui.format

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sabrina.habittrackerproduction.R
import com.sabrina.habittrackerproduction.domain.model.Habit
import java.util.Locale

@StringRes
internal fun String.localizedCategory(): Int = when (uppercase(Locale.ROOT)) {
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
