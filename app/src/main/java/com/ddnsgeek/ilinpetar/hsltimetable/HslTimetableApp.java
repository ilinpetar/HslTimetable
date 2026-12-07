package com.ddnsgeek.ilinpetar.hsltimetable;

import android.app.Application;

public class HslTimetableApp extends Application {

    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        container = new AppContainer(this);
        container.notifier().createChannel();
    }

    public AppContainer container() {
        return container;
    }
}
