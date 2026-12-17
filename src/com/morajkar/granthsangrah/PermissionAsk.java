package com.morajkar.granthsangrah;
public final class PermissionAsk implements Runnable {
    private final MainActivity act;
    PermissionAsk(MainActivity a) { act = a; }
    public void run() { act.askNotificationPermission(); }
}
