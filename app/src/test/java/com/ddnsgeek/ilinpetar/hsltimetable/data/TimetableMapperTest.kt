package com.ddnsgeek.ilinpetar.hsltimetable.data

import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.RouteDto
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.StopDto
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.StopTimeDto
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.TimetableResponse
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.TripDto
import com.ddnsgeek.ilinpetar.hsltimetable.model.Mode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimetableMapperTest {

    private fun time(route: String, serviceDay: Long?, arrival: Long?, headsign: String?) =
        StopTimeDto(serviceDay, arrival, false, headsign, TripDto(route, "0", null))

    private fun response(vararg stops: StopDto?) = TimetableResponse(TimetableResponse.Data(stops.toList()))

    @Test
    fun keepsOnlySelectedRoutes() {
        val stop = StopDto(
            "Kamppi", "H1",
            listOf(time("55", 1000L, 100L, "Pasila"), time("56", 1000L, 200L, "Oulunkylä")),
        )

        val result = TimetableMapper.map(response(stop), setOf("55"), 42L)

        assertEquals(1, result.stops.size)
        assertEquals(1, result.stops[0].departures.size)
        assertEquals("55", result.stops[0].departures[0].route)
        assertEquals(42L, result.updatedAtMillis)
    }

    @Test
    fun departureEpochIsServiceDayPlusArrival_evenAfterMidnight() {
        // 25:00 on the service day, as GTFS represents departures after midnight
        val stop = StopDto("Kamppi", "H1", listOf(time("N1", 1_000_000L, 90_000L, "Rautatientori")))

        val departure = TimetableMapper.map(response(stop), setOf("N1"), 0L).stops[0].departures[0]

        assertEquals(1_090_000L, departure.epochSeconds)
    }

    @Test
    fun toleratesMissingData() {
        val stops = arrayOf(
            null,
            StopDto(null, null, null),
            StopDto(
                "Kamppi", "H1",
                listOf(
                    null,
                    StopTimeDto(1L, 1L, false, "x", null),
                    time("55", null, 1L, "x"),
                    time("55", 1L, null, "x"),
                    time("55", 10L, 5L, null),
                ),
            ),
        )

        val result = TimetableMapper.map(response(*stops), setOf("55"), 0L)

        assertEquals(2, result.stops.size)
        assertEquals("", result.stops[0].name)
        assertTrue(result.stops[0].departures.isEmpty())
        val departures = result.stops[1].departures
        assertEquals(1, departures.size)
        assertEquals("", departures[0].headsign)
        assertEquals(15L, departures[0].epochSeconds)
    }

    @Test
    fun mapsModeAndRealtimeFlag() {
        val live = StopTimeDto(0L, 60L, true, "x", TripDto("55", "0", RouteDto("TRAM")))
        val scheduled = StopTimeDto(0L, 120L, null, "x", TripDto("55", "0", RouteDto("SUBWAY")))

        val departures = TimetableMapper.map(response(StopDto("A", "1", listOf(live, scheduled))), setOf("55"), 0L)
            .stops[0].departures

        assertEquals(Mode.TRAM, departures[0].mode)
        assertTrue(departures[0].realtime)
        assertEquals(Mode.METRO, departures[1].mode)
        assertFalse(departures[1].realtime)
    }

    @Test
    fun emptyResponseGivesEmptyTimetable() {
        assertTrue(TimetableMapper.map(TimetableResponse(null), setOf("55"), 0L).stops.isEmpty())
    }
}
