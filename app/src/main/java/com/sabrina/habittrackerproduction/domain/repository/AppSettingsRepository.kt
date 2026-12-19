package com.sabrina.habittrackerproduction.domain.repository

import com.sabrina.habittrackerproduction.domain.model.AppSettings
import kotlinx.coroutines.flow.StateFlow

interface AppSettingsRepository {
    val settings: StateFlow<AppSettings>
    fun setLanguage(languageTag: String)
    fun setDarkTheme(enabled: Boolean)
    fun markWelcomeSeen()
}
