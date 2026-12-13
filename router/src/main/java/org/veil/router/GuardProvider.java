package org.veil.router;

import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Binder;
import android.content.pm.PackageManager;
import java.util.Arrays;

public final class GuardProvider extends ContentProvider {
    @Override public boolean onCreate(){return true;}
    @Override public Bundle call(String method,String arg,Bundle extras){
        getContext().enforceCallingOrSelfPermission("org.veil.permission.GUARD","Guard access denied");
        String pkg=getCallingPackage();int uid=Binder.getCallingUid();PackageManager pm=getContext().getPackageManager();String[] packages=pm.getPackagesForUid(uid);
        if(!ClientPolicy.allowed(pkg,method)||packages==null||!Arrays.asList(packages).contains(pkg)||pm.checkSignatures(uid,android.os.Process.myUid())!=PackageManager.SIGNATURE_MATCH)throw new SecurityException("Unauthorized suite client or operation");
        if("rotate".equals(method)){Bundle b=new Bundle();b.putBoolean("accepted",GuardService.rotate());return b;}
        if("check".equals(method)){Bundle b=new Bundle();b.putBoolean("accepted",GuardService.checkConnection());return b;}
        if("disconnect".equals(method))return GuardService.disconnect(getContext());
        if(!"status".equals(method))throw new SecurityException("Unsupported operation");
        return GuardService.snapshot();
    }
    @Override public Cursor query(Uri u,String[] p,String s,String[] a,String o){return null;}
    @Override public String getType(Uri u){return null;}
    @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
    @Override public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
    @Override public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
}
