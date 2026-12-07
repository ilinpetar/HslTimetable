package com.ddnsgeek.ilinpetar.hsltimetable.service;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import androidx.annotation.NonNull;
import androidx.core.app.ServiceCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import com.ddnsgeek.ilinpetar.hsltimetable.R;
import com.ddnsgeek.ilinpetar.hsltimetable.data.TimetableRepository;
import com.ddnsgeek.ilinpetar.hsltimetable.model.UiState;
import com.ddnsgeek.ilinpetar.hsltimetable.notification.DepartureNotifier;
import com.ddnsgeek.ilinpetar.hsltimetable.ui.ErrorMessages;

/**
 * Keeps the departures notification fresh while the app is closed. Polls only while the screen
 * is on, since nobody can read the notification otherwise.
 */
public class DepartureUpdateService extends Service {

    private static final long REFRESH_INTERVAL_MS = 30_000;
    private static volatile boolean running;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private DepartureNotifier notifications;
    private TimetableRepository repository;

    private final Runnable refreshTask = new Runnable() {
        @Override
        public void run() {
            repository.refresh();
            handler.postDelayed(this, REFRESH_INTERVAL_MS);
        }
    };

    private final Observer<UiState> observer = this::onState;

    private final BroadcastReceiver screenReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (Intent.ACTION_SCREEN_ON.equals(intent.getAction())) {
                startPolling();
            } else {
                stopPolling();
            }
        }
    };

    public static boolean isRunning() {
        return running;
    }

    public static void start(Context context) {
        ContextCompat.startForegroundService(context, new Intent(context, DepartureUpdateService.class));
    }

    public static void stop(Context context) {
        context.stopService(new Intent(context, DepartureUpdateService.class));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        running = true;
        notifications = new DepartureNotifier(this);
        notifications.createChannel();
        repository = TimetableRepository.get(this);
        repository.state().observeForever(observer);
        var filter = new IntentFilter(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        ContextCompat.registerReceiver(this, screenReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        ServiceCompat.startForeground(this, DepartureNotifier.NOTIFICATION_ID,
            notifications.build(getString(R.string.loading), true),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        if (getSystemService(PowerManager.class).isInteractive()) {
            startPolling();
        }
        return START_STICKY;
    }

    private void startPolling() {
        handler.removeCallbacks(refreshTask);
        handler.post(refreshTask);
    }

    private void stopPolling() {
        handler.removeCallbacks(refreshTask);
    }

    private void onState(@NonNull UiState state) {
        if (state.timetable() != null && state.error() == null && !state.loading()) {
            var text = state.timetable().notificationText(System.currentTimeMillis() / 1000);
            notifications.show(text.isEmpty() ? getString(R.string.no_departures_soon) : text, true);
        } else if (state.timetable() == null && state.error() != null) {
            notifications.show(ErrorMessages.text(this, state.error()), true);
        }
    }

    @Override
    public void onDestroy() {
        stopPolling();
        unregisterReceiver(screenReceiver);
        repository.state().removeObserver(observer);
        running = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
