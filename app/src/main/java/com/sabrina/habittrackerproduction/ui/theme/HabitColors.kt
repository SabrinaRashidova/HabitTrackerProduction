package com.sabrina.habittrackerproduction.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Shared palette used by the habit screens. */
internal object HabitColors {
    val ink: Color @Composable get() = MaterialTheme.colorScheme.onBackground
    val muted: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
    val canvas: Color @Composable get() = MaterialTheme.colorScheme.background
    val green: Color @Composable get() = MaterialTheme.colorScheme.primary
    val paleGreen: Color @Composable get() = MaterialTheme.colorScheme.secondaryContainer
    val gold: Color @Composable get() = MaterialTheme.colorScheme.tertiary
    val paleGold: Color @Composable get() = MaterialTheme.colorScheme.tertiaryContainer
}
