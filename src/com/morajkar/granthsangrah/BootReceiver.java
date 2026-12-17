package com.morajkar.granthsangrah;
public class BootReceiver extends android.content.BroadcastReceiver {
    public void onReceive(android.content.Context c, android.content.Intent i) {
        android.content.SharedPreferences p = c.getSharedPreferences("rem", 0);
        if (p.getBoolean("on", false)) Bridge.arm(c, p.getInt("h", 6), p.getInt("m", 30));
    }
}
