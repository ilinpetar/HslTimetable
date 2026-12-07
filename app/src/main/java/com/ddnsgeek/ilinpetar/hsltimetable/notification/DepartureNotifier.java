package com.ddnsgeek.ilinpetar.hsltimetable.notification;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import com.ddnsgeek.ilinpetar.hsltimetable.MainActivity;
import com.ddnsgeek.ilinpetar.hsltimetable.R;

public final class DepartureNotifier {

    public static final int NOTIFICATION_ID = 1;
    private static final String CHANNEL_ID = "HstTimetableNotificationChannel";

    private final Context context;

    public DepartureNotifier(Context context) {
        this.context = context.getApplicationContext();
    }

    public void createChannel() {
        var channel = new NotificationChannel(CHANNEL_ID, context.getString(R.string.channel_name),
            NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(context.getString(R.string.channel_description));
        channel.setSound(null, null);
        channel.enableVibration(false);
        context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    /** @param ongoing true for the foreground-service notification, which the user cannot swipe away */
    public Notification build(String content, boolean ongoing) {
        var openApp = PendingIntent.getActivity(context, 0,
            new Intent(context, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        return new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.icon_bus_alert)
            .setColor(context.getColor(R.color.hsl_blue))
            .setContentTitle(context.getString(R.string.channel_description))
            .setContentText(content)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(content))
            .setContentIntent(openApp)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setOngoing(ongoing)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build();
    }

    /** Posts or updates the notification; removes it when there is nothing to show. */
    public void show(String content, boolean ongoing) {
        var manager = NotificationManagerCompat.from(context);
        if (content == null || content.isEmpty()) {
            manager.cancel(NOTIFICATION_ID);
            return;
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        manager.notify(NOTIFICATION_ID, build(content, ongoing));
    }
}
