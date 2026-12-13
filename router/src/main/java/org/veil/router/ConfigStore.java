package org.veil.router;
import android.content.*;
import java.util.*;
final class ConfigStore {
    static RouterConfig load(Context c){Map<String,String> m=new HashMap<>();for(Map.Entry<String,?> e:c.getSharedPreferences("advanced",0).getAll().entrySet()){if(!(e.getValue() instanceof String))throw new IllegalArgumentException("Invalid stored settings");m.put(e.getKey(),(String)e.getValue());}return new RouterConfig(m);}
    // Separate committed launch snapshot so service restarts cannot silently use a different policy.
    private static final String LAUNCH="startup-config";
    static StartupProfile lastProfile(Context c){return StartupProfile.from(c.getSharedPreferences(LAUNCH,0).getString("profile", "VEIL"));}
    static RouterConfig loadLaunch(Context c){
        SharedPreferences p=c.getSharedPreferences(LAUNCH,0);
        if(!p.contains("profile"))return RouterConfig.defaults();
        if(!"2".equals(p.getString("policyRevision","")))throw new IllegalArgumentException("Select a startup profile again after updating Umbra");
        Map<String,String> m=new HashMap<>();
        for(Map.Entry<String,?> e:p.getAll().entrySet()){
            if(e.getKey().equals("profile")||e.getKey().equals("policyRevision"))continue;
            if(!(e.getValue() instanceof String))throw new IllegalArgumentException("Invalid launch configuration");
            m.put(e.getKey(),(String)e.getValue());
        }
        if(m.size()!=RouterConfig.FIELDS.size())throw new IllegalArgumentException("Incomplete launch configuration");
        return new RouterConfig(m);
    }
    static boolean saveLaunch(Context c,StartupProfile profile,RouterConfig cfg){
        SharedPreferences.Editor e=c.getSharedPreferences(LAUNCH,0).edit().clear().putString("profile",profile.name()).putString("policyRevision","2");
        for(Map.Entry<String,String> v:cfg.values().entrySet())e.putString(v.getKey(),v.getValue());
        return e.commit();
    }
    static String launchLabel(Context c){SharedPreferences p=c.getSharedPreferences(LAUNCH,0);return p.contains("profile")?lastProfile(c).title:"Previous configuration";}
    static boolean save(Context c,RouterConfig cfg){SharedPreferences.Editor e=c.getSharedPreferences("advanced",0).edit().clear();for(Map.Entry<String,String> v:cfg.values().entrySet())e.putString(v.getKey(),v.getValue());return e.commit();}
}
