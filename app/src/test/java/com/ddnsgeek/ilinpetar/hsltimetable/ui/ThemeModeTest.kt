package com.ddnsgeek.ilinpetar.hsltimetable.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {

    @Test
    fun mapsStoredValues() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromValue("system"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromValue("light"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromValue("dark"))
    }

    @Test
    fun unknownOrMissingValueFollowsSystem() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromValue(null))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromValue("sepia"))
    }

    @Test
    fun storedValuesMatchThePreferenceArray() {
        // keep in step with res/values/arrays.xml (theme_values)
        for (mode in ThemeMode.entries) {
            assertEquals(mode, ThemeMode.fromValue(mode.value))
        }
        assertEquals(3, ThemeMode.entries.size)
    }

    @Test
    fun usesAppCompatNightModes() {
        assertEquals(-1, ThemeMode.SYSTEM.nightMode) // MODE_NIGHT_FOLLOW_SYSTEM
        assertEquals(1, ThemeMode.LIGHT.nightMode) // MODE_NIGHT_NO
        assertEquals(2, ThemeMode.DARK.nightMode) // MODE_NIGHT_YES
    }
}
