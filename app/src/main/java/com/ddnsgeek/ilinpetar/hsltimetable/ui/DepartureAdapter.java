package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.ddnsgeek.ilinpetar.hsltimetable.R;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Mode;
import com.google.android.material.color.MaterialColors;

/** One card per stop; the departures inside a card are plain rows (at most ~10 per stop). */
public class DepartureAdapter extends ListAdapter<StopCard, DepartureAdapter.Holder> {

    public DepartureAdapter() {
        super(new DiffUtil.ItemCallback<>() {
            @Override
            public boolean areItemsTheSame(@NonNull StopCard a, @NonNull StopCard b) {
                return a.stopId().equals(b.stopId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull StopCard a, @NonNull StopCard b) {
                return a.equals(b);
            }
        });
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stop_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        var card = getItem(position);
        ((TextView) holder.itemView.findViewById(R.id.stopName)).setText(card.name());
        TextView code = holder.itemView.findViewById(R.id.stopCode);
        code.setText(card.code());
        code.setVisibility(card.code().isEmpty() ? View.GONE : View.VISIBLE);

        var lines = holder.lines;
        var count = card.lines().size();
        while (lines.getChildCount() > count) {
            lines.removeViewAt(lines.getChildCount() - 1);
        }
        while (lines.getChildCount() < count) {
            LayoutInflater.from(lines.getContext()).inflate(R.layout.item_departure, lines, true);
        }
        for (int i = 0; i < count; i++) {
            bindLine(lines.getChildAt(i), card.lines().get(i));
        }
        holder.noDepartures.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
    }

    private static void bindLine(View view, DepartureLine line) {
        Context context = view.getContext();
        TextView route = view.findViewById(R.id.route);
        route.setText(line.route());
        ViewCompat.setBackgroundTintList(route, ColorStateList.valueOf(context.getColor(colorFor(line.mode()))));

        ((TextView) view.findViewById(R.id.headsign)).setText(line.headsign());

        TextView time = view.findViewById(R.id.time);
        time.setText(line.minutes() == 0
            ? context.getString(R.string.time_now)
            : context.getString(R.string.time_minutes, line.minutes()));
        time.setTextColor(line.urgent()
            ? context.getColor(R.color.departure_soon)
            : MaterialColors.getColor(view, com.google.android.material.R.attr.colorOnSurface));

        ((TextView) view.findViewById(R.id.clock)).setText(line.clock());
        view.findViewById(R.id.liveDot).setVisibility(line.live() ? View.VISIBLE : View.GONE);
    }

    @ColorRes
    private static int colorFor(Mode mode) {
        return switch (mode) {
            case BUS -> R.color.mode_bus;
            case TRAM -> R.color.mode_tram;
            case METRO -> R.color.mode_metro;
            case TRAIN -> R.color.mode_train;
            case FERRY -> R.color.mode_ferry;
            case OTHER -> R.color.mode_other;
        };
    }

    static class Holder extends RecyclerView.ViewHolder {

        final ViewGroup lines;
        final View noDepartures;

        Holder(View view) {
            super(view);
            lines = view.findViewById(R.id.lines);
            noDepartures = view.findViewById(R.id.noDepartures);
        }
    }
}
