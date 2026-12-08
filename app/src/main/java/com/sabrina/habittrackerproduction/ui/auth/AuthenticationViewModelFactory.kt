package com.sabrina.habittrackerproduction.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sabrina.habittrackerproduction.domain.repository.AuthenticationRepository

class AuthenticationViewModelFactory(
    private val repository: AuthenticationRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(AuthenticationViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return AuthenticationViewModel(repository) as T
    }
}
