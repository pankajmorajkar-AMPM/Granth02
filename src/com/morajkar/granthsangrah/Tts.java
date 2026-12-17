package com.morajkar.granthsangrah;

import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import java.util.Locale;

/* Native text-to-speech for Marathi (mr-IN), preferring a soft female voice. */
final class Tts extends android.speech.tts.UtteranceProgressListener implements TextToSpeech.OnInitListener {
    private final MainActivity act;
    private TextToSpeech tts;
    volatile int state = 0;          // 0 init, 1 ready, -1 no engine, -2 language data missing
    private float rate = 0.9f, pitch = 1.05f;
    private String voiceName = "";

    Tts(MainActivity a) {
        act = a;
        android.content.SharedPreferences p = a.getSharedPreferences("tts", 0);
        voiceName = p.getString("voice", "");
        try { tts = new TextToSpeech(a.getApplicationContext(), this); } catch (Exception e) { state = -1; }
    }

    public void onInit(int status) {
        if (status != 0 || tts == null) { state = -1; notifyJs(); return; }
        tts.setOnUtteranceProgressListener(this);
        int r = tts.setLanguage(new Locale("mr", "IN"));
        if (r < 0) {
            int h = tts.setLanguage(new Locale("hi", "IN"));
            state = h < 0 ? -2 : 1;
            if (h >= 0) state = 2;   // fallback: Hindi voice (Devanagari)
        } else state = 1;
        applyVoice();
        tts.setSpeechRate(rate);
        tts.setPitch(pitch);
        notifyJs();
    }

    private static boolean isFemaleName(String n) {
        String s = n.toLowerCase(Locale.ROOT);
        return s.contains("female") || s.contains("-f-") || s.matches(".*-x-[a-z]{2}f-.*") || s.endsWith("f-local") || s.endsWith("f-network");
    }

    private void applyVoice() {
        try {
            java.util.Set<Voice> vs = tts.getVoices();
            if (vs == null) return;
            Voice best = null; int bestScore = -999;
            for (Voice v : vs) {
                Locale l = v.getLocale();
                if (l == null) continue;
                String lang = l.getLanguage();
                if (!"mr".equals(lang) && !(state == 2 && "hi".equals(lang))) continue;
                String n = v.getName();
                if (voiceName.length() > 0 && voiceName.equals(n)) { best = v; break; }
                int sc = v.getQuality() / 100;
                if (!v.isNetworkConnectionRequired()) sc += 3;
                java.util.Set<String> f = v.getFeatures();
                if (f != null && f.contains("notInstalled")) sc -= 10;
                if (isFemaleName(n)) sc += 5;
                if ("mr".equals(lang)) sc += 8;
                if (sc > bestScore) { bestScore = sc; best = v; }
            }
            if (best != null) tts.setVoice(best);
        } catch (Exception e) { }
    }

    String voicesJson() {
        StringBuilder b = new StringBuilder("[");
        try {
            java.util.Set<Voice> vs = tts == null ? null : tts.getVoices();
            Voice cur = tts == null ? null : tts.getVoice();
            if (vs != null) for (Voice v : vs) {
                Locale l = v.getLocale();
                if (l == null) continue;
                String lang = l.getLanguage();
                if (!"mr".equals(lang) && !"hi".equals(lang)) continue;
                if (b.length() > 1) b.append(',');
                b.append("{\"n\":\"").append(v.getName().replace("\"", "")).append("\",\"l\":\"").append(lang)
                 .append("\",\"net\":").append(v.isNetworkConnectionRequired())
                 .append(",\"f\":").append(isFemaleName(v.getName()))
                 .append(",\"cur\":").append(cur != null && cur.getName().equals(v.getName())).append('}');
            }
        } catch (Exception e) { }
        return b.append(']').toString();
    }

    void setVoice(String n) {
        voiceName = n == null ? "" : n;
        act.getSharedPreferences("tts", 0).edit().putString("voice", voiceName).apply();
        if (state > 0) applyVoice();
    }

    void setRate(float r, float p) {
        rate = r; pitch = p;
        if (tts != null && state > 0) { tts.setSpeechRate(r); tts.setPitch(p); }
    }

    boolean speak(String text, String id, boolean flush) {
        if (tts == null || state <= 0) return false;
        android.os.Bundle b = new android.os.Bundle();
        b.putString("utteranceId", id);
        int max = TextToSpeech.getMaxSpeechInputLength() - 10;
        if (text.length() > max) text = text.substring(0, max);
        return tts.speak(text, flush ? 0 : 1, b, id) == 0;
    }

    boolean pause(long ms, String id) {
        if (tts == null || state <= 0) return false;
        return tts.playSilentUtterance(ms, 1, id) == 0;
    }

    void stop() { if (tts != null) tts.stop(); }
    void shutdown() { try { if (tts != null) { tts.stop(); tts.shutdown(); } } catch (Exception e) { } }

    void openInstall() {
        try {
            android.content.Intent i = new android.content.Intent("android.speech.tts.engine.INSTALL_TTS_DATA");
            i.addFlags(268435456);
            act.startActivity(i);
        } catch (Exception e) {
            try {
                android.content.Intent i = new android.content.Intent("com.android.settings.TTS_SETTINGS");
                i.addFlags(268435456);
                act.startActivity(i);
            } catch (Exception e2) { }
        }
    }

    private void notifyJs() { act.js("window.granthTts&&window.granthTts('state','" + state + "')"); }
    public void onStart(String id) { act.js("window.granthTts&&window.granthTts('start','" + id + "')"); }
    public void onDone(String id) { act.js("window.granthTts&&window.granthTts('done','" + id + "')"); }
    public void onError(String id) { act.js("window.granthTts&&window.granthTts('error','" + id + "')"); }
    public void onError(String id, int code) { onError(id); }
    @Override public void onRangeStart(String id, int start, int end, int frame) { act.js("window.granthTts&&window.granthTts('range','" + id + "'," + start + ")"); }
}
