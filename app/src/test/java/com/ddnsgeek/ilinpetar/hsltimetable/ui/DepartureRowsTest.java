package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.ddnsgeek.ilinpetar.hsltimetable.model.Mode;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.Departure;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.StopDepartures;
import java.time.Instant;
import java.util.List;
import org.junit.Test;

public class DepartureRowsTest {

    // 10:00 UTC is 12:00 in Helsinki in January
    private static final long NOW = Instant.parse("2026-01-15T10:00:00Z").getEpochSecond();

    private static Timetable of(StopDepartures... stops) {
        return new Timetable(List.of(stops), 0L);
    }

    @Test
    public void buildsOneCardPerStopWithItsDepartures() {
        var timetable = of(
            new StopDepartures("Kamppi", "H1", List.of(
                new Departure("55", Mode.BUS, "Pasila", NOW + 600, true),
                new Departure("56", Mode.TRAM, "Oulunkylä", NOW + 1200, false))),
            new StopDepartures("Pasila", "H2", List.of()));

        var cards = DepartureRows.build(timetable, NOW);

        assertEquals(2, cards.size());
        assertEquals("Kamppi", cards.get(0).name());
        assertEquals("H1", cards.get(0).code());
        assertEquals(2, cards.get(0).lines().size());
        assertTrue(cards.get(1).lines().isEmpty());
        assertFalse(cards.get(0).stopId().equals(cards.get(1).stopId()));

        var first = cards.get(0).lines().get(0);
        assertEquals("55", first.route());
        assertEquals(Mode.BUS, first.mode());
        assertEquals("Pasila", first.headsign());
        assertEquals(10, first.minutes());
        assertEquals("12:10", first.clock());
        assertTrue(first.live());
        assertFalse(cards.get(0).lines().get(1).live());
    }

    @Test
    public void minutesAreRoundedDownAndNeverNegative() {
        var timetable = of(new StopDepartures("A", "1", List.of(
            new Departure("1", "", NOW - 120),
            new Departure("2", "", NOW + 59),
            new Departure("3", "", NOW + 60),
            new Departure("4", "", NOW + 119))));

        var lines = DepartureRows.build(timetable, NOW).get(0).lines();

        assertEquals(0, lines.get(0).minutes());
        assertEquals(0, lines.get(1).minutes());
        assertEquals(1, lines.get(2).minutes());
        assertEquals(1, lines.get(3).minutes());
    }

    @Test
    public void marksDeparturesUnderFiveMinutesAsUrgent() {
        var timetable = of(new StopDepartures("A", "1", List.of(
            new Departure("1", "", NOW + 299), new Departure("2", "", NOW + 300), new Departure("3", "", NOW - 10))));

        var lines = DepartureRows.build(timetable, NOW).get(0).lines();

        assertTrue(lines.get(0).urgent());
        assertFalse(lines.get(1).urgent());
        assertTrue(lines.get(2).urgent());
    }
}
