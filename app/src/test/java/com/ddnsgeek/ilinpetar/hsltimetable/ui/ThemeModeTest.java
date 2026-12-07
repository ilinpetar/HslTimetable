package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ThemeModeTest {

    @Test
    public void mapsStoredValues() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromValue("system"));
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromValue("light"));
        assertEquals(ThemeMode.DARK, ThemeMode.fromValue("dark"));
    }

    @Test
    public void unknownOrMissingValueFollowsSystem() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromValue(null));
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromValue("sepia"));
    }

    @Test
    public void storedValuesMatchThePreferenceArray() {
        // keep in step with res/values/arrays.xml (theme_values)
        for (var mode : ThemeMode.values()) {
            assertEquals(mode, ThemeMode.fromValue(mode.value));
        }
        assertEquals(3, ThemeMode.values().length);
    }

    @Test
    public void usesAppCompatNightModes() {
        assertEquals(-1, ThemeMode.SYSTEM.nightMode); // MODE_NIGHT_FOLLOW_SYSTEM
        assertEquals(1, ThemeMode.LIGHT.nightMode);   // MODE_NIGHT_NO
        assertEquals(2, ThemeMode.DARK.nightMode);    // MODE_NIGHT_YES
    }
}
