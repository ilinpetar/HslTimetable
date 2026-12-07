package com.ddnsgeek.ilinpetar.hsltimetable.data.remote;

import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

public class TimetableQueryTest {

    @Test
    public void listsQuotedStopIds() {
        var query = TimetableQuery.forStops(List.of("HSL:1", "HSL:2"));

        assertTrue(query.contains("stops(ids: [\"HSL:1\",\"HSL:2\"])"));
        assertTrue(query.contains("serviceDay"));
        assertTrue(query.contains("realtimeArrival"));
        assertTrue(query.contains("realtime\n"));
        assertTrue(query.contains("mode"));
    }

    @Test
    public void escapesQuotesAndBackslashes() {
        var query = TimetableQuery.forStops(List.of("a\"b\\c"));

        assertTrue(query.contains("ids: [\"a\\\"b\\\\c\"]"));
    }
}
