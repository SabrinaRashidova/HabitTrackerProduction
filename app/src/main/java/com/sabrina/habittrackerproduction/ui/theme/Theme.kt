package com.sabrina.habittrackerproduction.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB3D5A9),
    onPrimary = Color(0xFF1C381E),
    secondary = Color(0xFFD0E8C7),
    secondaryContainer = Color(0xFF344A34),
    onSecondaryContainer = Color(0xFFE0F2D9),
    tertiary = Color(0xFFFFD166),
    tertiaryContainer = Color(0xFF4A3A17),
    onTertiaryContainer = Color(0xFFFFE8B0),
    background = Color(0xFF151610),
    onBackground = Color(0xFFF0EEE4),
    surface = Color(0xFF201F18),
    onSurface = Color(0xFFE4E9DF),
    onSurfaceVariant = Color(0xFFC5C0AE),
    surfaceVariant = Color(0xFF343126),
    error = Color(0xFFFFB4AB)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF557A56),
    onPrimary = Color.White,
    secondary = Color(0xFF6F896E),
    secondaryContainer = Color(0xFFE8EFE3),
    onSecondaryContainer = Color(0xFF283B2A),
    tertiary = Color(0xFFAD7616),
    tertiaryContainer = Color(0xFFFFE8B0),
    onTertiaryContainer = Color(0xFF533900),
    background = Color(0xFFFAF8F0),
    onBackground = Color(0xFF20231F),
    surface = Color.White,
    onSurface = Color(0xFF20231F),
    onSurfaceVariant = Color(0xFF706B5B),
    surfaceVariant = Color(0xFFF0EBDD),
    error = Color(0xFFBA1A1A)
)

@Composable
fun HabitTrackerProductionTheme(
    darkTheme: Boolean = false,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
