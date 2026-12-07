package com.ddnsgeek.ilinpetar.hsltimetable.data

import android.os.Handler
import android.os.Looper

/** Refreshes the repository immediately and then every [INTERVAL_MS] until stopped. */
class RefreshLoop(private val repository: TimetableRepository) {

    private val handler = Handler(Looper.getMainLooper())

    private val task = object : Runnable {
        override fun run() {
            repository.refresh()
            handler.postDelayed(this, INTERVAL_MS)
        }
    }

    fun start() {
        handler.removeCallbacks(task)
        handler.post(task)
    }

    fun stop() = handler.removeCallbacks(task)

    companion object {
        const val INTERVAL_MS = 30_000L
    }
}
