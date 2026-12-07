package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.ddnsgeek.ilinpetar.hsltimetable.R;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable;
import java.util.ArrayList;
import java.util.List;

import static android.text.format.DateUtils.FORMAT_ABBREV_RELATIVE;
import static android.text.format.DateUtils.MINUTE_IN_MILLIS;

public class DepartureAdapter extends ListAdapter<DepartureAdapter.Row, RecyclerView.ViewHolder> {

    public static final int TYPE_HEADER = 0;
    public static final int TYPE_DEPARTURE = 1;
    public static final int TYPE_NONE = 2;

    /** One list line. Text is precomputed so DiffUtil can detect when a label changes. */
    public record Row(int type, String title, String route, String headsign, String time, boolean urgent) {

    }

    public DepartureAdapter() {
        super(new DiffUtil.ItemCallback<>() {
            @Override
            public boolean areItemsTheSame(@NonNull Row a, @NonNull Row b) {
                return a.type() == b.type() && a.title().equals(b.title())
                    && a.route().equals(b.route()) && a.headsign().equals(b.headsign());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Row a, @NonNull Row b) {
                return a.equals(b);
            }
        });
    }

    public static List<Row> toRows(Timetable timetable, long nowSeconds) {
        var rows = new ArrayList<Row>();
        for (var section : timetable.sections()) {
            rows.add(new Row(TYPE_HEADER, (section.name() + " " + section.code()).trim(), "", "", "", false));
            if (section.departures().isEmpty()) {
                rows.add(new Row(TYPE_NONE, section.name() + section.code(), "", "", "", false));
            }
            for (var departure : section.departures()) {
                rows.add(new Row(TYPE_DEPARTURE, section.name() + section.code(), departure.route(),
                    departure.headsign(),
                    DateUtils.getRelativeTimeSpanString(departure.epochSeconds() * 1000L, nowSeconds * 1000L,
                        MINUTE_IN_MILLIS, FORMAT_ABBREV_RELATIVE).toString(),
                    departure.epochSeconds() - nowSeconds < 300));
            }
        }
        return rows;
    }

    @Override
    public int getItemViewType(int position) {
        return getItem(position).type();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        var inflater = LayoutInflater.from(parent.getContext());
        return switch (viewType) {
            case TYPE_HEADER -> new Holder(inflater.inflate(R.layout.item_header, parent, false));
            case TYPE_DEPARTURE -> new Holder(inflater.inflate(R.layout.item_departure, parent, false));
            default -> new Holder(inflater.inflate(R.layout.item_none, parent, false));
        };
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        var row = getItem(position);
        var view = holder.itemView;
        switch (row.type()) {
            case TYPE_HEADER -> ((TextView) view).setText(row.title());
            case TYPE_DEPARTURE -> {
                ((TextView) view.findViewById(R.id.route)).setText(row.route());
                ((TextView) view.findViewById(R.id.headsign)).setText(row.headsign());
                TextView time = view.findViewById(R.id.time);
                time.setText(row.time());
                time.setTextColor(view.getContext().getColor(row.urgent() ? R.color.departure_soon : R.color.departure_later));
            }
            default -> {
            }
        }
    }

    private static class Holder extends RecyclerView.ViewHolder {

        Holder(View view) {
            super(view);
        }
    }
}
