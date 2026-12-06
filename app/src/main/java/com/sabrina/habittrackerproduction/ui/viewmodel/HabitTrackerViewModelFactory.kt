package com.sabrina.habittrackerproduction.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository

class HabitTrackerViewModelFactory(
    private val habitRepository: HabitRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(HabitTrackerViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return HabitTrackerViewModel(habitRepository) as T
    }
}
