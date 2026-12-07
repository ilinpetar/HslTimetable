package com.ddnsgeek.ilinpetar.hsltimetable

import android.content.Context
import com.ddnsgeek.ilinpetar.hsltimetable.data.Prefs
import com.ddnsgeek.ilinpetar.hsltimetable.data.TimetableRepository
import com.ddnsgeek.ilinpetar.hsltimetable.data.remote.DigitransitClient
import com.ddnsgeek.ilinpetar.hsltimetable.notification.DepartureNotifier

/** Owns the objects shared across the app (one instance per process, created by [HslTimetableApp]). */
class AppContainer internal constructor(appContext: Context) {

    val prefs = Prefs(appContext)
    val repository = TimetableRepository(prefs, DigitransitClient.create())
    val notifier = DepartureNotifier(appContext)

    companion object {
        fun from(context: Context) = (context.applicationContext as HslTimetableApp).container
    }
}
