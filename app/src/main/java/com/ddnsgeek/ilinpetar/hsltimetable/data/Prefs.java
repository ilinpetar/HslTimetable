package com.ddnsgeek.ilinpetar.hsltimetable.data;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.preference.PreferenceManager;
import java.util.HashSet;
import java.util.Set;

/** Typed access to the app settings. Keys must match res/xml/root_preferences.xml. */
public final class Prefs {

    public static final String KEY_SUBSCRIPTION = "subscription_key";
    public static final String KEY_STOPS = "multi_select_stops_preference";
    public static final String KEY_ROUTES = "multi_select_routes_preference";
    public static final String KEY_BACKGROUND_UPDATES = "background_updates";
    public static final String KEY_THEME = "theme";

    private final SharedPreferences preferences;

    public Prefs(Context context) {
        this.preferences = PreferenceManager.getDefaultSharedPreferences(context);
    }

    /** False until the user has saved any setting, i.e. on the very first run. */
    public boolean hasAnySetting() {
        return !preferences.getAll().isEmpty();
    }

    public String subscriptionKey() {
        return preferences.getString(KEY_SUBSCRIPTION, "");
    }

    public Set<String> stops() {
        return new HashSet<>(preferences.getStringSet(KEY_STOPS, Set.of()));
    }

    public Set<String> routes() {
        return new HashSet<>(preferences.getStringSet(KEY_ROUTES, Set.of()));
    }

    public boolean isConfigured() {
        return !stops().isEmpty() && !routes().isEmpty();
    }

    /** "system", "light" or "dark". */
    public String theme() {
        return preferences.getString(KEY_THEME, "system");
    }

    public boolean backgroundUpdates() {
        return preferences.getBoolean(KEY_BACKGROUND_UPDATES, false);
    }
}
