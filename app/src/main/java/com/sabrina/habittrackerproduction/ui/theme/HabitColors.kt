package com.sabrina.habittrackerproduction.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Shared palette used by the habit screens. */
internal object HabitColors {
    val ink = Color(0xFF20231F)
    val muted = Color(0xFF888D84)
    val canvas = Color(0xFFF6F7F2)
    val green = Color(0xFF557A56)
    val paleGreen = Color(0xFFE8EFE3)

    val scheme = lightColorScheme(
        primary = green,
        onPrimary = Color.White,
        background = canvas,
        surface = Color.White,
        onSurface = ink
    )
}
