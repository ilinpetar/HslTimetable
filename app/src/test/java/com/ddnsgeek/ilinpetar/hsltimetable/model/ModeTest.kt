package com.ddnsgeek.ilinpetar.hsltimetable.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ModeTest {

    @Test
    fun mapsApiModes() {
        assertEquals(Mode.BUS, Mode.fromApi("BUS"))
        assertEquals(Mode.BUS, Mode.fromApi("TROLLEYBUS"))
        assertEquals(Mode.TRAM, Mode.fromApi("TRAM"))
        assertEquals(Mode.METRO, Mode.fromApi("SUBWAY"))
        assertEquals(Mode.TRAIN, Mode.fromApi("RAIL"))
        assertEquals(Mode.FERRY, Mode.fromApi("FERRY"))
    }

    @Test
    fun unknownOrMissingModeIsOther() {
        assertEquals(Mode.OTHER, Mode.fromApi("GONDOLA"))
        assertEquals(Mode.OTHER, Mode.fromApi(null))
    }
}
