package com.sabrina.habittrackerproduction.data

import android.content.Context
import androidx.core.content.edit
import com.sabrina.habittrackerproduction.domain.model.AppSettings
import com.sabrina.habittrackerproduction.domain.repository.AppSettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedPreferencesAppSettingsRepository @Inject constructor(
    @ApplicationContext context: Context
) : AppSettingsRepository {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val mutableSettings = MutableStateFlow(
        AppSettings(
            languageTag = preferences.getString(KEY_LANGUAGE, "en") ?: "en",
            darkTheme = preferences.getBoolean(KEY_DARK_THEME, false),
            hasSeenWelcome = preferences.getBoolean(
                KEY_HAS_SEEN_WELCOME,
                preferences.contains(KEY_LANGUAGE) || preferences.contains(KEY_DARK_THEME)
            )
        )
    )

    override val settings: StateFlow<AppSettings> = mutableSettings.asStateFlow()

    override fun setLanguage(languageTag: String) {
        preferences.edit { putString(KEY_LANGUAGE, languageTag) }
        mutableSettings.value = mutableSettings.value.copy(languageTag = languageTag)
    }

    override fun setDarkTheme(enabled: Boolean) {
        preferences.edit { putBoolean(KEY_DARK_THEME, enabled) }
        mutableSettings.value = mutableSettings.value.copy(darkTheme = enabled)
    }

    override fun markWelcomeSeen() {
        preferences.edit { putBoolean(KEY_HAS_SEEN_WELCOME, true) }
        mutableSettings.value = mutableSettings.value.copy(hasSeenWelcome = true)
    }

    private companion object {
        const val PREFERENCES_NAME = "app_settings"
        const val KEY_LANGUAGE = "language_tag"
        const val KEY_DARK_THEME = "dark_theme"
        const val KEY_HAS_SEEN_WELCOME = "has_seen_welcome"
    }
}
