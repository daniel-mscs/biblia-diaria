package com.biblia.diaria;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    static final String EXTRA_TARGET = "target"; // "livro|capítulo|versículo"

    private WebView web;
    private String startTarget = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        readTarget(getIntent());

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor(isSystemDark() ? "#16130F" : "#FAF7F2"));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setTextZoom(100);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    private void readTarget(Intent i) {
        String t = i == null ? null : i.getStringExtra(EXTRA_TARGET);
        startTarget = t == null ? "" : t;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String t = intent.getStringExtra(EXTRA_TARGET);
        if (t != null && web != null) {
            String[] p = t.split("\\|");
            if (p.length >= 3) web.evaluateJavascript("app.open(" + p[0] + "," + p[1] + "," + p[2] + ")", null);
        }
    }

    private android.content.SharedPreferences prefs() {
        return getSharedPreferences("biblia", MODE_PRIVATE);
    }

    private String apiKey() {
        return prefs().getString("api_key", "");
    }

    private boolean isSystemDark() {
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    /** O usuário trocou o modo escuro do celular com o app aberto. */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (web != null) web.evaluateJavascript("window.app && app.systemTheme(" + isSystemDark() + ")", null);
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.app ? app.back() : false", new android.webkit.ValueCallback<String>() {
            @Override public void onReceiveValue(String value) {
                if (!"true".equals(value)) finish();
            }
        });
    }

    /** Funções chamadas pelo JavaScript da interface. */
    private class Bridge {
        @JavascriptInterface public String daily() { return Verses.today(MainActivity.this); }
        @JavascriptInterface public String randomVerse() { return Verses.random(MainActivity.this); }

        @JavascriptInterface public boolean systemDark() { return isSystemDark(); }

        // ---- Explicações (Claude) ----
        @JavascriptInterface public boolean hasApiKey() { return !apiKey().isEmpty(); }

        @JavascriptInterface public void setApiKey(String key) {
            prefs().edit().putString("api_key", key == null ? "" : key.trim()).apply();
        }

        /** Roda em segundo plano e devolve o resultado em app.onExplain(id, json). */
        @JavascriptInterface public void explain(final String id, final String messagesJson) {
            final String key = apiKey();
            new Thread(new Runnable() { @Override public void run() {
                org.json.JSONObject res;
                try {
                    res = Explainer.ask(key, new org.json.JSONArray(messagesJson));
                } catch (Exception e) {
                    res = new org.json.JSONObject();
                }
                final String js = "app.onExplain(" + org.json.JSONObject.quote(id) + "," + res.toString() + ")";
                runOnUiThread(new Runnable() { @Override public void run() { web.evaluateJavascript(js, null); } });
            }}).start();
        }

        @JavascriptInterface public void openUrl(String url) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))); } catch (Exception ignored) {}
        }

        @JavascriptInterface public void copy(String text) {
            android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(android.content.ClipData.newPlainText("versículo", text));
        }

        @JavascriptInterface public String startTarget() {
            String t = startTarget; startTarget = ""; return t;
        }

        @JavascriptInterface public void share(String text) {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(send, "Compartilhar versículo"));
        }

        @JavascriptInterface public void setDark(boolean dark) {
            runOnUiThread(new Runnable() { @Override public void run() {
                int bg = Color.parseColor(dark ? "#16130F" : "#FAF7F2");
                getWindow().setStatusBarColor(bg);
                getWindow().setNavigationBarColor(Color.parseColor(dark ? "#221D18" : "#FFFFFF"));
                web.setBackgroundColor(bg);
                View d = getWindow().getDecorView();
                int f = d.getSystemUiVisibility();
                f = dark ? (f & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR) : (f | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
                d.setSystemUiVisibility(f);
            }});
        }
    }
}
