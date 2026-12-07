package com.ddnsgeek.ilinpetar.hsltimetable.ui;

/** One line of the departures list. Texts are precomputed so DiffUtil can see when a label changes. */
public sealed interface Row {

    String stopId();

    record Header(String stopId, String title) implements Row {

    }

    record Departure(String stopId, String route, String headsign, String time, boolean urgent) implements Row {

    }

    record NoDepartures(String stopId) implements Row {

    }
}
