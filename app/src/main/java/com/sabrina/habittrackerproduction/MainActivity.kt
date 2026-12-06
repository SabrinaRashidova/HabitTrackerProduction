package com.sabrina.habittrackerproduction

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import com.sabrina.habittrackerproduction.ui.theme.HabitTrackerProductionTheme

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: HabitTrackerViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel = androidx.lifecycle.ViewModelProvider(this)[HabitTrackerViewModel::class.java]
        setContent {
            HabitTrackerProductionTheme(dynamicColor = false) {
                MaterialTheme(colorScheme = HabitColors.scheme) {
                    HabitTrackerScreen(viewModel)
                }
            }
        }
    }
}
