package com.hafal.kosakata;

import android.Manifest;
import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.util.Locale;

public class MainActivity extends Activity {
    WebView wv;
    TextToSpeech tts;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        wv = new WebView(this);
        setContentView(wv);
        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        wv.setWebViewClient(new WebViewClient());
        wv.addJavascriptInterface(new Bridge(), "Android");
        tts = new TextToSpeech(this, st -> { if (st == TextToSpeech.SUCCESS) tts.setLanguage(Locale.US); });
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        wv.loadUrl("file:///android_asset/index.html");
    }

    class Bridge {
        @JavascriptInterface public void speak(String t) { tts.speak(t, TextToSpeech.QUEUE_FLUSH, null, "u"); }
        @JavascriptInterface public void setReminder(boolean on, int h, int m) { Reminder.set(MainActivity.this, on, h, m); }
        @JavascriptInterface public void studied(String day) { getSharedPreferences("h", 0).edit().putString("studied", day).apply(); }
    }

    @Override public void onBackPressed() {
        wv.evaluateJavascript("window.hb?window.hb():false", v -> { if (!"true".equals(v)) finish(); });
    }

    @Override protected void onDestroy() { if (tts != null) tts.shutdown(); super.onDestroy(); }
}
