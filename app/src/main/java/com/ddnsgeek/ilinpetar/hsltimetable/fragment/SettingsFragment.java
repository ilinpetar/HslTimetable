package com.ddnsgeek.ilinpetar.hsltimetable.fragment;

import android.os.Bundle;
import androidx.preference.PreferenceFragmentCompat;
import com.ddnsgeek.ilinpetar.hsltimetable.R;
import com.ddnsgeek.ilinpetar.hsltimetable.service.TimetableService;

public class SettingsFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey);
        var background = findPreference(TimetableService.PREF_KEY);
        if (background != null) {
            background.setOnPreferenceChangeListener((preference, newValue) -> {
                if (Boolean.TRUE.equals(newValue)) {
                    TimetableService.start(requireContext());
                } else {
                    TimetableService.stop(requireContext());
                }
                return true;
            });
        }
    }
}
