package org.veil.router;

import android.os.Bundle;
import java.util.Locale;

final class ConnectionDisplay {
    final String label,detail; final int color; final boolean busy,verified;
    ConnectionDisplay(Bundle b){
        boolean ready=b.getBoolean("routerReady"),wanted=b.getBoolean("requested"),failed=b.getBoolean("failed"),guard=b.getBoolean("guard"),auto=b.getBoolean("autoCheck"),checking=b.getBoolean("checking");
        verified=ready&&"verified".equals(b.getString("reachability"));
        long sec=b.getLong("elapsed")/1000,age=b.getLong("verifiedAge",-1)/1000;
        String elapsed=String.format(Locale.ROOT,"%02d:%02d",sec/60,sec%60);
        busy=wanted&&!failed&&guard&&!verified&&(!ready||checking||auto);
        color=verified?0xff83e6a4:wanted&&!failed?0xffffce81:0xffff929a;
        if(verified){label="I2P online";detail="Stage 4 of 4 · Remote response verified"+(checking?" · Refreshing":" · "+age+" s ago");}
        else if(failed){label="Router error";detail=b.getString("stage","Router failed. Retry.");}
        else if(!wanted){label="Offline";detail="Connect Umbra to begin.";}
        else if(!guard){label="Setup required";detail="Stage 1 of 4 · Check Android VPN requirements for the selected profile.";}
        else if(!ready){label="Starting I2P";detail="Stage 2 of 4 · "+b.getString("stage","Starting local proxy")+"\nPlease wait · "+elapsed;}
        else if(b.getInt("port")==0){label="Local router ready";detail="Local interfaces available. Remote I2P connectivity is unverified; verify from a companion app.";}
        else if(checking){label="Verifying I2P";detail="Stage 3 of 4 · Checking an I2P destination\nPlease wait · "+elapsed;}
        else if(auto){label="Preparing tunnels";detail="Stage 3 of 4 · Waiting for a verified remote response. Retrying automatically.\nPlease wait · "+elapsed;}
        else {label="Proxy ready";detail="Stage 3 of 4 · Remote connectivity unverified. Tap Verify I2P.";}
    }
}
