package com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto

// Response of the Digitransit stops query. Gson fills these by reflection, so the property names
// must match the JSON and everything is nullable because the server may omit any of it.

data class TimetableResponse(val data: Data?) {
    data class Data(val stops: List<StopDto?>?)
}

data class StopDto(val name: String?, val code: String?, val stoptimesWithoutPatterns: List<StopTimeDto?>?)

data class StopTimeDto(
    val serviceDay: Long?,
    val realtimeArrival: Long?,
    val realtime: Boolean?,
    val headsign: String?,
    val trip: TripDto?,
)

data class TripDto(val routeShortName: String?, val directionId: String?, val route: RouteDto?)

data class RouteDto(val mode: String?)
