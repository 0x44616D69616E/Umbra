package org.veil.router;

public final class VpnSetupPrompt {
    private boolean pending;
    public void arm(){pending=true;}
    public void cancel(){pending=false;}
    public boolean observe(boolean vpn,boolean always,boolean lockdown){
        if(!pending||!vpn)return false;
        pending=false;
        return !always||!lockdown;
    }
}
