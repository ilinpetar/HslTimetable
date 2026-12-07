package com.ddnsgeek.ilinpetar.hsltimetable.data;

import android.os.Handler;
import android.os.Looper;

/** Refreshes the repository immediately and then every {@link #INTERVAL_MS} until stopped. */
public final class RefreshLoop {

    public static final long INTERVAL_MS = 30_000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable task;

    public RefreshLoop(TimetableRepository repository) {
        this.task = new Runnable() {
            @Override
            public void run() {
                repository.refresh();
                handler.postDelayed(this, INTERVAL_MS);
            }
        };
    }

    public void start() {
        handler.removeCallbacks(task);
        handler.post(task);
    }

    public void stop() {
        handler.removeCallbacks(task);
    }
}
