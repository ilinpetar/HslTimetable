package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import java.util.List;

/** One card in the list: a stop and its upcoming departures. */
public record StopCard(String stopId, String name, String code, List<DepartureLine> lines) {

}
