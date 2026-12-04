package com.dubemthedsgnr.goodthoughts;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "GoodThoughtsAndroid");

        if (savedInstanceState != null) web.restoreState(savedInstanceState);
        else web.loadUrl("file:///android_asset/index.html");

        Reminders.ensureChannel(this);
        Reminders.scheduleAll(this);
        VerseWidget.refreshAll(this);
        askNotificationPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        VerseWidget.refreshAll(this);
    }

    void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    boolean canNotify() {
        return Build.VERSION.SDK_INT < 33
                || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.gtCloseOverlay?window.gtCloseOverlay():0", r -> {
            if (!"1".equals(r)) finish();
        });
    }

    class Bridge {
        @JavascriptInterface public String getReminders() { return Reminders.json(MainActivity.this); }

        @JavascriptInterface public void setReminder(int slot, int hour, int minute, boolean on) {
            Reminders.set(MainActivity.this, slot, hour, minute, on);
        }

        @JavascriptInterface public void testNotification() {
            if (canNotify()) ReminderReceiver.notifyVerse(MainActivity.this, Verses.random());
            else runOnUiThread(MainActivity.this::askNotificationPermission);
        }

        @JavascriptInterface public String getStreakStart() { return Streak.start(MainActivity.this); }

        @JavascriptInterface public void setStreakStart(String ymd) {
            Streak.setStart(MainActivity.this, ymd);
            VerseWidget.refreshAll(MainActivity.this);
        }
    }
}
