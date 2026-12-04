package com.dubemthedsgnr.goodthoughts;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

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

    static void refreshAll(Context context) {
        AppWidgetManager m = AppWidgetManager.getInstance(context);
        int[] ids = m.getAppWidgetIds(new ComponentName(context, VerseWidget.class));
        RemoteViews v = build(context);
        for (int id : ids) m.updateAppWidget(id, v);
    }

    static RemoteViews build(Context context) {
        String[] thought = Verses.forWidget(context);
        RemoteViews v = new RemoteViews(context.getPackageName(), R.layout.widget);
        v.setTextViewText(R.id.verse, thought[0]);
        v.setTextViewText(R.id.ref, thought[1]);

        Intent open = new Intent(context, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(context, 0, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.body, openPi);

        Intent next = new Intent(context, VerseWidget.class).setAction(ACTION_NEXT);
        PendingIntent nextPi = PendingIntent.getBroadcast(context, 1, next,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.next, nextPi);
        return v;
    }
}
