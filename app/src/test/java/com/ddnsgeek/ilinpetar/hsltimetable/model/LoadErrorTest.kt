package com.ddnsgeek.ilinpetar.hsltimetable.model

import com.ddnsgeek.ilinpetar.hsltimetable.model.LoadError.Kind
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Test

class LoadErrorTest {

    @Test
    fun mapsHttpStatusCodes() {
        assertEquals(Kind.BAD_KEY, LoadError.fromHttp(401).kind)
        assertEquals(Kind.BAD_KEY, LoadError.fromHttp(403).kind)
        assertEquals(Kind.RATE_LIMITED, LoadError.fromHttp(429).kind)
        assertEquals(LoadError(Kind.HTTP, "500"), LoadError.fromHttp(500))
    }

    @Test
    fun mapsThrowables() {
        assertEquals(Kind.NETWORK, LoadError.fromThrowable(IOException("boom")).kind)
        assertEquals(LoadError(Kind.UNKNOWN, "bad"), LoadError.fromThrowable(IllegalStateException("bad")))
    }
}
