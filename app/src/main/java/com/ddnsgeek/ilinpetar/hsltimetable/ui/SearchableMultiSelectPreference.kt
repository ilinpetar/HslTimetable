package com.ddnsgeek.ilinpetar.hsltimetable.ui

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ddnsgeek.ilinpetar.hsltimetable.R
import com.ddnsgeek.ilinpetar.hsltimetable.data.ChoiceList
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText

/**
 * Multi-select preference whose dialog has a "type to filter" box. The choices come from an
 * asset file (see [ChoiceList]); the selection is stored as a Set of strings, the same
 * format as MultiSelectListPreference.
 */
class SearchableMultiSelectPreference(context: Context, attrs: AttributeSet?) : Preference(context, attrs) {

    private val assetName = context.obtainStyledAttributes(attrs, R.styleable.SearchableMultiSelectPreference)
        .use { it.getString(R.styleable.SearchableMultiSelectPreference_searchAsset) }
    private val baseSummary = summary
    private var selected: Set<String> = emptySet()

    // loaded on first use so settings only pay for the asset when a list is shown or summarised
    private val choices: ChoiceList by lazy {
        val name = requireNotNull(assetName) { "searchAsset attribute is required" }
        getContext().assets.open(name).use { ChoiceList.parse(it) }
    }

    init {
        layoutResource = R.layout.preference_searchable
    }

    override fun onSetInitialValue(defaultValue: Any?) {
        selected = getPersistedStringSet(emptySet()).orEmpty().toSet()
        updateSummary()
    }

    // the hint is shown while nothing is selected; selected items are shown as chips instead
    private fun updateSummary() {
        summary = if (selected.isEmpty()) baseSummary else null
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        val chips = holder.findViewById(R.id.chips) as ChipGroup
        chips.removeAllViews()
        chips.isVisible = selected.isNotEmpty()
        if (selected.isEmpty()) return
        for (i in 0 until choices.size) {
            if (choices.value(i) in selected) {
                chips.addView(Chip(context).apply {
                    text = choices.label(i)
                    isClickable = false
                    isCheckable = false
                    setEnsureMinTouchTargetSize(false)
                })
            }
        }
    }

    override fun onClick() {
        val working = selected.toMutableSet()
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_searchable_multiselect, null)
        val adapter = SearchableChoiceAdapter(context, choices, working, view.findViewById<TextView>(R.id.selectedCount))
        view.findViewById<RecyclerView>(R.id.list).also {
            it.layoutManager = LinearLayoutManager(context)
            it.adapter = adapter
        }
        adapter.filter("")
        val search = view.findViewById<TextInputEditText>(R.id.searchInput)
        search.doAfterTextChanged { adapter.filter(it.toString()) }

        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setView(view)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                if (callChangeListener(working.toSet())) {
                    selected = working
                    persistStringSet(selected)
                    updateSummary()
                    notifyChanged()
                }
            }
            .setNeutralButton(R.string.clear_all, null)
            .setNegativeButton(android.R.string.cancel, null)
            .create()
        dialog.setOnShowListener {
            // keep the dialog open when clearing
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener { adapter.clearAll() }
            search.requestFocus()
        }
        dialog.window!!.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE or WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )
        dialog.show()
    }
}
