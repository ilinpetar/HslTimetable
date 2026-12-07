package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.ddnsgeek.ilinpetar.hsltimetable.R;

public class DepartureAdapter extends ListAdapter<Row, RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_DEPARTURE = 1;
    private static final int TYPE_NONE = 2;

    public DepartureAdapter() {
        super(new DiffUtil.ItemCallback<>() {
            @Override
            public boolean areItemsTheSame(@NonNull Row a, @NonNull Row b) {
                if (a instanceof Row.Departure x && b instanceof Row.Departure y) {
                    return x.stopId().equals(y.stopId()) && x.route().equals(y.route())
                        && x.headsign().equals(y.headsign());
                }
                return a.getClass() == b.getClass() && a.stopId().equals(b.stopId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Row a, @NonNull Row b) {
                return a.equals(b);
            }
        });
    }

    @Override
    public int getItemViewType(int position) {
        var row = getItem(position);
        if (row instanceof Row.Header) {
            return TYPE_HEADER;
        }
        return row instanceof Row.Departure ? TYPE_DEPARTURE : TYPE_NONE;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        var inflater = LayoutInflater.from(parent.getContext());
        var layout = switch (viewType) {
            case TYPE_HEADER -> R.layout.item_header;
            case TYPE_DEPARTURE -> R.layout.item_departure;
            default -> R.layout.item_none;
        };
        return new Holder(inflater.inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        var row = getItem(position);
        var view = holder.itemView;
        if (row instanceof Row.Header header) {
            ((TextView) view).setText(header.title());
        } else if (row instanceof Row.Departure departure) {
            ((TextView) view.findViewById(R.id.route)).setText(departure.route());
            ((TextView) view.findViewById(R.id.headsign)).setText(departure.headsign());
            TextView time = view.findViewById(R.id.time);
            time.setText(departure.time());
            time.setTextColor(view.getContext().getColor(departure.urgent() ? R.color.departure_soon : R.color.departure_later));
        }
    }

    private static class Holder extends RecyclerView.ViewHolder {

        Holder(View view) {
            super(view);
        }
    }
}
