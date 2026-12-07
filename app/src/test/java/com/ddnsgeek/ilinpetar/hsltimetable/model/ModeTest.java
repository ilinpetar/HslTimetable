package com.ddnsgeek.ilinpetar.hsltimetable.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ModeTest {

    @Test
    public void mapsApiModes() {
        assertEquals(Mode.BUS, Mode.fromApi("BUS"));
        assertEquals(Mode.BUS, Mode.fromApi("TROLLEYBUS"));
        assertEquals(Mode.TRAM, Mode.fromApi("TRAM"));
        assertEquals(Mode.METRO, Mode.fromApi("SUBWAY"));
        assertEquals(Mode.TRAIN, Mode.fromApi("RAIL"));
        assertEquals(Mode.FERRY, Mode.fromApi("FERRY"));
    }

    @Test
    public void unknownOrMissingModeIsOther() {
        assertEquals(Mode.OTHER, Mode.fromApi("GONDOLA"));
        assertEquals(Mode.OTHER, Mode.fromApi(null));
    }
}
