package com.dubemthedsgnr.goodthoughts;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        notifyVerse(context, Verses.random());
        VerseWidget.refreshAll(context);
    }

    static void notifyVerse(Context context, String[] verse) {
        Reminders.ensureChannel(context);
        Intent open = new Intent(context, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, 2, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n = new Notification.Builder(context, Reminders.CHANNEL)
                .setSmallIcon(R.drawable.ic_notify)
                .setColor(0xFF2F7D4F)
                .setContentTitle(verse[1])
                .setContentText(verse[0])
                .setStyle(new Notification.BigTextStyle().bigText(verse[0]))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        nm.notify((int) (System.currentTimeMillis() % 100000), n);
    }
}
