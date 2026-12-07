package com.ddnsgeek.ilinpetar.hsltimetable.model

import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.Departure
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.StopDepartures
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class TimetableTest {

    private fun timetableOf(name: String, vararg departures: Departure) =
        Timetable(listOf(StopDepartures(name, "H1", departures.toList())), 0L)

    @Test
    fun notificationListsOnlyDeparturesWithinFifteenMinutes() {
        val timetable = timetableOf("Kamppi", Departure("55", "x", NOW + 600), Departure("56", "x", NOW + 901))

        // 10:10 UTC is 12:10 in Helsinki in January
        assertEquals("•Kampp…55-12:10\n", timetable.notificationText(NOW))
    }

    @Test
    fun notificationHandlesShortAndEmptyStopNames() {
        assertEquals("•Abc…1-12:01\n", timetableOf("Abc", Departure("1", "x", NOW + 60)).notificationText(NOW))
        assertEquals("•…1-12:01\n", timetableOf("", Departure("1", "x", NOW + 60)).notificationText(NOW))
    }

    @Test
    fun notificationIsEmptyWhenNothingIsDue() {
        assertEquals("", timetableOf("Kamppi", Departure("55", "x", NOW + 5000)).notificationText(NOW))
    }

    @Test
    fun countsDeparturesAcrossStops() {
        val timetable = Timetable(
            listOf(
                StopDepartures("A", "1", listOf(Departure("1", "", 1), Departure("2", "", 2))),
                StopDepartures("B", "2", emptyList()),
            ),
            0L,
        )

        assertEquals(2, timetable.departureCount)
    }

    private companion object {
        val NOW = Instant.parse("2026-01-15T10:00:00Z").epochSecond
    }
}
