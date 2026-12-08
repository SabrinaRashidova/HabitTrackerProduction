package com.sabrina.habittrackerproduction

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sabrina.habittrackerproduction.data.FirebaseAuthenticationRepository
import com.sabrina.habittrackerproduction.data.SharedPreferencesHabitRepository
import com.sabrina.habittrackerproduction.ui.HabitTrackerRoot
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import com.sabrina.habittrackerproduction.ui.theme.HabitTrackerProductionTheme
import com.sabrina.habittrackerproduction.ui.auth.AuthenticationViewModel
import com.sabrina.habittrackerproduction.ui.auth.AuthenticationViewModelFactory
import com.sabrina.habittrackerproduction.ui.viewmodel.HabitTrackerViewModel
import com.sabrina.habittrackerproduction.ui.viewmodel.HabitTrackerViewModelFactory

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: HabitTrackerViewModel
    private lateinit var authenticationViewModel: AuthenticationViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val authenticationRepository = FirebaseAuthenticationRepository()
        val authenticationFactory = AuthenticationViewModelFactory(authenticationRepository)
        authenticationViewModel = androidx.lifecycle.ViewModelProvider(this, authenticationFactory)[AuthenticationViewModel::class.java]

        val repository = SharedPreferencesHabitRepository(applicationContext)
        val factory = HabitTrackerViewModelFactory(repository)
        viewModel = androidx.lifecycle.ViewModelProvider(this, factory)[HabitTrackerViewModel::class.java]
        setContent {
            HabitTrackerProductionTheme(dynamicColor = false) {
                androidx.compose.material3.MaterialTheme(colorScheme = HabitColors.scheme) {
                    HabitTrackerRoot(authenticationViewModel, viewModel)
                }
            }
        }
    }
}
