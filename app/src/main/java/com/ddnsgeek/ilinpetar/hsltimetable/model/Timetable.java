package com.ddnsgeek.ilinpetar.hsltimetable.model;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Departures for the selected stops and routes, as of {@code updatedAtMillis}. */
public record Timetable(List<StopDepartures> stops, long updatedAtMillis) {

    public record Departure(String route, Mode mode, String headsign, long epochSeconds, boolean realtime) {

        /** Convenience for a scheduled departure of unknown mode. */
        public Departure(String route, String headsign, long epochSeconds) {
            this(route, Mode.OTHER, headsign, epochSeconds, false);
        }
    }

    public record StopDepartures(String name, String code, List<Departure> departures) {

    }

    private static final DateTimeFormatter HH_MM =
        DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Europe/Helsinki"));
    private static final long NOTIFICATION_WINDOW_SECONDS = 900;

    public int departureCount() {
        return stops.stream().mapToInt(section -> section.departures().size()).sum();
    }

    /** Compact text for the notification: departures due within the next 15 minutes. */
    public String notificationText(long nowSeconds) {
        var buffer = new StringBuilder();
        for (var section : stops) {
            var shortName = section.name().substring(0, Math.min(5, section.name().length()));
            for (var departure : section.departures()) {
                if (departure.epochSeconds() - nowSeconds > NOTIFICATION_WINDOW_SECONDS) {
                    continue;
                }
                buffer.append("•").append(shortName).append("…")
                    .append(departure.route()).append("-")
                    .append(HH_MM.format(Instant.ofEpochSecond(departure.epochSeconds())))
                    .append("\n");
            }
        }
        return buffer.toString();
    }
}
