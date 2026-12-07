package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Turns a {@link Timetable} into stop cards. Free of Android classes so it can be unit-tested. */
public final class DepartureRows {

    private static final long URGENT_WITHIN_SECONDS = 300;
    private static final DateTimeFormatter HH_MM =
        DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Europe/Helsinki"));

    private DepartureRows() {
    }

    public static List<StopCard> build(Timetable timetable, long nowSeconds) {
        var cards = new ArrayList<StopCard>();
        for (var stop : timetable.stops()) {
            var lines = new ArrayList<DepartureLine>();
            for (var departure : stop.departures()) {
                var secondsAway = departure.epochSeconds() - nowSeconds;
                lines.add(new DepartureLine(
                    departure.route(),
                    departure.mode(),
                    departure.headsign(),
                    Math.max(0, Math.floorDiv(secondsAway, 60)),
                    HH_MM.format(Instant.ofEpochSecond(departure.epochSeconds())),
                    secondsAway < URGENT_WITHIN_SECONDS,
                    departure.realtime()));
            }
            cards.add(new StopCard(stop.code() + "|" + stop.name(), stop.name(), stop.code(), lines));
        }
        return cards;
    }
}
