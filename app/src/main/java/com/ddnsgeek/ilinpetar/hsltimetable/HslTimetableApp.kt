package com.ddnsgeek.ilinpetar.hsltimetable

import android.app.Application
import com.ddnsgeek.ilinpetar.hsltimetable.ui.ThemeMode

class HslTimetableApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.notifier.createChannel()
        // apply the saved theme before any activity is created
        ThemeMode.fromValue(container.prefs.theme).applyTheme()
    }
}
