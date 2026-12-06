package com.sabrina.habittrackerproduction

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sabrina.habittrackerproduction.data.SharedPreferencesHabitRepository
import com.sabrina.habittrackerproduction.ui.HabitTrackerScreen
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import com.sabrina.habittrackerproduction.ui.theme.HabitTrackerProductionTheme
import com.sabrina.habittrackerproduction.ui.viewmodel.HabitTrackerViewModel
import com.sabrina.habittrackerproduction.ui.viewmodel.HabitTrackerViewModelFactory

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: HabitTrackerViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = SharedPreferencesHabitRepository(applicationContext)
        val factory = HabitTrackerViewModelFactory(repository)
        viewModel = androidx.lifecycle.ViewModelProvider(this, factory)[HabitTrackerViewModel::class.java]
        setContent {
            HabitTrackerProductionTheme(dynamicColor = false) {
                androidx.compose.material3.MaterialTheme(colorScheme = HabitColors.scheme) {
                    HabitTrackerScreen(viewModel)
                }
            }
        }
    }
}
