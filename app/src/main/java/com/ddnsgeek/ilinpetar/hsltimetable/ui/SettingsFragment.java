package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import android.os.Bundle;
import androidx.preference.EditTextPreference;
import androidx.preference.PreferenceFragmentCompat;
import com.ddnsgeek.ilinpetar.hsltimetable.R;
import com.ddnsgeek.ilinpetar.hsltimetable.data.Prefs;
import com.ddnsgeek.ilinpetar.hsltimetable.service.DepartureUpdateService;

public class SettingsFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey);
        EditTextPreference key = findPreference(Prefs.KEY_SUBSCRIPTION);
        if (key != null) {
            // never show the whole key on screen
            key.setSummaryProvider(preference -> {
                var value = ((EditTextPreference) preference).getText();
                if (value == null || value.isBlank()) {
                    return getString(R.string.subscription_key_desc);
                }
                return "••••" + (value.length() > 4 ? value.substring(value.length() - 4) : "");
            });
        }
        var background = findPreference(Prefs.KEY_BACKGROUND_UPDATES);
        if (background != null) {
            background.setOnPreferenceChangeListener((preference, newValue) -> {
                if (Boolean.TRUE.equals(newValue)) {
                    DepartureUpdateService.start(requireContext());
                } else {
                    DepartureUpdateService.stop(requireContext());
                }
                return true;
            });
        }
    }
}
