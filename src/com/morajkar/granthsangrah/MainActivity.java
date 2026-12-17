package com.morajkar.granthsangrah;

public class MainActivity extends android.app.Activity {
    private volatile boolean volumeKeys = false;
    android.webkit.WebView web;
    Tts tts;

    private void hideSystemBars() {
        android.view.Window w = getWindow();
        if (android.os.Build.VERSION.SDK_INT < 30) {
            w.getDecorView().setSystemUiVisibility(5894);
        } else {
            w.setDecorFitsSystemWindows(false);
            android.view.WindowInsetsController c = w.getInsetsController();
            if (c != null) {
                c.hide(android.view.WindowInsets.Type.statusBars() | android.view.WindowInsets.Type.navigationBars());
                c.setSystemBarsBehavior(2);
            }
        }
    }

    void askNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 7);
        }
    }

    public boolean dispatchKeyEvent(android.view.KeyEvent e) {
        int k = e.getKeyCode();
        if (!volumeKeys || (k != 25 && k != 24)) return super.dispatchKeyEvent(e);
        if (e.getAction() == 0 && e.getRepeatCount() == 0) {
            web.evaluateJavascript("window.granthKey&&window.granthKey('" + (k == 25 ? "next" : "prev") + "')", null);
        }
        return true;
    }

    public void onBackPressed() {
        web.evaluateJavascript("(window.onAndroidBack&&window.onAndroidBack())?'1':'0'", new BackCallback(this));
    }

    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        android.view.Window w = getWindow();
        w.addFlags(128);
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            android.view.WindowManager.LayoutParams a = w.getAttributes();
            a.layoutInDisplayCutoutMode = 1;
            w.setAttributes(a);
        }
        web = new android.webkit.WebView(this);
        web.setBackgroundColor(android.graphics.Color.parseColor("#5A100B"));
        web.setOverScrollMode(2);
        web.setVerticalScrollBarEnabled(false);
        web.setHorizontalScrollBarEnabled(false);
        android.webkit.WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setTextZoom(100);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        tts = new Tts(this);
        web.addJavascriptInterface(new Bridge(this), "AndroidBridge");
        web.setWebChromeClient(new android.webkit.WebChromeClient());
        web.setWebViewClient(new LocalClient());
        setContentView(web);
        hideSystemBars();
        if (b == null) web.loadUrl("file:///android_asset/index.html");
        else web.restoreState(b);
    }

    void js(final String code) {
        runOnUiThread(new JsRun(this, code));
    }

    protected void onPause() { super.onPause(); web.onPause(); }
    protected void onResume() { super.onResume(); web.onResume(); hideSystemBars(); }
    protected void onDestroy() { if (tts != null) tts.shutdown(); super.onDestroy(); }
    protected void onSaveInstanceState(android.os.Bundle b) { super.onSaveInstanceState(b); web.saveState(b); }
    public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) hideSystemBars(); }
    void setVolumeKeys(boolean v) { volumeKeys = v; }
    void superBack() { super.onBackPressed(); }
}
