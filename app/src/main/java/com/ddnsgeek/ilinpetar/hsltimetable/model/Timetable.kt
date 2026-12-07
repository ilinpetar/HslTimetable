package com.ddnsgeek.ilinpetar.hsltimetable.model

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Departures for the selected stops and routes, as of [updatedAtMillis]. */
data class Timetable(val stops: List<StopDepartures>, val updatedAtMillis: Long) {

    data class Departure(
        val route: String,
        val mode: Mode,
        val headsign: String,
        val epochSeconds: Long,
        val realtime: Boolean,
    ) {
        /** Convenience for a scheduled departure of unknown mode. */
        constructor(route: String, headsign: String, epochSeconds: Long) :
            this(route, Mode.OTHER, headsign, epochSeconds, false)
    }

    data class StopDepartures(val name: String, val code: String, val departures: List<Departure>)

    val departureCount: Int
        get() = stops.sumOf { it.departures.size }

    /** Compact text for the notification: departures due within the next 15 minutes. */
    fun notificationText(nowSeconds: Long): String = buildString {
        for (section in stops) {
            val shortName = section.name.take(5)
            for (departure in section.departures) {
                if (departure.epochSeconds - nowSeconds > NOTIFICATION_WINDOW_SECONDS) continue
                val time = HH_MM.format(Instant.ofEpochSecond(departure.epochSeconds))
                append("•").append(shortName).append("…")
                    .append(departure.route).append("-").append(time).append("\n")
            }
        }
    }

    private companion object {
        val HH_MM: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Europe/Helsinki"))
        const val NOTIFICATION_WINDOW_SECONDS = 900L
    }
}
