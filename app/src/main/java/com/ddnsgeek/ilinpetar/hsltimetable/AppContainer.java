package com.ddnsgeek.ilinpetar.hsltimetable;

import android.content.Context;
import com.ddnsgeek.ilinpetar.hsltimetable.data.Prefs;
import com.ddnsgeek.ilinpetar.hsltimetable.data.TimetableRepository;
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.DigitransitClient;
import com.ddnsgeek.ilinpetar.hsltimetable.notification.DepartureNotifier;

/** Owns the objects shared across the app (one instance per process, created by {@link HslTimetableApp}). */
public final class AppContainer {

    private final Prefs prefs;
    private final TimetableRepository repository;
    private final DepartureNotifier notifier;

    AppContainer(Context appContext) {
        prefs = new Prefs(appContext);
        repository = new TimetableRepository(prefs, DigitransitClient.create());
        notifier = new DepartureNotifier(appContext);
    }

    public static AppContainer from(Context context) {
        return ((HslTimetableApp) context.getApplicationContext()).container();
    }

    public Prefs prefs() {
        return prefs;
    }

    public TimetableRepository repository() {
        return repository;
    }

    public DepartureNotifier notifier() {
        return notifier;
    }
}
