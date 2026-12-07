package com.ddnsgeek.ilinpetar.hsltimetable.ui

import com.ddnsgeek.ilinpetar.hsltimetable.model.Mode

/** One card in the list: a stop and its upcoming departures. */
data class StopCard(val stopId: String, val name: String, val code: String, val lines: List<DepartureLine>)

/** One departure inside a stop card. [minutes] is time until departure, never negative. */
data class DepartureLine(
    val route: String,
    val mode: Mode,
    val headsign: String,
    val minutes: Long,
    val clock: String,
    val urgent: Boolean,
    val live: Boolean,
)
