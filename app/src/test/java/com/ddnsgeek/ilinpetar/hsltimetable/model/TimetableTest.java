package com.ddnsgeek.ilinpetar.hsltimetable.model;

import static org.junit.Assert.assertEquals;

import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.Departure;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.StopDepartures;
import java.time.Instant;
import java.util.List;
import org.junit.Test;

public class TimetableTest {

    private static final long NOW = Instant.parse("2026-01-15T10:00:00Z").getEpochSecond();

    private static Timetable of(String name, Departure... departures) {
        return new Timetable(List.of(new StopDepartures(name, "H1", List.of(departures))), 0L);
    }

    @Test
    public void notificationListsOnlyDeparturesWithinFifteenMinutes() {
        var timetable = of("Kamppi",
            new Departure("55", "x", NOW + 600),
            new Departure("56", "x", NOW + 901));

        // 10:10 UTC is 12:10 in Helsinki in January
        assertEquals("•Kampp…55-12:10\n", timetable.notificationText(NOW));
    }

    @Test
    public void notificationHandlesShortAndEmptyStopNames() {
        assertEquals("•Abc…1-12:01\n", of("Abc", new Departure("1", "x", NOW + 60)).notificationText(NOW));
        assertEquals("•…1-12:01\n", of("", new Departure("1", "x", NOW + 60)).notificationText(NOW));
    }

    @Test
    public void notificationIsEmptyWhenNothingIsDue() {
        assertEquals("", of("Kamppi", new Departure("55", "x", NOW + 5000)).notificationText(NOW));
    }

    @Test
    public void countsDeparturesAcrossStops() {
        var timetable = new Timetable(List.of(
            new StopDepartures("A", "1", List.of(new Departure("1", "", 1), new Departure("2", "", 2))),
            new StopDepartures("B", "2", List.of())), 0L);

        assertEquals(2, timetable.departureCount());
    }
}
