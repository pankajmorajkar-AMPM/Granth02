package com.morajkar.granthsangrah;

import android.webkit.JavascriptInterface;

public final class Bridge {
    private final MainActivity act;
    Bridge(MainActivity a) { act = a; }

    static void arm(android.content.Context c, int h, int m) {
        android.app.AlarmManager am = (android.app.AlarmManager) c.getSystemService("alarm");
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(11, h); cal.set(12, m); cal.set(13, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(6, 1);
        am.setInexactRepeating(0, cal.getTimeInMillis(), 86400000L, reminderIntent(c));
    }

    static android.app.PendingIntent reminderIntent(android.content.Context c) {
        return android.app.PendingIntent.getBroadcast(c, 11, new android.content.Intent(c, ReminderReceiver.class), 201326592);
    }

    @JavascriptInterface public boolean cancelReminder() {
        act.getSharedPreferences("rem", 0).edit().putBoolean("on", false).apply();
        ((android.app.AlarmManager) act.getSystemService("alarm")).cancel(reminderIntent(act));
        return true;
    }

    @JavascriptInterface public boolean scheduleReminder(int h, int m, String title, String text) {
        act.getSharedPreferences("rem", 0).edit().putBoolean("on", true).putInt("h", h).putInt("m", m).putString("title", title).putString("text", text).apply();
        act.runOnUiThread(new PermissionAsk(act));
        arm(act, h, m);
        return true;
    }

    @JavascriptInterface public void setVolumeKeys(boolean on) { act.setVolumeKeys(on); }

    @JavascriptInterface public boolean shareImage(String b64, String text) {
        try {
            java.io.File dir = new java.io.File(act.getCacheDir(), "share");
            dir.mkdirs();
            java.io.FileOutputStream o = new java.io.FileOutputStream(new java.io.File(dir, "shlok.png"));
            o.write(android.util.Base64.decode(b64, 0));
            o.close();
            android.net.Uri u = android.net.Uri.parse("content://com.morajkar.granthsangrah.share/shlok.png");
            android.content.Intent i = new android.content.Intent("android.intent.action.SEND");
            i.setType("image/png");
            i.putExtra("android.intent.extra.STREAM", u);
            i.putExtra("android.intent.extra.TEXT", text);
            i.addFlags(1);
            android.content.Intent ch = android.content.Intent.createChooser(i, "\u0936\u0947\u0905\u0930 \u0915\u0930\u093e");
            ch.addFlags(1);
            act.startActivity(ch);
            return true;
        } catch (Exception e) { return false; }
    }

    @JavascriptInterface public boolean vibrate(int ms) {
        try {
            android.os.Vibrator v = (android.os.Vibrator) act.getSystemService("vibrator");
            if (v == null) return false;
            if (android.os.Build.VERSION.SDK_INT < 26) v.vibrate((long) ms);
            else v.vibrate(android.os.VibrationEffect.createOneShot((long) ms, -1));
            return true;
        } catch (Exception e) { return false; }
    }

    /* ── text to speech ── */
    @JavascriptInterface public int ttsState() { return act.tts == null ? -1 : act.tts.state; }
    @JavascriptInterface public String ttsVoices() { return act.tts == null ? "[]" : act.tts.voicesJson(); }
    @JavascriptInterface public void ttsSetVoice(String n) { if (act.tts != null) act.tts.setVoice(n); }
    @JavascriptInterface public void ttsSetRate(float r, float p) { if (act.tts != null) act.tts.setRate(r, p); }
    @JavascriptInterface public boolean ttsSpeak(String text, String id, boolean flush) { return act.tts != null && act.tts.speak(text, id, flush); }
    @JavascriptInterface public boolean ttsPause(int ms, String id) { return act.tts != null && act.tts.pause(ms, id); }
    @JavascriptInterface public void ttsStop() { if (act.tts != null) act.tts.stop(); }
    @JavascriptInterface public void keepAwake(final boolean on) {
        act.runOnUiThread(new Runnable() { public void run() {
            if (on) act.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            else act.getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } });
    }
    @JavascriptInterface public void ttsInstall() { if (act.tts != null) act.tts.openInstall(); }
}
