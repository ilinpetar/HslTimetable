package com.ddnsgeek.ilinpetar.hsltimetable.model;

import static org.junit.Assert.assertEquals;

import com.ddnsgeek.ilinpetar.hsltimetable.model.LoadError.Kind;
import java.io.IOException;
import org.junit.Test;

public class LoadErrorTest {

    @Test
    public void mapsHttpStatusCodes() {
        assertEquals(Kind.BAD_KEY, LoadError.fromHttp(401).kind());
        assertEquals(Kind.BAD_KEY, LoadError.fromHttp(403).kind());
        assertEquals(Kind.RATE_LIMITED, LoadError.fromHttp(429).kind());
        assertEquals(new LoadError(Kind.HTTP, "500"), LoadError.fromHttp(500));
    }

    @Test
    public void mapsThrowables() {
        assertEquals(Kind.NETWORK, LoadError.fromThrowable(new IOException("boom")).kind());
        assertEquals(new LoadError(Kind.UNKNOWN, "bad"), LoadError.fromThrowable(new IllegalStateException("bad")));
    }
}
