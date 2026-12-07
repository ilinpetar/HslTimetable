package com.ddnsgeek.ilinpetar.hsltimetable.data.remote;

import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.TimetableResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface DigitransitApi {

    @Headers({"Content-Type: application/graphql"})
    @POST("routing/v2/hsl/gtfs/v1")
    Call<TimetableResponse> fetchDepartures(@Query("digitransit-subscription-key") String key, @Body String query);
}
