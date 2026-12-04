package com.dubemthedsgnr.goodthoughts;

import android.content.Context;

import java.util.Calendar;

/** The streak is stored on the phone so both the app and the widgets can read it. Dates are "yyyy-m-d". */
public final class Streak {
    private Streak() {}

    public static final int DONE = 1, TODAY = 2, EMPTY = 0;

    static String start(Context c) {
        return Verses.prefs(c).getString("streak_start", "");
    }

    static void setStart(Context c, String ymd) {
        if (parse(ymd) == null) return;
        Verses.prefs(c).edit().putString("streak_start", ymd).apply();
    }

    static Calendar parse(String s) {
        if (s == null) return null;
        String[] p = s.split("-");
        if (p.length != 3) return null;
        try {
            Calendar c = Calendar.getInstance();
            c.clear();
            c.set(Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2]));
            return c;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static Calendar today() {
        Calendar n = Calendar.getInstance();
        Calendar t = Calendar.getInstance();
        t.clear();
        t.set(n.get(Calendar.YEAR), n.get(Calendar.MONTH), n.get(Calendar.DAY_OF_MONTH));
        return t;
    }

    /** Whole days since the start, or -1 when no streak has been started. */
    public static int days(Context c) {
        Calendar st = parse(start(c));
        if (st == null) return -1;
        long diff = today().getTimeInMillis() - st.getTimeInMillis();
        return (int) Math.max(0, Math.round(diff / 86400000.0));
    }

    /** Monday to Sunday of this week: DONE, TODAY or EMPTY. */
    public static int[] week(Context c) {
        int[] out = new int[7];
        Calendar t = today();
        Calendar st = parse(start(c));
        Calendar d = (Calendar) t.clone();
        int back = (t.get(Calendar.DAY_OF_WEEK) + 5) % 7; // Monday = 0
        d.add(Calendar.DAY_OF_YEAR, -back);
        for (int i = 0; i < 7; i++) {
            boolean isToday = d.equals(t);
            boolean done = st != null && !d.before(st) && d.before(t);
            out[i] = done ? DONE : isToday ? TODAY : EMPTY;
            d.add(Calendar.DAY_OF_YEAR, 1);
        }
        return out;
    }
}
