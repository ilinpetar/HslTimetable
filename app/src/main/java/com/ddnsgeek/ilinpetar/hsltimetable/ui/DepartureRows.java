package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable;
import java.util.ArrayList;
import java.util.List;

/** Turns a {@link Timetable} into list rows. Free of Android classes so it can be unit-tested. */
public final class DepartureRows {

    private static final long URGENT_WITHIN_SECONDS = 300;

    /** Formats a departure time relative to now, e.g. "in 5 min". */
    @FunctionalInterface
    public interface TimeLabel {

        String label(long departureEpochSeconds, long nowSeconds);
    }

    private DepartureRows() {
    }

    public static List<Row> build(Timetable timetable, long nowSeconds, TimeLabel timeLabel) {
        var rows = new ArrayList<Row>();
        for (var stop : timetable.stops()) {
            var stopId = stop.code() + "|" + stop.name();
            rows.add(new Row.Header(stopId, (stop.name() + " " + stop.code()).trim()));
            if (stop.departures().isEmpty()) {
                rows.add(new Row.NoDepartures(stopId));
            }
            for (var departure : stop.departures()) {
                rows.add(new Row.Departure(stopId, departure.route(), departure.headsign(),
                    timeLabel.label(departure.epochSeconds(), nowSeconds),
                    departure.epochSeconds() - nowSeconds < URGENT_WITHIN_SECONDS));
            }
        }
        return rows;
    }
}
