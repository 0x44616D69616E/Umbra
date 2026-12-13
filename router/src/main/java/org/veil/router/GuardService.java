package org.veil.router;

import android.app.*;
import android.content.*;
import android.net.VpnService;
import android.os.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.Map;
import java.util.Collections;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

public final class GuardService extends VpnService {
    static volatile GuardService active;
    private volatile ParcelFileDescriptor tun;
    private volatile java.lang.Process child;
    private volatile boolean stopping, proxyReady, draining, requested, failed;private volatile boolean protectionInterrupted;
    private volatile java.util.Set<String> protectedApps=Collections.emptySet();
    private volatile int port;private volatile RouterConfig config;private volatile Map<String,Integer> endpoints=Collections.emptyMap();private volatile String logTail="";
    private volatile long revision;
    private volatile long verifiedAt=-1; private volatile boolean checking, attempted; private long probeSerial,nextAutoCheck; private volatile long startedAt=-1; private int autoAttempts;
    private volatile String generation="", stage="Offline";private static volatile String lastFailure="";
    private Thread routerThread, drainThread;private static final Object DATA_LOCK=new Object();
    private volatile Map<String,String> consoleStats=Collections.emptyMap();private volatile long statsAt=-1;
    static boolean canApply(RouterConfig next){GuardService s=active;return s==null||!s.stopping&&StartupProfile.compatible(s.config,next);}
    static Bundle snapshot(){
        GuardService s=active; Bundle b=new Bundle();
        boolean vpn=s!=null&&!s.stopping&&s.draining&&s.tun!=null&&VpnService.prepare(s)==null;
        boolean always=s!=null&&s.isAlwaysOn(), lockdown=s!=null&&s.isLockdownEnabled();
        RouterConfig cfg=s==null?null:s.config;boolean guard=cfg!=null&&cfg.protection(vpn,always,lockdown);boolean strict=vpn&&always&&lockdown;
        boolean wanted=s!=null&&s.requested, failed=s!=null?s.failed:!lastFailure.isEmpty();
        java.lang.Process process=s==null?null:s.child;
        boolean ready=guard&&wanted&&s.proxyReady&&process!=null&&process.isAlive();
        b.putStringArrayList("protectedApps",new java.util.ArrayList<>(s==null?Collections.emptySet():s.protectedApps));b.putBoolean("guard",guard);b.putBoolean("strictGuard",strict);b.putInt("protocol",2);b.putString("mode",cfg==null?"strict":cfg.get("mode"));b.putBoolean("requireAlways",cfg==null||cfg.requireAlways());b.putBoolean("requireLockdown",cfg==null||cfg.requireLockdown());b.putBoolean("outproxy",cfg!=null&&cfg.exit());b.putBoolean("persistentDestination",cfg!=null&&cfg.on("httpproxy.persistent"));b.putBoolean("browserReady",ready&&vpn&&cfg!=null&&!cfg.routerOnly()&&cfg.on("httpproxy.enabled")&&s.protectedApps.contains("org.veil.browser"));if(ready){Bundle ep=new Bundle();for(Map.Entry<String,Integer> e:s.endpoints.entrySet())ep.putInt(e.getKey(),e.getValue());b.putBundle("endpoints",ep);}b.putBoolean("routerReady",ready);b.putBoolean("ready",false);b.putBoolean("vpn",vpn);b.putBoolean("always",always);b.putBoolean("lockdown",lockdown);b.putBoolean("requested",wanted);b.putBoolean("failed",failed);b.putInt("port",ready?s.port:0);b.putInt("exitPort",ready?s.endpoints.getOrDefault("exit",0):0);
        long now=SystemClock.elapsedRealtime();String reach=s==null?"offline":Reachability.state(ready,s.checking,s.attempted,s.verifiedAt,now);
        b.putString("reachability",reach);b.putBoolean("autoCheck",s!=null&&s.port>0&&s.getSharedPreferences("router",MODE_PRIVATE).getBoolean("autoCheck",true));b.putBoolean("checking",s!=null&&s.checking);b.putLong("elapsed",s==null||s.startedAt<0?0:Math.max(0,now-s.startedAt));b.putLong("verifiedAge",s==null||s.verifiedAt<0?-1:Math.max(0,now-s.verifiedAt));b.putInt("attempts",s==null?0:s.autoAttempts);
        if(ready&&s.statsAt>=0&&now-s.statsAt<15000){Bundle stats=new Bundle();for(Map.Entry<String,String> entry:s.consoleStats.entrySet())stats.putString(entry.getKey(),entry.getValue());b.putBundle("consoleStats",stats);}
        b.putString("generation",ready?s.generation:"");b.putString("stage",s==null?(lastFailure.isEmpty()?"Router off. Start Umbra to set up protection.":lastFailure):wanted&&!guard?"Android VPN state does not match the selected protection profile.":s.stage);return b;
    }
    private synchronized void request(boolean on){logTail="";consoleStats=Collections.emptyMap();statsAt=-1;probeSerial++;checking=false;attempted=false;verifiedAt=-1;autoAttempts=0;nextAutoCheck=0;proxyReady=false;requested=on;startedAt=on?SystemClock.elapsedRealtime():-1;failed=false;revision++;stage=on?"Starting embedded router":"Router off; VPN isolation may remain active";getSharedPreferences("router",MODE_PRIVATE).edit().putBoolean("requested",on).apply();java.lang.Process p=child;if(p!=null)p.destroy();}
    @Override public int onStartCommand(Intent intent,int flags,int id){
        String action=intent==null?null:intent.getAction();
        if(routerThread!=null){if("start-router".equals(action)){try{if(StartupProfile.compatible(config,ConfigStore.loadLaunch(this)))request(true);else stage="Disconnect before changing the startup profile.";}catch(IllegalArgumentException e){stage="Invalid startup configuration; disconnect and review settings.";}}else if("stop-router".equals(action))request(false);return START_STICKY;}
        active=this; lastFailure="";stopping=false;requested=getSharedPreferences("router",MODE_PRIVATE).getBoolean("requested",false);if(requested)startedAt=SystemClock.elapsedRealtime();if(!requested)stage="Router off; VPN isolation may remain active";if("start-router".equals(action))request(true);else if("stop-router".equals(action))request(false);
        NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("guard","Network guard",NotificationManager.IMPORTANCE_LOW));
        PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,GuardActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        startForeground(1,new Notification.Builder(this,"guard").setContentTitle("Umbra").setContentText("I2P router service").setSmallIcon(android.R.drawable.ic_lock_lock).setContentIntent(open).setOngoing(true).build());
        try{
            config=ConfigStore.loadLaunch(this);if(config.routerOnly()&&(isAlwaysOn()||isLockdownEnabled()))throw new IOException("Disable Android VPN settings first");
            if(!config.routerOnly()){Builder builder=new Builder().setSession("Umbra isolation").addAddress("10.231.0.1",32).addAddress("fd42:231::1",128).addRoute("0.0.0.0",0).addRoute("::",0).addDnsServer("10.231.0.2").setBlocking(true);java.util.Set<String> selected=new java.util.LinkedHashSet<>(config.apps());if(config.on("httpproxy.enabled"))selected.add("org.veil.browser");if(selected.isEmpty())throw new IOException("No protected clients selected");for(String pkg:selected){if((pkg.equals("org.veil.browser")||pkg.equals("org.hush.messenger")||pkg.equals("org.shadowboard.app"))&&getPackageManager().checkSignatures(getPackageName(),pkg)!=android.content.pm.PackageManager.SIGNATURE_MATCH)throw new IOException("Suite client missing or untrusted");builder.addAllowedApplication(pkg);}tun=builder.establish();protectedApps=Collections.unmodifiableSet(selected);
            if(tun==null)throw new IOException("VPN not established");
            drainThread=new Thread(()->{draining=true;try(FileInputStream in=new FileInputStream(tun.getFileDescriptor())){byte[] buffer=new byte[65535];while(!stopping&&in.read(buffer)>=0){} }catch(Exception ignored){}finally{draining=false;proxyReady=false;stopSelf();}},"guard-drain");drainThread.start();}
            routerThread=new Thread(()->{long handled=-1;while(!stopping){long ticket=revision;if(requested&&ticket!=handled&&protectionSatisfied()){handled=ticket;protectionInterrupted=false;synchronized(DATA_LOCK){if(!stopping)runRouter(ticket);}if(protectionInterrupted)handled=-1;}else try{Thread.sleep(250);}catch(InterruptedException e){break;}}},"router");routerThread.start();
        }catch(Exception e){stage="Guard initialization failed: "+e.getClass().getSimpleName();failed=true;lastFailure=stage+". Check configured apps and Android VPN settings.";stopSelf();}
        return START_STICKY;
    }
    static synchronized Bundle disconnect(Context context){
        GuardService s=active;Bundle result=new Bundle();
        if(s!=null&&!s.stopping){
            s.request(false);boolean manual=VpnDisconnectPolicy.requiresSettings(true,s.isAlwaysOn(),s.isLockdownEnabled());
            result.putBoolean("accepted",true);result.putBoolean("settingsRequired",manual);
            if(!manual)new Handler(Looper.getMainLooper()).post(()->{if(active==s&&!s.requested&&!s.isAlwaysOn()&&!s.isLockdownEnabled())s.stopSelf();});
        }else{lastFailure="";result.putBoolean("accepted",context.getSharedPreferences("router",MODE_PRIVATE).edit().putBoolean("requested",false).commit());result.putBoolean("settingsRequired",VpnDisconnectPolicy.requiresSettings(false,false,false));}
        return result;
    }
    static String diagnostics(){GuardService s=active;return s==null?"":s.logTail;}
    static boolean checkConnection(){GuardService s=active;return s!=null&&s.beginCheck();}
    private synchronized boolean beginCheck(){
        if(!snapshot().getBoolean("routerReady")||port==0||checking)return false;
        final long ticket=revision,serial=++probeSerial;final int targetPort=port;checking=true;attempted=true;
        new Thread(()->{boolean ok=Reachability.probe(targetPort);synchronized(this){if(revision!=ticket||probeSerial!=serial||stopping)return;checking=false;if(ok&&snapshot().getBoolean("routerReady"))verifiedAt=SystemClock.elapsedRealtime();nextAutoCheck=SystemClock.elapsedRealtime()+30000;}},"reachability").start();return true;
    }
    private synchronized void autoCheck(){long now=SystemClock.elapsedRealtime();if(Reachability.shouldAutoCheck(getSharedPreferences("router",MODE_PRIVATE).getBoolean("autoCheck",true),checking,verifiedAt,autoAttempts,nextAutoCheck,now)&&beginCheck()){autoAttempts++;nextAutoCheck=now+30000;}}
    static synchronized boolean rotate(){GuardService s=active;if(s==null||!snapshot().getBoolean("browserReady")||s.config.on("httpproxy.persistent"))return false;s.request(true);s.stage="Rotating browsing destination";return true;}
    private boolean protectionSatisfied(){RouterConfig c=config;return !stopping&&c!=null&&c.protection(draining&&tun!=null&&VpnService.prepare(this)==null,isAlwaysOn(),isLockdownEnabled());}
    private void runRouter(long ticket){
        try{
            stage="Starting embedded router";
            File data=new File(getFilesDir(),"i2pd");if(!data.isDirectory()&&!data.mkdirs())throw new IOException();
            copyAssets("certificates",new File(data,"certificates"));
            File tunnels=new File(data,"tunnels.d");if(!tunnels.isDirectory()&&!tunnels.mkdirs())throw new IOException();
            File empty=new File(data,"tunnels.conf");
            int consolePort;Map<String,Integer> assigned;try(PortPlan plan=new PortPlan(config)){assigned=new java.util.LinkedHashMap<>(plan.ports);consolePort=plan.console;}
            port=assigned.getOrDefault("httpproxy",0);endpoints=Collections.unmodifiableMap(assigned);logTail="";
            byte[] secret=new byte[32];new SecureRandom().nextBytes(secret);String consolePassword=Base64.getUrlEncoder().withoutPadding().encodeToString(secret);
            generation=UUID.randomUUID().toString();File conf=new File(data,"router.conf");
            String cfg=config.config(assigned,consolePort,consolePassword);try(FileOutputStream f=new FileOutputStream(empty)){f.write(config.tunnels(assigned).getBytes(StandardCharsets.UTF_8));}
            File book=new File(data,"addressbook");if(!config.get("localMappings").isEmpty()||new File(book,"veil-managed.csv").exists()){if(!book.isDirectory()&&!book.mkdirs())throw new IOException("Address book directory");AddressMappings.apply(book,config.get("localMappings"));}
            try(FileOutputStream f=new FileOutputStream(conf)){f.write(cfg.getBytes(StandardCharsets.UTF_8));}
            File exe=new File(getApplicationInfo().nativeLibraryDir,"librouter_i2pd.so");
            synchronized(this){if(stopping||!requested||revision!=ticket)return;if(!protectionSatisfied()){protectionInterrupted=true;return;}child=new ProcessBuilder(exe.getAbsolutePath(),"--datadir="+data,"--conf="+conf,"--tunconf="+empty,"--tunnelsdir="+tunnels,"--certsdir="+new File(data,"certificates")).directory(data).redirectErrorStream(true).start();java.lang.Process launched=child;new Thread(()->readLogs(launched,ticket),"router-log").start();}
            stage="Waiting for local I2P services";long end=SystemClock.elapsedRealtime()+60000;
            while(!stopping&&requested&&revision==ticket&&protectionSatisfied()&&child.isAlive()&&SystemClock.elapsedRealtime()<end){try{for(Map.Entry<String,Integer> e:assigned.entrySet()){if(e.getKey().equals("sam.udp"))continue;try(Socket socket=new Socket()){socket.connect(new InetSocketAddress("127.0.0.1",e.getValue()),400);}}try(Socket console=new Socket()){console.connect(new InetSocketAddress("127.0.0.1",consolePort),400);}synchronized(this){if(stopping||!requested||revision!=ticket)break;proxyReady=true;stage="Local services available; tunnels may still be building";}break;}catch(IOException e){Thread.sleep(400);}}
            if(!proxyReady)throw new IOException();long nextStats=0;while(!stopping&&requested&&revision==ticket&&protectionSatisfied()&&!child.waitFor(500,TimeUnit.MILLISECONDS)){if(port>0)autoCheck();long now=SystemClock.elapsedRealtime();if(now>=nextStats&&snapshot().getBoolean("routerReady")){nextStats=now+5000;Map<String,String> fresh=ConsoleStats.fetch(consolePort,consolePassword);synchronized(this){if(revision==ticket&&!stopping&&requested&&!fresh.isEmpty()){consoleStats=fresh;statsAt=SystemClock.elapsedRealtime();}}}}
        }catch(Exception e){stage="Router startup failed: "+e.getClass().getSimpleName();}finally{if(!stopping&&requested&&revision==ticket&&!protectionSatisfied())protectionInterrupted=true;terminateRouter();synchronized(this){consoleStats=Collections.emptyMap();statsAt=-1;proxyReady=false;probeSerial++;checking=false;attempted=false;verifiedAt=-1;autoAttempts=0;nextAutoCheck=0;child=null;if(revision==ticket&&requested&&!stopping&&protectionInterrupted){failed=false;stage="Waiting for required Android protection";}else if(revision==ticket&&requested&&!stopping){failed=true;stage=stage.startsWith("Router startup failed")?stage+". Check ports and configuration.":"Router stopped unexpectedly. Tap Retry.";}else if(!requested)stage="Router off; VPN isolation may remain active";}}
    }
    private void readLogs(java.lang.Process p,long ticket){try(InputStream in=p.getInputStream()){byte[] buf=new byte[1024];int n;while((n=in.read(buf))!=-1){if(revision!=ticket||stopping)continue;if(!config.get("loglevel").equals("error")){String chunk=new String(buf,0,n,StandardCharsets.UTF_8);String next=logTail+chunk;logTail=next.substring(Math.max(0,next.length()-8192));}}}catch(IOException ignored){}}
    private void copyAssets(String name,File dest)throws IOException{String[] items=getAssets().list(name);if(items!=null&&items.length>0){if(!dest.isDirectory()&&!dest.mkdirs())throw new IOException();for(String item:items)copyAssets(name+"/"+item,new File(dest,item));}else try(InputStream in=getAssets().open(name);FileOutputStream out=new FileOutputStream(dest)){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}}
    private void terminateRouter(){java.lang.Process p=child;if(p!=null&&p.isAlive()){p.destroy();try{if(!p.waitFor(2,TimeUnit.SECONDS)){p.destroyForcibly();p.waitFor(500,TimeUnit.MILLISECONDS);}}catch(InterruptedException e){p.destroyForcibly();Thread.currentThread().interrupt();}}}
    @Override public void onRevoke(){stopSelf();}
    @Override public void onDestroy(){stopping=true;proxyReady=false;draining=false;if(routerThread!=null)routerThread.interrupt();try{if(tun!=null)tun.close();}catch(IOException ignored){}terminateRouter();if(active==this)active=null;stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}
