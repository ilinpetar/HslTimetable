package com.ddnsgeek.ilinpetar.hsltimetable;

import android.app.Application;
import com.ddnsgeek.ilinpetar.hsltimetable.ui.ThemeMode;

public class HslTimetableApp extends Application {

    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        container = new AppContainer(this);
        container.notifier().createChannel();
        // apply the saved theme before any activity is created
        ThemeMode.fromValue(container.prefs().theme()).apply();
    }

    public AppContainer container() {
        return container;
    }
}
