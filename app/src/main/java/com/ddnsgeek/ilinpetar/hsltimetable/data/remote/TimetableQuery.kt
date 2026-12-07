package com.ddnsgeek.ilinpetar.hsltimetable.data.remote

/** Builds the GraphQL query for the departures of the given stops. */
object TimetableQuery {

    fun forStops(stopIds: Collection<String>): String {
        val ids = stopIds.joinToString(",") { id -> "\"" + id.replace("\\", "\\\\").replace("\"", "\\\"") + "\"" }
        return """
            {
              stops(ids: [$ids]) {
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
            """.trimIndent()
    }
}
