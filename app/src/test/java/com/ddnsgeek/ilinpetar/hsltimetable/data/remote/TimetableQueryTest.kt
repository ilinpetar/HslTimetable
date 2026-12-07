package com.ddnsgeek.ilinpetar.hsltimetable.data.remote

import org.junit.Assert.assertTrue
import org.junit.Test

class TimetableQueryTest {

    @Test
    fun listsQuotedStopIds() {
        val query = TimetableQuery.forStops(listOf("HSL:1", "HSL:2"))

        assertTrue(query.contains("stops(ids: [\"HSL:1\",\"HSL:2\"])"))
        assertTrue(query.contains("serviceDay"))
        assertTrue(query.contains("realtimeArrival"))
        assertTrue(query.contains("realtime\n"))
        assertTrue(query.contains("mode"))
    }

    @Test
    fun escapesQuotesAndBackslashes() {
        val query = TimetableQuery.forStops(listOf("a\"b\\c"))

        assertTrue(query.contains("ids: [\"a\\\"b\\\\c\"]"))
    }
}
