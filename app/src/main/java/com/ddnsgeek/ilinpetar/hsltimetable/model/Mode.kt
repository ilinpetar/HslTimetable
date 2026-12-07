package com.ddnsgeek.ilinpetar.hsltimetable.model

/** Transport mode, used to colour the route badge like HSL's own signs. */
enum class Mode {
    BUS, TRAM, METRO, TRAIN, FERRY, OTHER;

    companion object {
        /** Maps the GTFS mode names returned by the Digitransit API. */
        fun fromApi(mode: String?) = when (mode) {
            "BUS", "TROLLEYBUS", "COACH" -> BUS
            "TRAM" -> TRAM
            "SUBWAY" -> METRO
            "RAIL" -> TRAIN
            "FERRY" -> FERRY
            else -> OTHER
        }
    }
}
