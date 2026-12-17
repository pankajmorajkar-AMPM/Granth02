package com.morajkar.granthsangrah;
public class ReminderReceiver extends android.content.BroadcastReceiver {
    public void onReceive(android.content.Context c, android.content.Intent in) {
        android.content.SharedPreferences p = c.getSharedPreferences("rem", 0);
        if (!p.getBoolean("on", false)) return;
        android.app.NotificationManager nm = (android.app.NotificationManager) c.getSystemService("notification");
        android.app.Notification.Builder b;
        if (android.os.Build.VERSION.SDK_INT < 26) b = new android.app.Notification.Builder(c);
        else {
            nm.createNotificationChannel(new android.app.NotificationChannel("paath", "\u0906\u091c\u091a\u093e \u092a\u093e\u0920", 3));
            b = new android.app.Notification.Builder(c, "paath");
        }
        android.content.Intent i = new android.content.Intent(c, MainActivity.class);
        i.setFlags(335544320);
        b.setSmallIcon(2130837504).setContentTitle(p.getString("title", "\u0906\u091c\u091a\u093e \u092a\u093e\u0920"))
         .setContentText(p.getString("text", "\u092a\u093e\u0930\u093e\u092f\u0923\u093e\u091a\u0940 \u0935\u0947\u0933 \u091d\u093e\u0932\u0940 \u0906\u0939\u0947."))
         .setContentIntent(android.app.PendingIntent.getActivity(c, 12, i, 201326592)).setAutoCancel(true).setColor(-7594728);
        try { nm.notify(21, b.build()); } catch (Exception e) { }
    }
}
