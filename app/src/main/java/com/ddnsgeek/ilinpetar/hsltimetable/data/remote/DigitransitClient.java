package com.ddnsgeek.ilinpetar.hsltimetable.data.remote;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

/** Creates the Digitransit API. Create it once and share it so connections and threads are reused. */
public final class DigitransitClient {

    private DigitransitClient() {
    }

    public static DigitransitApi create() {
        return new Retrofit.Builder()
            .baseUrl("https://api.digitransit.fi/")
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DigitransitApi.class);
    }
}
