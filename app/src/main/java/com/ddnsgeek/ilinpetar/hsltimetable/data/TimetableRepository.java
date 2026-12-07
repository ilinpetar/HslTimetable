package com.ddnsgeek.ilinpetar.hsltimetable.data;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.preference.PreferenceManager;
import com.ddnsgeek.ilinpetar.hsltimetable.R;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.Departure;
import com.ddnsgeek.ilinpetar.hsltimetable.model.Timetable.StopDepartures;
import com.ddnsgeek.ilinpetar.hsltimetable.model.UiState;
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.DigitransitClient;
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto.TimetableResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Single source of truth shared by the Home screen and the background service. */
public final class TimetableRepository {

    private static final String GRAPHQL_QUERY = """
        {
          stops(ids: [%s]) {
            name
            code
            stoptimesWithoutPatterns(timeRange: 1800, numberOfDepartures: 10) {
              serviceDay
              realtimeArrival
              headsign
              trip {
                routeShortName
                directionId
              }
            }
          }
        }
        """;

    private static volatile TimetableRepository instance;

    private final Context context;
    private final MutableLiveData<UiState> state = new MutableLiveData<>(new UiState(false, null, null));
    private volatile Timetable lastGood;
    private volatile Call<TimetableResponse> inFlight;

    private TimetableRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    public static TimetableRepository get(Context context) {
        var local = instance;
        if (local == null) {
            synchronized (TimetableRepository.class) {
                local = instance;
                if (local == null) {
                    local = new TimetableRepository(context);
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
        var preferences = PreferenceManager.getDefaultSharedPreferences(context);
        Set<String> routes = preferences.getStringSet("multi_select_routes_preference", new HashSet<>());
        Set<String> stops = preferences.getStringSet("multi_select_stops_preference", new HashSet<>());
        if (stops.isEmpty() || routes.isEmpty()) {
            state.postValue(new UiState(false, lastGood, context.getString(R.string.error_not_configured)));
            return;
        }
        var stopIds = stops.stream()
            .map(stop -> "\"" + stop.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
            .collect(Collectors.joining(","));
        var key = preferences.getString("subscription_key", "");

        var call = DigitransitClient.api().fetchDepartures(key, GRAPHQL_QUERY.formatted(stopIds));
        inFlight = call;
        state.postValue(new UiState(true, lastGood, null));
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<TimetableResponse> call, @NonNull Response<TimetableResponse> response) {
                inFlight = null;
                var body = response.body();
                if (!response.isSuccessful()) {
                    fail(httpError(response.code()));
                } else if (body == null || body.data() == null || body.data().stops() == null) {
                    fail(context.getString(R.string.error_empty_response));
                } else {
                    lastGood = parse(body, routes);
                    state.postValue(new UiState(false, lastGood, null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<TimetableResponse> call, @NonNull Throwable t) {
                inFlight = null;
                if (call.isCanceled()) {
                    return;
                }
                fail(t instanceof IOException
                    ? context.getString(R.string.error_network)
                    : String.valueOf(t.getLocalizedMessage()));
            }
        });
    }

    private void fail(String message) {
        state.postValue(new UiState(false, lastGood, message));
    }

    private String httpError(int code) {
        return switch (code) {
            case 401, 403 -> context.getString(R.string.error_key);
            case 429 -> context.getString(R.string.error_rate_limited);
            default -> "HTTP " + code;
        };
    }

    private static Timetable parse(TimetableResponse response, Set<String> routes) {
        var sections = new ArrayList<StopDepartures>();
        for (var stop : response.data().stops()) {
            if (stop == null) {
                continue;
            }
            var departures = new ArrayList<Departure>();
            if (stop.stoptimesWithoutPatterns() != null) {
                for (var stopTime : stop.stoptimesWithoutPatterns()) {
                    if (stopTime == null || stopTime.trip() == null
                        || stopTime.serviceDay() == null || stopTime.realtimeArrival() == null
                        || !routes.contains(stopTime.trip().routeShortName())) {
                        continue;
                    }
                    departures.add(new Departure(
                        stopTime.trip().routeShortName(),
                        stopTime.headsign() == null ? "" : stopTime.headsign(),
                        stopTime.serviceDay() + stopTime.realtimeArrival()));
                }
            }
            sections.add(new StopDepartures(
                stop.name() == null ? "" : stop.name(),
                stop.code() == null ? "" : stop.code(),
                departures));
        }
        return new Timetable(sections, System.currentTimeMillis());
    }
}
