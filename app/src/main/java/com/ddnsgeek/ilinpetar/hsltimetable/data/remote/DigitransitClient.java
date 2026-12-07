package com.ddnsgeek.ilinpetar.hsltimetable.data.remote;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

/** Holds a single Retrofit/OkHttp instance so connections and threads are reused. */
public final class DigitransitClient {

    private static volatile DigitransitApi api;

    private DigitransitClient() {
    }

    public static DigitransitApi api() {
        var local = api;
        if (local == null) {
            synchronized (DigitransitClient.class) {
                local = api;
                if (local == null) {
                    local = new Retrofit.Builder()
                        .baseUrl("https://api.digitransit.fi/")
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()
                        .create(DigitransitApi.class);
                    api = local;
                }
            }
        }
        return local;
    }
}
