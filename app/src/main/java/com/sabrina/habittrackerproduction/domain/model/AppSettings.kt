package com.sabrina.habittrackerproduction.domain.model

data class AppSettings(
    val languageTag: String = "en",
    val darkTheme: Boolean = false,
    val hasChosenLanguage: Boolean = false
)
