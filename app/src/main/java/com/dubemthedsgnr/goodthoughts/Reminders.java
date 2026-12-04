package com.dubemthedsgnr.goodthoughts;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.Calendar;

/** Three daily reminder slots: morning, afternoon, night. */
public final class Reminders {
    private Reminders() {}

    static final String CHANNEL = "verses";
    static final int[][] DEFAULTS = {{7, 0}, {13, 0}, {21, 0}};

    static int hour(Context c, int s) { return Verses.prefs(c).getInt("r" + s + "_h", DEFAULTS[s][0]); }
    static int minute(Context c, int s) { return Verses.prefs(c).getInt("r" + s + "_m", DEFAULTS[s][1]); }
    static boolean on(Context c, int s) { return Verses.prefs(c).getBoolean("r" + s + "_on", true); }

    static String json(Context c) {
        StringBuilder b = new StringBuilder("[");
        for (int s = 0; s < 3; s++) {
            if (s > 0) b.append(',');
            b.append("{\"h\":").append(hour(c, s))
             .append(",\"m\":").append(minute(c, s))
             .append(",\"on\":").append(on(c, s)).append('}');
        }
        return b.append(']').toString();
    }

    static void set(Context c, int s, int h, int m, boolean enabled) {
        if (s < 0 || s > 2) return;
        SharedPreferences.Editor e = Verses.prefs(c).edit();
        e.putInt("r" + s + "_h", h).putInt("r" + s + "_m", m).putBoolean("r" + s + "_on", enabled).apply();
        scheduleAll(c);
    }

    static void ensureChannel(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm.getNotificationChannel(CHANNEL) == null) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "Daily verses", NotificationManager.IMPORTANCE_DEFAULT);
            ch.setDescription("A verse or good thought at the times you choose");
            nm.createNotificationChannel(ch);
        }
    }

    static PendingIntent pi(Context c, int s) {
        Intent i = new Intent(c, ReminderReceiver.class).putExtra("slot", s);
        return PendingIntent.getBroadcast(c, 100 + s, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static void scheduleAll(Context c) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        for (int s = 0; s < 3; s++) {
            PendingIntent p = pi(c, s);
            am.cancel(p);
            if (!on(c, s)) continue;
            Calendar t = Calendar.getInstance();
            t.set(Calendar.HOUR_OF_DAY, hour(c, s));
            t.set(Calendar.MINUTE, minute(c, s));
            t.set(Calendar.SECOND, 0);
            t.set(Calendar.MILLISECOND, 0);
            if (t.getTimeInMillis() <= System.currentTimeMillis()) t.add(Calendar.DAY_OF_YEAR, 1);
            am.setInexactRepeating(AlarmManager.RTC_WAKEUP, t.getTimeInMillis(), AlarmManager.INTERVAL_DAY, p);
        }
    }
}
