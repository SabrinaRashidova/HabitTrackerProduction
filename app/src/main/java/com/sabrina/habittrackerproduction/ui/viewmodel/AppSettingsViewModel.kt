package com.sabrina.habittrackerproduction.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.sabrina.habittrackerproduction.domain.repository.AppSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AppSettingsViewModel @Inject constructor(
    private val repository: AppSettingsRepository
) : ViewModel() {
    val settings = repository.settings

    fun setLanguage(languageTag: String) = repository.setLanguage(languageTag)
    fun setDarkTheme(enabled: Boolean) = repository.setDarkTheme(enabled)
    fun markWelcomeSeen() = repository.markWelcomeSeen()
}
