package com.sabrina.habittrackerproduction.domain.model

import java.util.Locale

/** Canonical form used for case- and whitespace-insensitive habit-name comparisons. */
internal fun String.normalizedHabitName(): String =
    trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
