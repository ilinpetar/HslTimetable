package com.ddnsgeek.ilinpetar.hsltimetable.ui

import android.os.Bundle
import androidx.preference.EditTextPreference
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.ddnsgeek.ilinpetar.hsltimetable.R
import com.ddnsgeek.ilinpetar.hsltimetable.data.Prefs
import com.ddnsgeek.ilinpetar.hsltimetable.service.DepartureUpdateService
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SettingsFragment : PreferenceFragmentCompat() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey)

        // never show the whole key on screen
        findPreference<EditTextPreference>(Prefs.KEY_SUBSCRIPTION)?.summaryProvider =
            Preference.SummaryProvider<EditTextPreference> { preference ->
                val value = preference.text
                if (value.isNullOrBlank()) getString(R.string.subscription_key_desc) else "••••" + value.takeLast(4).takeIf { value.length > 4 }.orEmpty()
            }

        findPreference<ListPreference>(Prefs.KEY_THEME)?.setOnPreferenceChangeListener { _, newValue ->
            ThemeMode.fromValue(newValue as String).applyTheme()
            true
        }

        findPreference<Preference>(Prefs.KEY_BACKGROUND_UPDATES)?.setOnPreferenceChangeListener { _, newValue ->
            if (newValue == true) {
                DepartureUpdateService.start(requireContext())
            } else {
                DepartureUpdateService.stop(requireContext())
            }
            true
        }
    }

    // show list preferences in the same rounded Material dialog as the other pickers
    override fun onDisplayPreferenceDialog(preference: Preference) {
        if (preference !is ListPreference) {
            super.onDisplayPreferenceDialog(preference)
            return
        }
        val values = preference.entryValues
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(preference.dialogTitle)
            .setSingleChoiceItems(preference.entries, preference.findIndexOfValue(preference.value)) { dialog, which ->
                val value = values[which].toString()
                if (preference.callChangeListener(value)) {
                    preference.value = value
                }
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
