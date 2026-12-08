package com.sabrina.habittrackerproduction.ui.settings

data class SupportedLanguage(val tag: String, val nativeName: String)

val supportedLanguages = listOf(
    SupportedLanguage("en", "English"),
    SupportedLanguage("uz", "O‘zbekcha"),
    SupportedLanguage("ru", "Русский"),
    SupportedLanguage("es", "Español"),
    SupportedLanguage("zh-CN", "简体中文"),
    SupportedLanguage("hi", "हिन्दी"),
    SupportedLanguage("ar", "العربية"),
    SupportedLanguage("fr", "Français"),
    SupportedLanguage("pt-BR", "Português (Brasil)"),
    SupportedLanguage("bn", "বাংলা")
)
