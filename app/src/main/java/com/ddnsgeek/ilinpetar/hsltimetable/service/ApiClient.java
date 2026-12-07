package com.ddnsgeek.ilinpetar.hsltimetable.service;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

/** Holds a single Retrofit/OkHttp instance so connections and threads are reused. */
public final class ApiClient {

    private static volatile GraphQLService service;

    private ApiClient() {
    }

    public static GraphQLService service() {
        var local = service;
        if (local == null) {
            synchronized (ApiClient.class) {
                local = service;
                if (local == null) {
                    local = new Retrofit.Builder()
                        .baseUrl("https://api.digitransit.fi/")
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()
                        .create(GraphQLService.class);
                    service = local;
                }
            }
        }
        return local;
    }
}
