package com.morajkar.granthsangrah;
public final class BackCallback implements android.webkit.ValueCallback<String> {
    private final MainActivity act;
    BackCallback(MainActivity a) { act = a; }
    public void onReceiveValue(String v) { if (v == null || !String.valueOf(v).contains("1")) act.superBack(); }
}
