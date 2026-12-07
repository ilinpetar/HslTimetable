package com.ddnsgeek.ilinpetar.hsltimetable.data.remote

import com.ddnsgeek.ilinpetar.hsltimetable.data.TimetableMapper
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.TimetableResponse
import com.ddnsgeek.ilinpetar.hsltimetable.model.Mode
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards the Gson-to-DTO mapping, which relies on reflection and on the property names. */
class TimetableResponseJsonTest {

    private val json = """
        {"data":{"stops":[{"name":"Kamppi","code":"H1","stoptimesWithoutPatterns":[
          {"serviceDay":1000,"realtimeArrival":90,"realtime":true,"headsign":"Pasila",
           "trip":{"routeShortName":"55","directionId":"0","route":{"mode":"TRAM"}}},
          {"serviceDay":1000,"realtimeArrival":120,"realtime":false,"headsign":null,
           "trip":{"routeShortName":"56","directionId":"1","route":{"mode":"BUS"}}}
        ]}]}}
    """.trimIndent()

    @Test
    fun parsesTheServerResponseIntoTheModel() {
        val response = Gson().fromJson(json, TimetableResponse::class.java)

        val timetable = TimetableMapper.map(response, setOf("55", "56"), 0L)

        val stop = timetable.stops.single()
        assertEquals("Kamppi", stop.name)
        assertEquals("H1", stop.code)
        assertEquals(listOf("55", "56"), stop.departures.map { it.route })
        assertEquals(1090L, stop.departures[0].epochSeconds)
        assertEquals(Mode.TRAM, stop.departures[0].mode)
        assertTrue(stop.departures[0].realtime)
        assertEquals("", stop.departures[1].headsign)
    }
}
