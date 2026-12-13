package org.veil.router;

public final class VpnDisconnectPolicy {
    private VpnDisconnectPolicy(){}
    public static boolean requiresSettings(boolean serviceKnown,boolean always,boolean lockdown){return !serviceKnown||always||lockdown;}
}
