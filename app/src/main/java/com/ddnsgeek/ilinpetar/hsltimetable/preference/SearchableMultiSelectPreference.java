package com.ddnsgeek.ilinpetar.hsltimetable.preference;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.preference.Preference;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.ddnsgeek.ilinpetar.hsltimetable.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Multi-select preference whose dialog has a "type to filter" box. Stores a Set of strings, the
 * same format as MultiSelectListPreference, so existing saved selections keep working.
 */
public class SearchableMultiSelectPreference extends Preference {

    private final CharSequence[] entries;
    private final CharSequence[] values;
    private final CharSequence baseSummary;
    private Set<String> selected = new HashSet<>();

    public SearchableMultiSelectPreference(@NonNull Context context, AttributeSet attrs) {
        super(context, attrs);
        var a = context.obtainStyledAttributes(attrs, R.styleable.SearchableMultiSelectPreference);
        entries = a.getTextArray(R.styleable.SearchableMultiSelectPreference_searchEntries);
        values = a.getTextArray(R.styleable.SearchableMultiSelectPreference_searchEntryValues);
        a.recycle();
        baseSummary = getSummary();
    }

    @Override
    protected void onSetInitialValue(Object defaultValue) {
        selected = new HashSet<>(getPersistedStringSet(new HashSet<>()));
        updateSummary();
    }

    private void updateSummary() {
        if (selected.isEmpty()) {
            setSummary(baseSummary);
            return;
        }
        var labels = new ArrayList<String>();
        for (int i = 0; i < values.length; i++) {
            if (selected.contains(values[i].toString())) {
                labels.add(entries[i].toString());
            }
        }
        setSummary(String.join(", ", labels));
    }

    @Override
    protected void onClick() {
        var working = new HashSet<>(selected);
        var view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_searchable_multiselect, null);
        EditText search = view.findViewById(R.id.searchInput);
        TextView count = view.findViewById(R.id.selectedCount);
        RecyclerView list = view.findViewById(R.id.list);
        var adapter = new ChoiceAdapter(working, count);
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
                }
            })
            .setNeutralButton(R.string.clear_all, null)
            .setNegativeButton(android.R.string.cancel, null)
            .create();
        dialog.setOnShowListener(d -> {
            // keep the dialog open when clearing
            dialog.getButton(android.app.AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> adapter.clearAll());
            search.requestFocus();
        });
        dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
            | android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.show();
    }

    private class ChoiceAdapter extends RecyclerView.Adapter<ChoiceAdapter.Holder> {

        private final Set<String> working;
        private final TextView countView;
        private final String[] lowerEntries = new String[entries.length];
        private int[] visible = new int[0];

        ChoiceAdapter(Set<String> working, TextView countView) {
            this.working = working;
            this.countView = countView;
            for (int i = 0; i < entries.length; i++) {
                lowerEntries[i] = entries[i].toString().toLowerCase(Locale.ROOT);
            }
        }

        void filter(String query) {
            var q = query.trim().toLowerCase(Locale.ROOT);
            var matches = new ArrayList<Integer>();
            for (int i = 0; i < lowerEntries.length; i++) {
                if (q.isEmpty() || lowerEntries[i].contains(q)) {
                    matches.add(i);
                }
            }
            // selected items first so they are easy to find and untick
            List<Integer> ordered = new ArrayList<>(matches.size());
            for (int i : matches) {
                if (working.contains(values[i].toString())) {
                    ordered.add(i);
                }
            }
            for (int i : matches) {
                if (!working.contains(values[i].toString())) {
                    ordered.add(i);
                }
            }
            visible = ordered.stream().mapToInt(Integer::intValue).toArray();
            notifyDataSetChanged();
            updateCount();
        }

        void clearAll() {
            working.clear();
            notifyDataSetChanged();
            updateCount();
        }

        private void updateCount() {
            countView.setText(working.isEmpty()
                ? getContext().getString(R.string.none_selected)
                : getContext().getString(R.string.selected_count, working.size()));
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder((CheckBox) LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_searchable_choice, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            var index = visible[position];
            var value = values[index].toString();
            holder.box.setOnCheckedChangeListener(null);
            holder.box.setText(entries[index]);
            holder.box.setChecked(working.contains(value));
            holder.box.setOnCheckedChangeListener((b, checked) -> {
                if (checked) {
                    working.add(value);
                } else {
                    working.remove(value);
                }
                updateCount();
            });
        }

        @Override
        public int getItemCount() {
            return visible.length;
        }

        class Holder extends RecyclerView.ViewHolder {

            final CheckBox box;

            Holder(CheckBox box) {
                super(box);
                this.box = box;
            }
        }
    }
}
