package com.ddnsgeek.ilinpetar.hsltimetable.data;

import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.StopDto;
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.StopTimeDto;
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.TimetableResponse;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Mode;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.Departure;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.StopDepartures;
import java.util.ArrayList;
import java.util.Set;

/** Converts the API response into the app's model, keeping only the selected routes. */
public final class TimetableMapper {

    private TimetableMapper() {
    }

    public static Timetable map(TimetableResponse response, Set<String> routes, long nowMillis) {
        var stops = new ArrayList<StopDepartures>();
        if (response.data() != null && response.data().stops() != null) {
            for (var stop : response.data().stops()) {
                if (stop != null) {
                    stops.add(mapStop(stop, routes));
                }
            }
        }
        return new Timetable(stops, nowMillis);
    }

    private static StopDepartures mapStop(StopDto stop, Set<String> routes) {
        var departures = new ArrayList<Departure>();
        if (stop.stoptimesWithoutPatterns() != null) {
            for (var stopTime : stop.stoptimesWithoutPatterns()) {
                if (isSelected(stopTime, routes)) {
                    var route = stopTime.trip().route();
                    departures.add(new Departure(
                        stopTime.trip().routeShortName(),
                        Mode.fromApi(route == null ? null : route.mode()),
                        stopTime.headsign() == null ? "" : stopTime.headsign(),
                        // serviceDay is midnight (Helsinki) in epoch seconds; arrival can exceed 24h
                        stopTime.serviceDay() + stopTime.realtimeArrival(),
                        Boolean.TRUE.equals(stopTime.realtime())));
                }
            }
        }
        return new StopDepartures(
            stop.name() == null ? "" : stop.name(),
            stop.code() == null ? "" : stop.code(),
            departures);
    }

    private static boolean isSelected(StopTimeDto stopTime, Set<String> routes) {
        return stopTime != null
            && stopTime.trip() != null
            && stopTime.serviceDay() != null
            && stopTime.realtimeArrival() != null
            && routes.contains(stopTime.trip().routeShortName());
    }
}
