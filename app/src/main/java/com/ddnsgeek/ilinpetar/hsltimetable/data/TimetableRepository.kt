package com.ddnsgeek.ilinpetar.hsltimetable.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.DigitransitApi
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.TimetableQuery
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.TimetableResponse
import com.ddnsgeek.ilinpetar.hsltimetable.model.LoadError
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable
import com.ddnsgeek.ilinpetar.hsltimetable.model.UiState
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/** Single source of truth shared by the Home screen and the background service. */
class TimetableRepository(private val prefs: Prefs, private val api: DigitransitApi) {

    private val _state = MutableLiveData(UiState(loading = false, timetable = null, error = null))
    val state: LiveData<UiState> get() = _state

    @Volatile
    private var lastGood: Timetable? = null

    @Volatile
    private var inFlight: Call<TimetableResponse>? = null

    /** Starts a refresh unless one is already running. Call from the main thread. */
    fun refresh() {
        if (inFlight != null) return
        if (!prefs.isConfigured) {
            fail(LoadError.of(LoadError.Kind.NOT_CONFIGURED))
            return
        }
        val routes = prefs.routes
        val call = api.fetchDepartures(prefs.subscriptionKey, TimetableQuery.forStops(prefs.stops))
        inFlight = call
        _state.postValue(UiState(loading = true, timetable = lastGood, error = null))
        call.enqueue(object : Callback<TimetableResponse> {
            override fun onResponse(call: Call<TimetableResponse>, response: Response<TimetableResponse>) {
                inFlight = null
                val body = response.body()
                if (!response.isSuccessful) {
                    fail(LoadError.fromHttp(response.code()))
                } else if (body?.data?.stops == null) {
                    fail(LoadError.of(LoadError.Kind.EMPTY_RESPONSE))
                } else {
                    val timetable = TimetableMapper.map(body, routes, System.currentTimeMillis())
                    lastGood = timetable
                    _state.postValue(UiState(loading = false, timetable = timetable, error = null))
                }
            }

            override fun onFailure(call: Call<TimetableResponse>, t: Throwable) {
                inFlight = null
                if (!call.isCanceled) fail(LoadError.fromThrowable(t))
            }
        })
    }

    private fun fail(error: LoadError) {
        _state.postValue(UiState(loading = false, timetable = lastGood, error = error))
    }
}
