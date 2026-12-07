package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import com.ddnsgeek.ilinpetar.hsltimetable.model.Mode;

/** One departure inside a stop card. {@code minutes} is time until departure, never negative. */
public record DepartureLine(String route, Mode mode, String headsign, long minutes, String clock,
                            boolean urgent, boolean live) {

}
