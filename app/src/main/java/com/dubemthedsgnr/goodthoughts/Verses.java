package com.dubemthedsgnr.goodthoughts;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;
import java.util.Random;

/** Verses from the World English Bible (British Edition), public domain. */
public final class Verses {
    private Verses() {}

    public static final String[][] ALL = {
        {"Finally, brothers, whatever things are true, whatever things are honourable, whatever things are just, whatever things are pure, whatever things are lovely, whatever things are of good report: if there is any virtue, and if there is any praise, think about these things.", "Philippians 4:8"},
        {"No temptation has taken you except what is common to man. God is faithful, who will not allow you to be tempted above what you are able, but will with the temptation also make the way of escape, that you may be able to endure it.", "1 Corinthians 10:13"},
        {"Blessed are the pure in heart, for they shall see God.", "Matthew 5:8"},
        {"Don't be conformed to this world, but be transformed by the renewing of your mind.", "Romans 12:2"},
        {"Flee from youthful lusts; but pursue righteousness, faith, love, and peace with those who call on the Lord out of a pure heart.", "2 Timothy 2:22"},
        {"But I say, walk by the Spirit, and you won't fulfil the lust of the flesh.", "Galatians 5:16"},
        {"Be subject therefore to God. But resist the devil, and he will flee from you.", "James 4:7"},
        {"If we confess our sins, he is faithful and righteous to forgive us the sins, and to cleanse us from all unrighteousness.", "1 John 1:9"},
        {"There is therefore now no condemnation to those who are in Christ Jesus.", "Romans 8:1"},
        {"I can do all things through Christ, who strengthens me.", "Philippians 4:13"},
        {"Watch and pray, that you don't enter into temptation. The spirit indeed is willing, but the flesh is weak.", "Matthew 26:41"},
        {"Set your mind on the things that are above, not on the things that are on the earth.", "Colossians 3:2"},
        {"Therefore if anyone is in Christ, he is a new creation. The old things have passed away. Behold, all things have become new.", "2 Corinthians 5:17"},
        {"Let's not be weary in doing good, for we will reap in due season, if we don't give up.", "Galatians 6:9"},
        {"Let's therefore draw near with boldness to the throne of grace, that we may receive mercy and may find grace for help in time of need.", "Hebrews 4:16"},
        {"How can a young man keep his way pure? By living according to your word.", "Psalm 119:9"},
        {"I have hidden your word in my heart, that I might not sin against you.", "Psalm 119:11"},
        {"Create in me a clean heart, O God. Renew a right spirit within me.", "Psalm 51:10"},
        {"Turn my eyes away from looking at worthless things. Revive me in your ways.", "Psalm 119:37"},
        {"I will set no vile thing before my eyes.", "Psalm 101:3"},
        {"God is our refuge and strength, a very present help in trouble.", "Psalm 46:1"},
        {"As far as the east is from the west, so far has he removed our transgressions from us.", "Psalm 103:12"},
        {"Search me, God, and know my heart. Try me, and know my thoughts. See if there is any wicked way in me, and lead me in the everlasting way.", "Psalm 139:23, 24"},
        {"My help comes from the LORD, who made heaven and earth.", "Psalm 121:2"},
        {"Keep your heart with all diligence, for out of it is the wellspring of life.", "Proverbs 4:23"},
        {"Don't lust after her beauty in your heart, neither let her captivate you with her eyelids.", "Proverbs 6:25"},
        {"Trust in the LORD with all your heart, and don't lean on your own understanding. In all your ways acknowledge him, and he will make your paths straight.", "Proverbs 3:5, 6"},
        {"For a righteous man falls seven times and rises up again.", "Proverbs 24:16"},
        {"Like a city that is broken down and without walls is a man whose spirit is without restraint.", "Proverbs 25:28"},
        {"Your mind is a garden. You decide what grows there.", "Good thought"},
        {"Urges rise like waves, peak, and fall. Ride this one out; it will pass in minutes.", "Good thought"},
        {"Falling is not the end. Getting back up is the whole journey.", "Good thought"}
    };

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("gt", Context.MODE_PRIVATE);
    }

    /** Thought shown on the widget, as {text, theme}: changes every day, and moves on when Next is tapped. */
    public static String[] forWidget(Context c) {
        int day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        int offset = prefs(c).getInt("widget_offset", 0);
        int i = Math.floorMod(day * 7 + offset, Thoughts.ALL.length);
        return Thoughts.ALL[i];
    }

    public static void nextForWidget(Context c) {
        SharedPreferences p = prefs(c);
        p.edit().putInt("widget_offset", p.getInt("widget_offset", 0) + 1).apply();
    }

    public static String[] random() {
        return ALL[new Random().nextInt(ALL.length)];
    }
}
