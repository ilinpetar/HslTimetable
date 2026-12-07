package com.ddnsgeek.ilinpetar.hsltimetable.data

import android.content.Context
import androidx.preference.PreferenceManager

/** Typed access to the app settings. Keys must match res/xml/root_preferences.xml. */
class Prefs(context: Context) {

    private val preferences = PreferenceManager.getDefaultSharedPreferences(context)

    /** False until the user has saved any setting, i.e. on the very first run. */
    val hasAnySetting: Boolean get() = preferences.all.isNotEmpty()

    val subscriptionKey: String get() = preferences.getString(KEY_SUBSCRIPTION, "").orEmpty()

    val stops: Set<String> get() = preferences.getStringSet(KEY_STOPS, null).orEmpty().toSet()

    val routes: Set<String> get() = preferences.getStringSet(KEY_ROUTES, null).orEmpty().toSet()

    val isConfigured: Boolean get() = stops.isNotEmpty() && routes.isNotEmpty()

    /** "system", "light" or "dark". */
    val theme: String get() = preferences.getString(KEY_THEME, "system").orEmpty()

    val backgroundUpdates: Boolean get() = preferences.getBoolean(KEY_BACKGROUND_UPDATES, false)

    companion object {
        const val KEY_SUBSCRIPTION = "subscription_key"
        const val KEY_STOPS = "multi_select_stops_preference"
        const val KEY_ROUTES = "multi_select_routes_preference"
        const val KEY_BACKGROUND_UPDATES = "background_updates"
        const val KEY_THEME = "theme"
    }
}
