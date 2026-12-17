package com.morajkar.granthsangrah;
final class JsRun implements Runnable {
    private final MainActivity act; private final String code;
    JsRun(MainActivity a, String c) { act = a; code = c; }
    public void run() { try { if (act.web != null) act.web.evaluateJavascript(code, null); } catch (Exception e) { } }
}
