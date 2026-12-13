package org.veil.router;
import java.util.*;

public final class StartupProfileTest {
    static int count;
    static void check(boolean ok, String message){count++;if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        Map<String,String> settings=new HashMap<>();settings.put("ports","standard");settings.put("sam.enabled","true");settings.put("httpExit","true");settings.put("httpproxy.outproxy","http://"+"a".repeat(52)+".b32.i2p");
        RouterConfig custom=new RouterConfig(settings);
        Map<String,String> before=new HashMap<>(custom.values());
        List<String> trusted=Arrays.asList("org.hush.messenger","org.shadowboard.app","org.unrelated.app");
        for(StartupProfile p:StartupProfile.values()){
            RouterConfig c=p.config(custom,trusted);
            if(p==StartupProfile.CUSTOM){check(c==custom,"custom unchanged");check(c.exit(),"custom policy retained");continue;}
            boolean browser=p==StartupProfile.VEIL||p==StartupProfile.ALL;
            boolean sam=p!=StartupProfile.VEIL;
            check(c.strict(),"strict "+p);check(!c.routerOnly(),"router "+p);
            check(c.requireAlways()&&c.requireLockdown(),"requirements "+p);
            check(c.on("httpproxy.enabled")==browser,"HTTP "+p);check(c.on("sam.enabled")==sam,"SAM "+p);
            check(!c.exit()&&!c.on("socksproxy.outproxy.enabled"),"no exit "+p);
            check(c.get("ports").equals("random"),"random ports "+p);
            check(c.get("tunnels").isEmpty(),"no custom tunnel "+p);
            for(String s:new String[]{"socksproxy","bob","i2cp","i2pcontrol"})check(!c.on(s+".enabled"),"unused interface "+s);
            for(boolean vpn:new boolean[]{false,true})for(boolean a:new boolean[]{false,true})for(boolean l:new boolean[]{false,true})check(c.protection(vpn,a,l)==(vpn&&a&&l),"protection truth table "+p);
            check(c.apps().size()==(p==StartupProfile.ALL?2:sam?1:0),"allowlist "+p);
            check(!c.apps().contains("org.unrelated.app"),"no unexpected package");
            try(PortPlan ports=new PortPlan(c)){
                check(ports.ports.containsKey("sam")==sam,"SAM allocation");check(ports.ports.containsKey("sam.udp")==sam,"SAM UDP allocation");check(ports.ports.containsKey("httpproxy")==browser,"HTTP allocation");
                check(ports.ports.size()==(sam?2:0)+(browser?1:0),"only expected ports");
                String ini=c.config(ports.ports,ports.console,"testpassword");check(ini.contains("[sam]\nenabled="+sam+"\n"),"SAM INI");check(ini.contains("[httpproxy]\nenabled="+browser+"\n"),"HTTP INI");
                check(!ini.contains("address=0.0.0.0"),"loopback only");check(c.tunnels(ports.ports).isEmpty(),"no hidden tunnels");
            }
        }
        check(custom.values().equals(before),"preserve custom settings");
        check(StartupProfile.ALL.config(custom,Collections.emptyList()).apps().isEmpty(),"absent apps omitted");
        check(StartupProfile.ALL.config(custom,Collections.singleton("org.hush.messenger")).apps().equals(Collections.singletonList("org.hush.messenger")),"only present HUSH");
        check(!StartupProfile.compatible(StartupProfile.HUSH.config(custom,trusted),StartupProfile.SHADOWBOARD.config(custom,trusted)),"different protected app policies");
        check(!StartupProfile.compatible(StartupProfile.HUSH.config(custom,trusted),StartupProfile.VEIL.config(custom,trusted)),"changed policy cannot reuse service");
        check(!StartupProfile.compatible(null,custom),"missing active config rejected");
        check(StartupProfile.from("bad")==StartupProfile.VEIL,"unknown selection safe default");
        check(StartupProfile.summary(StartupProfile.HUSH.config(custom,trusted)).contains("lockdown required"),"SAM warning");
        check(StartupProfile.summary(StartupProfile.VEIL.config(custom,trusted)).contains("lockdown required"),"strict warning");
        check(StartupProfile.summary(custom).contains("HTTP outproxy enabled"),"custom warning");
        System.out.println("Startup profile checks passed: "+count);
    }
}
