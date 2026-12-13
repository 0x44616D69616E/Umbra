package org.veil.router;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;

public final class ConsoleStats {
    private static final String[][] FIELDS={{"Routers","routers"},{"Floodfills","floodfills"},{"LeaseSets","leasesets"},{"Client Tunnels","clientTunnels"},{"Transit Tunnels","transitTunnels"}};
    private static String value(String html,String label,String pattern){
        Matcher m=Pattern.compile("<b>"+Pattern.quote(label)+":</b>\\s*("+pattern+")(?=\\s*(?:&nbsp;|<br\\s*/?>))",Pattern.CASE_INSENSITIVE).matcher(html);
        return m.find()?m.group(1):null;
    }
    public static Map<String,String> parse(String html){
        Map<String,String> data=new LinkedHashMap<>();
        if(html==null||html.length()>262144)return data;
        for(String[] f:FIELDS){String v=value(html,f[0],"[0-9]{1,10}");if(v!=null)data.put(f[1],v);}
        String uptime=value(html,"Uptime","(?:[0-9]{1,10} (?:days?|hours?|minutes?), ){0,3}[0-9]{1,10} seconds?");if(uptime!=null)data.put("uptime",uptime);
        String rate=value(html,"Tunnel creation success rate","[0-9]{1,3}(?:\\.[0-9]{1,3})?%");if(rate!=null)data.put("success",rate);
        for(String[] f:new String[][]{{"Received","received"},{"Sent","sent"}}){String v=value(html,f[0],"[0-9. ]{1,30}(?:Bytes|B|KiB|MiB|GiB|TiB|KB|MB|GB) \\([0-9.]{1,16} KiB/s\\)");if(v!=null)data.put(f[1],v);}
        String status=value(html,"Network status","(?:OK|Firewalled|Unknown|Proxy|Mesh|Stan)(?: \\(Testing\\))?(?: - (?:Clock skew|Offline|Symmetric NAT|Full cone NAT|No Descriptors))?");if(status!=null)data.put("routerStatus",status);
        return data.containsKey("routers")&&data.containsKey("clientTunnels")?Collections.unmodifiableMap(data):Collections.emptyMap();
    }
    static Map<String,String> fetch(int port,String password){
        HttpURLConnection c=null;
        try{
            if(port<1||port>65535||password==null||password.length()<32)return Collections.emptyMap();
            c=(HttpURLConnection)new URL("http://127.0.0.1:"+port+"/").openConnection(Proxy.NO_PROXY);
            c.setInstanceFollowRedirects(false);c.setConnectTimeout(1200);c.setReadTimeout(1500);c.setUseCaches(false);c.setRequestProperty("Authorization","Basic "+Base64.getEncoder().encodeToString(("veil:"+password).getBytes(StandardCharsets.US_ASCII)));c.setRequestProperty("Connection","close");
            if(c.getResponseCode()!=200)return Collections.emptyMap();
            try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
                long end=System.nanoTime()+3_000_000_000L;byte[] buf=new byte[4096];int n;
                while((n=in.read(buf))!=-1){if(out.size()+n>262144||System.nanoTime()>end)return Collections.emptyMap();out.write(buf,0,n);}
                return parse(out.toString(StandardCharsets.UTF_8.name()));
            }
        }catch(IOException|RuntimeException e){return Collections.emptyMap();}finally{if(c!=null)c.disconnect();}
    }
}
