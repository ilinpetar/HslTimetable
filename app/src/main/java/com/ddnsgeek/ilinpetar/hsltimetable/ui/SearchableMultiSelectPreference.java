package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.ddnsgeek.ilinpetar.hsltimetable.R;
import com.ddnsgeek.ilinpetar.hsltimetable.data.ChoiceList;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/**
 * Multi-select preference whose dialog has a "type to filter" box. The choices come from an
 * asset file (see {@link ChoiceList}); the selection is stored as a Set of strings, the same
 * format as MultiSelectListPreference.
 */
public class SearchableMultiSelectPreference extends Preference {

    private final String assetName;
    private final CharSequence baseSummary;
    private ChoiceList choices;
    private Set<String> selected = new HashSet<>();

    public SearchableMultiSelectPreference(@NonNull Context context, AttributeSet attrs) {
        super(context, attrs);
        var a = context.obtainStyledAttributes(attrs, R.styleable.SearchableMultiSelectPreference);
        assetName = a.getString(R.styleable.SearchableMultiSelectPreference_searchAsset);
        a.recycle();
        baseSummary = getSummary();
        setLayoutResource(R.layout.preference_searchable);
    }

    // loaded on first use so settings only pay for the asset when a list is shown or summarised
    private ChoiceList choices() {
        if (choices == null) {
            try (var stream = getContext().getAssets().open(assetName)) {
                choices = ChoiceList.parse(stream);
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read asset " + assetName, e);
            }
        }
        return choices;
    }

    @Override
    protected void onSetInitialValue(Object defaultValue) {
        selected = new HashSet<>(getPersistedStringSet(new HashSet<>()));
        updateSummary();
    }

    // the hint is shown while nothing is selected; selected items are shown as chips instead
    private void updateSummary() {
        setSummary(selected.isEmpty() ? baseSummary : null);
    }

    @Override
    public void onBindViewHolder(@NonNull PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        ChipGroup chips = (ChipGroup) holder.findViewById(R.id.chips);
        chips.removeAllViews();
        chips.setVisibility(selected.isEmpty() ? View.GONE : View.VISIBLE);
        if (selected.isEmpty()) {
            return;
        }
        var all = choices();
        for (int i = 0; i < all.size(); i++) {
            if (selected.contains(all.value(i))) {
                var chip = new Chip(getContext());
                chip.setText(all.label(i));
                chip.setClickable(false);
                chip.setCheckable(false);
                chip.setEnsureMinTouchTargetSize(false);
                chips.addView(chip);
            }
        }
    }

    @Override
    protected void onClick() {
        var working = new HashSet<>(selected);
        var view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_searchable_multiselect, null);
        EditText search = view.findViewById(R.id.searchInput);
        TextView count = view.findViewById(R.id.selectedCount);
        RecyclerView list = view.findViewById(R.id.list);
        var adapter = new SearchableChoiceAdapter(getContext(), choices(), working, count);
        list.setLayoutManager(new LinearLayoutManager(getContext()));
        list.setAdapter(adapter);
        adapter.filter("");
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                adapter.filter(s.toString());
            }
        });

        var dialog = new MaterialAlertDialogBuilder(getContext())
            .setTitle(getTitle())
            .setView(view)
            .setPositiveButton(android.R.string.ok, (d, which) -> {
                if (callChangeListener(new HashSet<>(working))) {
                    selected = working;
                    persistStringSet(selected);
                    updateSummary();
                    notifyChanged();
                }
            })
            .setNeutralButton(R.string.clear_all, null)
            .setNegativeButton(android.R.string.cancel, null)
            .create();
        dialog.setOnShowListener(d -> {
            // keep the dialog open when clearing
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> adapter.clearAll());
            search.requestFocus();
        });
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
            | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.show();
    }
}
