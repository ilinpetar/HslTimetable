package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ddnsgeek.ilinpetar.hsltimetable.R;
import com.ddnsgeek.ilinpetar.hsltimetable.data.ChoiceList;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Checkbox list with type-to-filter, editing the {@code working} selection in place. */
class SearchableChoiceAdapter extends RecyclerView.Adapter<SearchableChoiceAdapter.Holder> {

    private final ChoiceList choices;
    private final Set<String> working;
    private final TextView countView;
    private final Context context;
    private final String[] lowerLabels;
    private int[] visible = new int[0];

    SearchableChoiceAdapter(Context context, ChoiceList choices, Set<String> working, TextView countView) {
        this.context = context;
        this.choices = choices;
        this.working = working;
        this.countView = countView;
        lowerLabels = new String[choices.size()];
        for (int i = 0; i < lowerLabels.length; i++) {
            lowerLabels[i] = choices.label(i).toLowerCase(Locale.ROOT);
        }
    }

    void filter(String query) {
        var q = query.trim().toLowerCase(Locale.ROOT);
        var selectedMatches = new ArrayList<Integer>();
        var otherMatches = new ArrayList<Integer>();
        for (int i = 0; i < lowerLabels.length; i++) {
            if (q.isEmpty() || lowerLabels[i].contains(q)) {
                // selected items first so they are easy to find and untick
                (working.contains(choices.value(i)) ? selectedMatches : otherMatches).add(i);
            }
        }
        List<Integer> ordered = selectedMatches;
        ordered.addAll(otherMatches);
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
            ? context.getString(R.string.none_selected)
            : context.getString(R.string.selected_count, working.size()));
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
        var value = choices.value(index);
        holder.box.setOnCheckedChangeListener(null);
        holder.box.setText(choices.label(index));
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

    static class Holder extends RecyclerView.ViewHolder {

        final CheckBox box;

        Holder(CheckBox box) {
            super(box);
            this.box = box;
        }
    }
}
