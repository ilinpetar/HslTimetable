package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import androidx.appcompat.app.AppCompatDelegate;

/** The user's theme choice. {@code value} is what is stored in the preferences. */
public enum ThemeMode {
    SYSTEM("system", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
    LIGHT("light", AppCompatDelegate.MODE_NIGHT_NO),
    DARK("dark", AppCompatDelegate.MODE_NIGHT_YES);

    public final String value;
    public final int nightMode;

    ThemeMode(String value, int nightMode) {
        this.value = value;
        this.nightMode = nightMode;
    }

    /** Unknown or missing values fall back to following the system. */
    public static ThemeMode fromValue(String value) {
        for (var mode : values()) {
            if (mode.value.equals(value)) {
                return mode;
            }
        }
        return SYSTEM;
    }

    /** Applies the theme to the whole app; AppCompat recreates visible activities if it changed. */
    public void apply() {
        AppCompatDelegate.setDefaultNightMode(nightMode);
    }
}
