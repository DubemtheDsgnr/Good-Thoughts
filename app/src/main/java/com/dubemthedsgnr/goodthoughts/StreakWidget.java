package com.dubemthedsgnr.goodthoughts;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.widget.RemoteViews;

/** Small streak widget: flame, day count and this week's dots. */
public class StreakWidget extends AppWidgetProvider {
    static final int[] DOTS = {R.id.d0, R.id.d1, R.id.d2, R.id.d3, R.id.d4, R.id.d5, R.id.d6};

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) manager.updateAppWidget(id, build(context));
    }

    static void refreshAll(Context context) {
        AppWidgetManager m = AppWidgetManager.getInstance(context);
        int[] ids = m.getAppWidgetIds(new ComponentName(context, StreakWidget.class));
        if (ids.length == 0) return;
        RemoteViews v = build(context);
        for (int id : ids) m.updateAppWidget(id, v);
    }

    static RemoteViews build(Context context) {
        int days = Streak.days(context);
        RemoteViews v = new RemoteViews(context.getPackageName(), R.layout.widget_streak);
        if (days < 0) {
            v.setTextViewText(R.id.count, "0");
            v.setTextViewText(R.id.caption, "Tap to start");
        } else {
            v.setTextViewText(R.id.count, String.valueOf(days));
            v.setTextViewText(R.id.caption, "day streak");
        }
        int[] week = Streak.week(context);
        for (int i = 0; i < 7; i++) {
            int res = week[i] == Streak.DONE ? R.drawable.dot_done
                    : week[i] == Streak.TODAY ? R.drawable.dot_today : R.drawable.dot_empty;
            v.setImageViewResource(DOTS[i], res);
        }
        v.setOnClickPendingIntent(R.id.root, VerseWidget.openApp(context));
        return v;
    }
}
