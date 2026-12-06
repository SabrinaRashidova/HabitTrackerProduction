package com.sabrina.habittrackerproduction

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sabrina.habittrackerproduction.ui.HabitTrackerScreen
import com.sabrina.habittrackerproduction.ui.HabitTrackerViewModel
import com.sabrina.habittrackerproduction.ui.HabitColors
import com.sabrina.habittrackerproduction.ui.theme.HabitTrackerProductionTheme

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: HabitTrackerViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel = androidx.lifecycle.ViewModelProvider(this)[HabitTrackerViewModel::class.java]
        setContent {
            HabitTrackerProductionTheme(dynamicColor = false) {
                androidx.compose.material3.MaterialTheme(colorScheme = HabitColors.scheme) {
                    HabitTrackerScreen(viewModel)
                }
            }
        }
    }
}
