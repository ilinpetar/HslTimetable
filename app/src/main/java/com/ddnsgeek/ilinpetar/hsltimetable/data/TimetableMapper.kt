package com.ddnsgeek.ilinpetar.hsltimetable.data

import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.StopDto
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.TimetableResponse
import com.ddnsgeek.ilinpetar.hsltimetable.model.Mode
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.Departure
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.StopDepartures

/** Converts the API response into the app's model, keeping only the selected routes. */
object TimetableMapper {

    fun map(response: TimetableResponse, routes: Set<String>, nowMillis: Long): Timetable {
        val stops = response.data?.stops.orEmpty().filterNotNull().map { mapStop(it, routes) }
        return Timetable(stops, nowMillis)
    }

    private fun mapStop(stop: StopDto, routes: Set<String>): StopDepartures {
        val departures = stop.stoptimesWithoutPatterns.orEmpty().mapNotNull { stopTime ->
            val trip = stopTime?.trip
            val route = trip?.routeShortName
            val serviceDay = stopTime?.serviceDay
            val arrival = stopTime?.realtimeArrival
            if (trip == null || route == null || route !in routes || serviceDay == null || arrival == null) {
                null
            } else {
                Departure(
                    route = route,
                    mode = Mode.fromApi(trip.route?.mode),
                    headsign = stopTime.headsign.orEmpty(),
                    // serviceDay is midnight (Helsinki) in epoch seconds; arrival can exceed 24h
                    epochSeconds = serviceDay + arrival,
                    realtime = stopTime.realtime == true,
                )
            }
        }
        return StopDepartures(stop.name.orEmpty(), stop.code.orEmpty(), departures)
    }
}
