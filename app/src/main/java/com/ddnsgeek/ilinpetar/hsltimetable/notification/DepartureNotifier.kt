package com.ddnsgeek.ilinpetar.hsltimetable.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ddnsgeek.ilinpetar.hsltimetable.MainActivity
import com.ddnsgeek.ilinpetar.hsltimetable.R

class DepartureNotifier(context: Context) {

    private val context: Context = context.applicationContext

    fun createChannel() {
        val channel = NotificationChannel(CHANNEL_ID, context.getString(R.string.channel_name), NotificationManager.IMPORTANCE_DEFAULT)
            .apply {
                description = context.getString(R.string.channel_description)
                setSound(null, null)
                enableVibration(false)
            }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** @param ongoing true for the foreground-service notification, which the user cannot swipe away */
    fun build(content: String, ongoing: Boolean): Notification {
        val openApp = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.icon_bus_alert)
            .setColor(context.getColor(R.color.hsl_blue))
            .setContentTitle(context.getString(R.string.channel_description))
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setContentIntent(openApp)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setOngoing(ongoing)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    /** Posts or updates the notification; removes it when there is nothing to show. */
    fun show(content: String?, ongoing: Boolean) {
        val manager = NotificationManagerCompat.from(context)
        if (content.isNullOrEmpty()) {
            manager.cancel(NOTIFICATION_ID)
            return
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        manager.notify(NOTIFICATION_ID, build(content, ongoing))
    }

    companion object {
        const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "HstTimetableNotificationChannel"
    }
}
