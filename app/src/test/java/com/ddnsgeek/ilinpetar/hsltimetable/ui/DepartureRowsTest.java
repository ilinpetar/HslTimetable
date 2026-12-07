package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.Departure;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.StopDepartures;
import java.util.List;
import org.junit.Test;

public class DepartureRowsTest {

    private static final long NOW = 1000;
    private static final DepartureRows.TimeLabel LABEL = (departure, now) -> (departure - now) + "s";

    @Test
    public void buildsHeaderThenDepartures() {
        var timetable = new Timetable(List.of(new StopDepartures("Kamppi", "H1",
            List.of(new Departure("55", "Pasila", NOW + 600), new Departure("56", "Oulunkylä", NOW + 1200)))), 0L);

        var rows = DepartureRows.build(timetable, NOW, LABEL);

        assertEquals(3, rows.size());
        assertEquals("Kamppi H1", ((Row.Header) rows.get(0)).title());
        var first = (Row.Departure) rows.get(1);
        assertEquals("55", first.route());
        assertEquals("Pasila", first.headsign());
        assertEquals("600s", first.time());
    }

    @Test
    public void marksDeparturesUnderFiveMinutesAsUrgent() {
        var timetable = new Timetable(List.of(new StopDepartures("A", "1", List.of(
            new Departure("1", "", NOW + 299), new Departure("2", "", NOW + 300), new Departure("3", "", NOW - 10)))), 0L);

        var rows = DepartureRows.build(timetable, NOW, LABEL);

        assertTrue(((Row.Departure) rows.get(1)).urgent());
        assertFalse(((Row.Departure) rows.get(2)).urgent());
        assertTrue(((Row.Departure) rows.get(3)).urgent());
    }

    @Test
    public void addsPlaceholderForStopWithoutDepartures() {
        var timetable = new Timetable(List.of(new StopDepartures("Kamppi", "H1", List.of())), 0L);

        var rows = DepartureRows.build(timetable, NOW, LABEL);

        assertEquals(2, rows.size());
        assertTrue(rows.get(0) instanceof Row.Header);
        assertTrue(rows.get(1) instanceof Row.NoDepartures);
        assertEquals(rows.get(0).stopId(), rows.get(1).stopId());
    }
}
