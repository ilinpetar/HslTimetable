package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import com.ddnsgeek.ilinpetar.hsltimetable.R;
import com.ddnsgeek.ilinpetar.hsltimetable.data.Prefs;
import com.ddnsgeek.ilinpetar.hsltimetable.service.DepartureUpdateService;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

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
        ListPreference theme = findPreference(Prefs.KEY_THEME);
        if (theme != null) {
            theme.setOnPreferenceChangeListener((preference, newValue) -> {
                ThemeMode.fromValue((String) newValue).apply();
                return true;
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

    // show list preferences in the same rounded Material dialog as the other pickers
    @Override
    public void onDisplayPreferenceDialog(@NonNull Preference preference) {
        if (!(preference instanceof ListPreference list)) {
            super.onDisplayPreferenceDialog(preference);
            return;
        }
        var values = list.getEntryValues();
        new MaterialAlertDialogBuilder(requireContext())
            .setTitle(list.getDialogTitle())
            .setSingleChoiceItems(list.getEntries(), list.findIndexOfValue(list.getValue()), (dialog, which) -> {
                var value = values[which].toString();
                if (list.callChangeListener(value)) {
                    list.setValue(value);
                }
                dialog.dismiss();
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }
}
