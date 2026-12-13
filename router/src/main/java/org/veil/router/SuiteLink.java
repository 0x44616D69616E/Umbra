package org.veil.router;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import java.io.IOException;

/** Public app navigation; status IPC authenticates the installed signer, not raw SAM sockets. */
final class SuiteLink {
    static final String UMBRA="org.veil.router";
    static void open(Activity a,String pkg,String repo){
        Intent launch=a.getPackageManager().getLaunchIntentForPackage(pkg);
        if(launch!=null){try{a.startActivity(launch);return;}catch(RuntimeException ignored){}}
        new AlertDialog.Builder(a).setTitle("Get "+repo).setMessage("Open the official GitHub release page in another app? This uses ordinary internet outside the I2P session. No automatic download or installation.").setNegativeButton("Cancel",null).setPositiveButton("Open releases",(d,w)->{
            try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/0x44616D69616E/"+repo+"/releases")));}catch(RuntimeException ex){new AlertDialog.Builder(a).setMessage("No external browser available. Visit the repository from a trusted connection.").setPositiveButton("Close",null).show();}
        }).show();
    }
}
