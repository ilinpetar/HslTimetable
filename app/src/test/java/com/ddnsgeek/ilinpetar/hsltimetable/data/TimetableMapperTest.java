package com.ddnsgeek.ilinpetar.hsltimetable.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.RouteDto;
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.StopDto;
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.StopTimeDto;
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.TimetableResponse;
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.TripDto;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Mode;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.Test;

public class TimetableMapperTest {

    private static StopTimeDto time(String route, Long serviceDay, Long arrival, String headsign) {
        return new StopTimeDto(serviceDay, arrival, false, headsign, new TripDto(route, "0", null));
    }

    private static TimetableResponse response(StopDto... stops) {
        return new TimetableResponse(new TimetableResponse.Data(Arrays.asList(stops)));
    }

    @Test
    public void keepsOnlySelectedRoutes() {
        var stop = new StopDto("Kamppi", "H1", List.of(
            time("55", 1000L, 100L, "Pasila"), time("56", 1000L, 200L, "Oulunkylä")));

        var result = TimetableMapper.map(response(stop), Set.of("55"), 42L);

        assertEquals(1, result.stops().size());
        assertEquals(1, result.stops().get(0).departures().size());
        assertEquals("55", result.stops().get(0).departures().get(0).route());
        assertEquals(42L, result.updatedAtMillis());
    }

    @Test
    public void departureEpochIsServiceDayPlusArrival_evenAfterMidnight() {
        // 25:00 on the service day, as GTFS represents departures after midnight
        var stop = new StopDto("Kamppi", "H1", List.of(time("N1", 1_000_000L, 90_000L, "Rautatientori")));

        var departure = TimetableMapper.map(response(stop), Set.of("N1"), 0L).stops().get(0).departures().get(0);

        assertEquals(1_090_000L, departure.epochSeconds());
    }

    @Test
    public void toleratesMissingData() {
        var stops = new StopDto[]{
            null,
            new StopDto(null, null, null),
            new StopDto("Kamppi", "H1", Arrays.asList(
                null,
                new StopTimeDto(1L, 1L, false, "x", null),
                time("55", null, 1L, "x"),
                time("55", 1L, null, "x"),
                time("55", 10L, 5L, null)))
        };

        var result = TimetableMapper.map(response(stops), Set.of("55"), 0L);

        assertEquals(2, result.stops().size());
        assertEquals("", result.stops().get(0).name());
        assertTrue(result.stops().get(0).departures().isEmpty());
        var departures = result.stops().get(1).departures();
        assertEquals(1, departures.size());
        assertEquals("", departures.get(0).headsign());
        assertEquals(15L, departures.get(0).epochSeconds());
    }

    @Test
    public void mapsModeAndRealtimeFlag() {
        var live = new StopTimeDto(0L, 60L, true, "x", new TripDto("55", "0", new RouteDto("TRAM")));
        var scheduled = new StopTimeDto(0L, 120L, null, "x", new TripDto("55", "0", new RouteDto("SUBWAY")));

        var departures = TimetableMapper.map(response(new StopDto("A", "1", List.of(live, scheduled))),
            Set.of("55"), 0L).stops().get(0).departures();

        assertEquals(Mode.TRAM, departures.get(0).mode());
        assertTrue(departures.get(0).realtime());
        assertEquals(Mode.METRO, departures.get(1).mode());
        assertFalse(departures.get(1).realtime());
    }

    @Test
    public void emptyResponseGivesEmptyTimetable() {
        assertTrue(TimetableMapper.map(new TimetableResponse(null), Set.of("55"), 0L).stops().isEmpty());
    }
}
