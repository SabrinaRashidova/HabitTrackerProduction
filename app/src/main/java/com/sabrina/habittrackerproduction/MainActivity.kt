package com.sabrina.habittrackerproduction

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import com.sabrina.habittrackerproduction.ui.HabitTrackerRoot
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import com.sabrina.habittrackerproduction.ui.theme.HabitTrackerProductionTheme
import com.sabrina.habittrackerproduction.ui.auth.AuthenticationViewModel
import com.sabrina.habittrackerproduction.ui.viewmodel.HabitTrackerViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: HabitTrackerViewModel by viewModels()
    private val authenticationViewModel: AuthenticationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HabitTrackerProductionTheme(dynamicColor = false) {
                androidx.compose.material3.MaterialTheme(colorScheme = HabitColors.scheme) {
                    HabitTrackerRoot(authenticationViewModel, viewModel)
                }
            }
        }
    }
}
