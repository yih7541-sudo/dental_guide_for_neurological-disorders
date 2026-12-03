package com.neurodental.guide;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * 화면 내용(index.html)은 GitHub에서 자동으로 받아 와요.
 * 1) 저장된 최신본(없으면 앱에 들어 있는 기본본)을 바로 보여 주고
 * 2) 뒤에서 GitHub의 최신본을 받아 저장한 뒤, 첫 화면에 있을 때 바로 새로 고쳐요.
 * 항상 같은 주소(BASE)로 열어서 체크한 기록이 유지돼요.
 */
public class MainActivity extends Activity {
    private static final String REMOTE =
        "https://raw.githubusercontent.com/yih7541-sudo/dental_guide_for_neurological-disorders/main/app/src/main/assets/index.html";
    private static final String BASE = "https://neuro-dental.app/";
    private static final String MARK = "app-content-v1";

    private WebView web;
    private String current;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#f7f4ee"));
        getWindow().getDecorView().setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setTextZoom(100);
        web.setWebViewClient(new WebViewClient());
        web.setBackgroundColor(Color.parseColor("#f7f4ee"));
        android.widget.FrameLayout root = new android.widget.FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#f7f4ee"));
        root.addView(web);
        // 상태바·내비게이션바에 화면이 가려지지 않게 여백 주기 (Android 15 이상 대응)
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                         insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        setContentView(root);

        current = readCached();
        if (current == null) current = readAsset();
        show(current);
        checkUpdate();
    }

    private void show(String html) {
        web.loadDataWithBaseURL(BASE, html, "text/html", "utf-8", null);
    }

    private File cacheFile() { return new File(getFilesDir(), "index.html"); }

    private String readCached() {
        try {
            File f = cacheFile();
            if (!f.exists()) return null;
            String h = readAll(new java.io.FileInputStream(f));
            return valid(h) ? h : null;
        } catch (Exception e) { return null; }
    }

    private String readAsset() {
        try { return readAll(getAssets().open("index.html")); }
        catch (Exception e) { return "<h1>내용을 불러오지 못했어요</h1>"; }
    }

    private static boolean valid(String h) {
        return h != null && h.length() > 10000 && h.contains(MARK) && h.contains("androidBack");
    }

    private static String readAll(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192]; int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close();
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    private void checkUpdate() {
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(REMOTE + "?t=" + System.currentTimeMillis()).openConnection();
                c.setConnectTimeout(8000);
                c.setReadTimeout(15000);
                c.setUseCaches(false);
                if (c.getResponseCode() != 200) return;
                String h = readAll(c.getInputStream());
                if (!valid(h) || h.equals(current)) return;
                FileOutputStream fo = new FileOutputStream(cacheFile());
                fo.write(h.getBytes(StandardCharsets.UTF_8));
                fo.close();
                runOnUiThread(() -> web.evaluateJavascript("(!location.hash||location.hash==='#')", v -> {
                    if ("true".equals(v)) { current = h; show(h); }
                }));
            } catch (Exception ignored) { }
        }).start();
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.androidBack && window.androidBack()", v -> {
            if (!"true".equals(v)) MainActivity.super.onBackPressed();
        });
    }
}
