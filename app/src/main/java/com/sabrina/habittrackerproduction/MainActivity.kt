package com.sabrina.habittrackerproduction

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dagger.hilt.android.AndroidEntryPoint
import com.sabrina.habittrackerproduction.ui.HabitTrackerRoot
import com.sabrina.habittrackerproduction.ui.theme.HabitTrackerProductionTheme
import com.sabrina.habittrackerproduction.ui.auth.AuthenticationViewModel
import com.sabrina.habittrackerproduction.ui.viewmodel.AppSettingsViewModel
import com.sabrina.habittrackerproduction.ui.viewmodel.HabitTrackerViewModel

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val viewModel: HabitTrackerViewModel by viewModels()
    private val authenticationViewModel: AuthenticationViewModel by viewModels()
    private val appSettingsViewModel: AppSettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by appSettingsViewModel.settings.collectAsState()
            SideEffect {
                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                val useDarkSystemBarIcons = !settings.darkTheme
                insetsController.isAppearanceLightStatusBars = useDarkSystemBarIcons
                insetsController.isAppearanceLightNavigationBars = useDarkSystemBarIcons
            }
            LaunchedEffect(settings.languageTag) {
                if (AppCompatDelegate.getApplicationLocales().toLanguageTags() != settings.languageTag) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(settings.languageTag))
                }
            }
            HabitTrackerProductionTheme(darkTheme = settings.darkTheme, dynamicColor = false) {
                HabitTrackerRoot(
                    authenticationViewModel,
                    viewModel,
                    settings = settings,
                    onLanguageSelected = appSettingsViewModel::setLanguage,
                    onDarkThemeChanged = appSettingsViewModel::setDarkTheme,
                    onWelcomeSeen = appSettingsViewModel::markWelcomeSeen
                )
            }
        }
    }
}
