package com.ddnsgeek.ilinpetar.hsltimetable.ui

import com.ddnsgeek.ilinpetar.hsltimetable.model.Mode
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.Departure
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.StopDepartures
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DepartureRowsTest {

    private fun timetableOf(vararg stops: StopDepartures) = Timetable(stops.toList(), 0L)

    @Test
    fun buildsOneCardPerStopWithItsDepartures() {
        val timetable = timetableOf(
            StopDepartures(
                "Kamppi", "H1", listOf(
                    Departure("55", Mode.BUS, "Pasila", NOW + 600, true),
                    Departure("56", Mode.TRAM, "Oulunkylä", NOW + 1200, false),
                )
            ),
            StopDepartures("Pasila", "H2", emptyList()),
        )

        val cards = DepartureRows.build(timetable, NOW)

        assertEquals(2, cards.size)
        assertEquals("Kamppi", cards[0].name)
        assertEquals("H1", cards[0].code)
        assertEquals(2, cards[0].lines.size)
        assertTrue(cards[1].lines.isEmpty())
        assertFalse(cards[0].stopId == cards[1].stopId)

        val first = cards[0].lines[0]
        assertEquals("55", first.route)
        assertEquals(Mode.BUS, first.mode)
        assertEquals("Pasila", first.headsign)
        assertEquals(10, first.minutes)
        assertEquals("12:10", first.clock)
        assertTrue(first.live)
        assertFalse(cards[0].lines[1].live)
    }

    @Test
    fun minutesAreRoundedDownAndNeverNegative() {
        val timetable = timetableOf(
            StopDepartures(
                "A", "1", listOf(
                    Departure("1", "", NOW - 120),
                    Departure("2", "", NOW + 59),
                    Departure("3", "", NOW + 60),
                    Departure("4", "", NOW + 119),
                )
            )
        )

        val lines = DepartureRows.build(timetable, NOW)[0].lines

        assertEquals(listOf(0L, 0L, 1L, 1L), lines.map { it.minutes })
    }

    @Test
    fun marksDeparturesUnderFiveMinutesAsUrgent() {
        val timetable = timetableOf(
            StopDepartures(
                "A", "1", listOf(Departure("1", "", NOW + 299), Departure("2", "", NOW + 300), Departure("3", "", NOW - 10))
            )
        )

        val lines = DepartureRows.build(timetable, NOW)[0].lines

        assertEquals(listOf(true, false, true), lines.map { it.urgent })
    }

    private companion object {
        // 10:00 UTC is 12:00 in Helsinki in January
        val NOW = Instant.parse("2026-01-15T10:00:00Z").epochSecond
    }
}
