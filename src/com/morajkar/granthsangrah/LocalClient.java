package com.morajkar.granthsangrah;
public final class LocalClient extends android.webkit.WebViewClient {
    public boolean shouldOverrideUrlLoading(android.webkit.WebView v, android.webkit.WebResourceRequest r) {
        return !r.getUrl().toString().startsWith("file:///android_asset/");
    }
}
