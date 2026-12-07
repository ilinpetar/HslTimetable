package com.ddnsgeek.ilinpetar.hsltimetable.service

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import com.ddnsgeek.ilinpetar.hsltimetable.AppContainer
import com.ddnsgeek.ilinpetar.hsltimetable.R
import com.ddnsgeek.ilinpetar.hsltimetable.data.RefreshLoop
import com.ddnsgeek.ilinpetar.hsltimetable.data.TimetableRepository
import com.ddnsgeek.ilinpetar.hsltimetable.model.UiState
import com.ddnsgeek.ilinpetar.hsltimetable.notification.DepartureNotifier
import com.ddnsgeek.ilinpetar.hsltimetable.ui.ErrorMessages

/**
 * Keeps the departures notification fresh while the app is closed. Polls only while the screen
 * is on, since nobody can read the notification otherwise.
 */
class DepartureUpdateService : Service() {

    private lateinit var notifications: DepartureNotifier
    private lateinit var repository: TimetableRepository
    private lateinit var refreshLoop: RefreshLoop

    private val observer = Observer<UiState> { onState(it) }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_ON) refreshLoop.start() else refreshLoop.stop()
        }
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        val container = AppContainer.from(this)
        notifications = container.notifier
        repository = container.repository
        refreshLoop = RefreshLoop(repository)
        repository.state.observeForever(observer)
        val filter = IntentFilter(Intent.ACTION_SCREEN_ON).apply { addAction(Intent.ACTION_SCREEN_OFF) }
        ContextCompat.registerReceiver(this, screenReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ServiceCompat.startForeground(
            this, DepartureNotifier.NOTIFICATION_ID,
            notifications.build(getString(R.string.loading), ongoing = true),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
        )
        if (getSystemService(PowerManager::class.java).isInteractive) {
            refreshLoop.start()
        }
        return START_STICKY
    }

    private fun onState(state: UiState) {
        val timetable = state.timetable
        val error = state.error
        if (timetable != null && error == null && !state.loading) {
            val text = timetable.notificationText(System.currentTimeMillis() / 1000)
            notifications.show(text.ifEmpty { getString(R.string.no_departures_soon) }, ongoing = true)
        } else if (timetable == null && error != null) {
            notifications.show(ErrorMessages.text(this, error), ongoing = true)
        }
    }

    override fun onDestroy() {
        refreshLoop.stop()
        unregisterReceiver(screenReceiver)
        repository.state.removeObserver(observer)
        isRunning = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        @Volatile
        var isRunning = false
            private set

        fun start(context: Context) {
            ContextCompat.startForegroundService(context, Intent(context, DepartureUpdateService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, DepartureUpdateService::class.java))
        }
    }
}
