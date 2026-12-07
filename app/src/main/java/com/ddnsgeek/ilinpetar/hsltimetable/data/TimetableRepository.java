package com.ddnsgeek.ilinpetar.hsltimetable.data;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.DigitransitApi;
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.DigitransitClient;
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.TimetableQuery;
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.TimetableResponse;
import com.ddnsgeek.ilinpetar.hsltimetable.model.LoadError;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable;
import com.ddnsgeek.ilinpetar.hsltimetable.model.UiState;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Single source of truth shared by the Home screen and the background service. */
public final class TimetableRepository {

    private static volatile TimetableRepository instance;

    private final Prefs prefs;
    private final DigitransitApi api;
    private final MutableLiveData<UiState> state = new MutableLiveData<>(new UiState(false, null, null));
    private volatile Timetable lastGood;
    private volatile Call<TimetableResponse> inFlight;

    TimetableRepository(Prefs prefs, DigitransitApi api) {
        this.prefs = prefs;
        this.api = api;
    }

    public static TimetableRepository get(Context context) {
        var local = instance;
        if (local == null) {
            synchronized (TimetableRepository.class) {
                local = instance;
                if (local == null) {
                    local = new TimetableRepository(new Prefs(context.getApplicationContext()), DigitransitClient.api());
                    instance = local;
                }
            }
        }
        return local;
    }

    public LiveData<UiState> state() {
        return state;
    }

    /** Starts a refresh unless one is already running. Call from the main thread. */
    public void refresh() {
        if (inFlight != null) {
            return;
        }
        if (!prefs.isConfigured()) {
            fail(LoadError.of(LoadError.Kind.NOT_CONFIGURED));
            return;
        }
        var routes = prefs.routes();
        var call = api.fetchDepartures(prefs.subscriptionKey(), TimetableQuery.forStops(prefs.stops()));
        inFlight = call;
        state.postValue(new UiState(true, lastGood, null));
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<TimetableResponse> call, @NonNull Response<TimetableResponse> response) {
                inFlight = null;
                var body = response.body();
                if (!response.isSuccessful()) {
                    fail(LoadError.fromHttp(response.code()));
                } else if (body == null || body.data() == null || body.data().stops() == null) {
                    fail(LoadError.of(LoadError.Kind.EMPTY_RESPONSE));
                } else {
                    lastGood = TimetableMapper.map(body, routes, System.currentTimeMillis());
                    state.postValue(new UiState(false, lastGood, null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<TimetableResponse> call, @NonNull Throwable t) {
                inFlight = null;
                if (!call.isCanceled()) {
                    fail(LoadError.fromThrowable(t));
                }
            }
        });
    }

    private void fail(LoadError error) {
        state.postValue(new UiState(false, lastGood, error));
    }
}
