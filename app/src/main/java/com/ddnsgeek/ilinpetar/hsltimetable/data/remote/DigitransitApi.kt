package com.ddnsgeek.ilinpetar.hsltimetable.data.remote

import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.TimetableResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface DigitransitApi {

    @Headers("Content-Type: application/graphql")
    @POST("routing/v2/hsl/gtfs/v1")
    fun fetchDepartures(
        @Query("digitransit-subscription-key") key: String,
        @Body query: String,
    ): Call<TimetableResponse>
}
