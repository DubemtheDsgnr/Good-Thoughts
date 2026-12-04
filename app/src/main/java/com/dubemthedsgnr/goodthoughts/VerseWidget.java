package com.dubemthedsgnr.goodthoughts;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;

/** Thought of the day widget: a thought or quote, the scripture below it, and the streak. */
public class VerseWidget extends AppWidgetProvider {
    static final String ACTION_NEXT = "com.dubemthedsgnr.goodthoughts.NEXT_VERSE";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) manager.updateAppWidget(id, build(context));
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_NEXT.equals(intent.getAction())) {
            Verses.nextForWidget(context);
            refreshAll(context);
        }
    }

    /** Refresh both widgets. */
    static void refreshAll(Context context) {
        AppWidgetManager m = AppWidgetManager.getInstance(context);
        int[] ids = m.getAppWidgetIds(new ComponentName(context, VerseWidget.class));
        if (ids.length > 0) {
            RemoteViews v = build(context);
            for (int id : ids) m.updateAppWidget(id, v);
        }
        StreakWidget.refreshAll(context);
    }

    static PendingIntent openApp(Context context) {
        Intent open = new Intent(context, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(context, 0, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static RemoteViews build(Context context) {
        String[] thought = Verses.thoughtForWidget(context);
        String[] verse = Verses.verseForWidget(context);
        int days = Streak.days(context);

        RemoteViews v = new RemoteViews(context.getPackageName(), R.layout.widget);
        v.setTextViewText(R.id.theme, thought[2]);
        v.setTextViewText(R.id.thought, thought[0]);
        v.setTextViewText(R.id.detail, thought[1]);
        v.setTextViewText(R.id.verse, verse[0]);
        v.setTextViewText(R.id.ref, verse[1]);
        if (days >= 0) {
            v.setViewVisibility(R.id.streak_chip, View.VISIBLE);
            v.setTextViewText(R.id.streak_count, String.valueOf(days));
        } else {
            v.setViewVisibility(R.id.streak_chip, View.GONE);
        }

        v.setOnClickPendingIntent(R.id.body, openApp(context));
        Intent next = new Intent(context, VerseWidget.class).setAction(ACTION_NEXT);
        PendingIntent nextPi = PendingIntent.getBroadcast(context, 1, next,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.next, nextPi);
        return v;
    }
}
