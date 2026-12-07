package com.ddnsgeek.ilinpetar.hsltimetable.model;

/** Transport mode, used to colour the route badge like HSL's own signs. */
public enum Mode {
    BUS, TRAM, METRO, TRAIN, FERRY, OTHER;

    /** Maps the GTFS mode names returned by the Digitransit API. */
    public static Mode fromApi(String mode) {
        if (mode == null) {
            return OTHER;
        }
        return switch (mode) {
            case "BUS", "TROLLEYBUS", "COACH" -> BUS;
            case "TRAM" -> TRAM;
            case "SUBWAY" -> METRO;
            case "RAIL" -> TRAIN;
            case "FERRY" -> FERRY;
            default -> OTHER;
        };
    }
}
