package com.ddnsgeek.ilinpetar.hsltimetable.ui

import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Turns a [Timetable] into stop cards. Free of Android classes so it can be unit-tested. */
object DepartureRows {

    private const val URGENT_WITHIN_SECONDS = 300
    private val HH_MM = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Europe/Helsinki"))

    fun build(timetable: Timetable, nowSeconds: Long): List<StopCard> = timetable.stops.map { stop ->
        val lines = stop.departures.map { departure ->
            val secondsAway = departure.epochSeconds - nowSeconds
            DepartureLine(
                route = departure.route,
                mode = departure.mode,
                headsign = departure.headsign,
                minutes = Math.floorDiv(secondsAway, 60L).coerceAtLeast(0),
                clock = HH_MM.format(Instant.ofEpochSecond(departure.epochSeconds)),
                urgent = secondsAway < URGENT_WITHIN_SECONDS,
                live = departure.realtime,
            )
        }
        StopCard("${stop.code}|${stop.name}", stop.name, stop.code, lines)
    }
}
