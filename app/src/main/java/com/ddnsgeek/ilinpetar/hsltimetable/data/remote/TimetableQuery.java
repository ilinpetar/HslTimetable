package com.ddnsgeek.ilinpetar.hsltimetable.data.remote;

import java.util.Collection;
import java.util.stream.Collectors;

/** Builds the GraphQL query for the departures of the given stops. */
public final class TimetableQuery {

    private static final String TEMPLATE = """
        {
          stops(ids: [%s]) {
            name
            code
            stoptimesWithoutPatterns(timeRange: 1800, numberOfDepartures: 10) {
              serviceDay
              realtimeArrival
              realtime
              headsign
              trip {
                routeShortName
                directionId
                route {
                  mode
                }
              }
            }
          }
        }
        """;

    private TimetableQuery() {
    }

    public static String forStops(Collection<String> stopIds) {
        var ids = stopIds.stream()
            .map(id -> "\"" + id.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
            .collect(Collectors.joining(","));
        return TEMPLATE.formatted(ids);
    }
}
