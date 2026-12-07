package com.ddnsgeek.ilinpetar.hsltimetable.ui

import androidx.appcompat.app.AppCompatDelegate

/** The user's theme choice. [value] is what is stored in the preferences. */
enum class ThemeMode(val value: String, val nightMode: Int) {
    SYSTEM("system", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
    LIGHT("light", AppCompatDelegate.MODE_NIGHT_NO),
    DARK("dark", AppCompatDelegate.MODE_NIGHT_YES);

    /** Applies the theme to the whole app; AppCompat recreates visible activities if it changed. */
    fun applyTheme() = AppCompatDelegate.setDefaultNightMode(nightMode)

    companion object {
        /** Unknown or missing values fall back to following the system. */
        @JvmStatic
        fun fromValue(value: String?): ThemeMode = entries.firstOrNull { it.value == value } ?: SYSTEM
    }
}
