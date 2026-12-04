package com.dubemthedsgnr.goodthoughts;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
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
        web.addJavascriptInterface(new Bridge(getApplicationContext()), "GoodThoughtsAndroid");

        if (savedInstanceState != null) web.restoreState(savedInstanceState);
        else web.loadUrl("file:///android_asset/index.html");

        Reminders.ensureChannel(this);
        Reminders.scheduleAll(this);
        VerseWidget.refreshAll(this);

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript(
            "(function(){var o=document.getElementById('ov');if(o&&o.classList.contains('on')){document.getElementById('ovClose').click();return 1}return 0})()",
            r -> { if (!"1".equals(r)) finish(); });
    }

    static class Bridge {
        private final Context c;
        Bridge(Context c) { this.c = c; }

        @JavascriptInterface public String getReminders() { return Reminders.json(c); }

        @JavascriptInterface public void setReminder(int slot, int hour, int minute, boolean on) {
            Reminders.set(c, slot, hour, minute, on);
        }

        @JavascriptInterface public void testNotification() {
            ReminderReceiver.notifyVerse(c, Verses.random());
        }
    }
}
