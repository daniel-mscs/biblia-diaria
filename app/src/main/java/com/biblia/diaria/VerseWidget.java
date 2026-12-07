package com.biblia.diaria;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.util.Calendar;

/** Widget da tela inicial com o versículo do dia. */
public class VerseWidget extends AppWidgetProvider {
    private static final String ACTION_SHUFFLE = "com.biblia.diaria.SHUFFLE";
    private static final String ACTION_MIDNIGHT = "com.biblia.diaria.MIDNIGHT";

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        render(ctx, mgr, ids, Verses.today(ctx), true);
        scheduleMidnight(ctx);
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        String a = intent.getAction();
        if (ACTION_SHUFFLE.equals(a) || ACTION_MIDNIGHT.equals(a)) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, VerseWidget.class));
            boolean daily = ACTION_MIDNIGHT.equals(a);
            render(ctx, mgr, ids, daily ? Verses.today(ctx) : Verses.random(ctx), daily);
            if (daily) scheduleMidnight(ctx);
            return;
        }
        super.onReceive(ctx, intent);
    }

    @Override
    public void onDisabled(Context ctx) {
        ((AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE)).cancel(midnightIntent(ctx));
    }

    private static void render(Context ctx, AppWidgetManager mgr, int[] ids, String line, boolean daily) {
        String[] v = Verses.split(line);
        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget);
        rv.setTextViewText(R.id.label, daily ? "VERSÍCULO DO DIA" : "VERSÍCULO ALEATÓRIO");
        rv.setTextViewText(R.id.verse, "“" + v[4] + "”");
        rv.setTextViewText(R.id.ref, v[3]);

        Intent open = new Intent(ctx, MainActivity.class);
        open.putExtra(MainActivity.EXTRA_TARGET, v[0] + "|" + v[1] + "|" + v[2]);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        rv.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(ctx, 1, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

        Intent shuffle = new Intent(ctx, VerseWidget.class).setAction(ACTION_SHUFFLE);
        rv.setOnClickPendingIntent(R.id.shuffle, PendingIntent.getBroadcast(ctx, 2, shuffle,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

        mgr.updateAppWidget(ids, rv);
    }

    private static PendingIntent midnightIntent(Context ctx) {
        Intent i = new Intent(ctx, VerseWidget.class).setAction(ACTION_MIDNIGHT);
        return PendingIntent.getBroadcast(ctx, 3, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Agenda a troca do versículo logo após a meia-noite. */
    private static void scheduleMidnight(Context ctx) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, 1);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 1);
        c.set(Calendar.SECOND, 0);
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        am.set(AlarmManager.RTC, c.getTimeInMillis(), midnightIntent(ctx));
    }
}
