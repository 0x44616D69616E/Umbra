package org.veil.router;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

public final class Reachability {
    public static final long FRESH_MS=300000;
    private static final String PROJECT="http://udhdrtrcetjm5sxzskjyr5ztpeszydbh4dpl3pl4utgqqw2v4jna.b32.i2p/hosts.txt";
    private static final Pattern ENTRY=Pattern.compile("(?m)^[a-zA-Z0-9.-]+\\.i2p=[A-Za-z0-9~\\-]{500,}={0,2}(?:#.*)?\\r?$");
    public static boolean validResponse(int code,String body){return code==200&&ENTRY.matcher(body).find();}
    public static String state(boolean ready,boolean checking,boolean attempted,long verified,long now){if(!ready)return "offline";if(verified>=0&&now>=verified&&now-verified<FRESH_MS)return "verified";if(checking)return "checking";return attempted&&verified<0?"unconfirmed":"unverified";}
    public static boolean shouldAutoCheck(boolean enabled,boolean checking,long verified,int attempts,long next,long now){return enabled&&!checking&&now>=next&&(verified<0||now<verified||now-verified>=240000);}
    static boolean probe(int port){return probeFeed(port,PROJECT);}
    private static boolean probeFeed(int port,String url){
        HttpURLConnection c=null;
        try{
            if(port<1||port>65535)return false;
            c=(HttpURLConnection)new URL(url).openConnection(new Proxy(Proxy.Type.HTTP,new InetSocketAddress("127.0.0.1",port)));
            c.setInstanceFollowRedirects(false);c.setConnectTimeout(5000);c.setReadTimeout(25000);c.setUseCaches(false);c.setRequestProperty("User-Agent","Mozilla/5.0");c.setRequestProperty("Accept","text/plain");c.setRequestProperty("Connection","close");
            int code=c.getResponseCode();if(code!=200)return false;
            long deadline=System.nanoTime()+30_000_000_000L;
            try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
                byte[] buf=new byte[2048];while(out.size()<32768&&System.nanoTime()<deadline){int n=in.read(buf,0,Math.min(buf.length,32768-out.size()));if(n<0)break;out.write(buf,0,n);if(validResponse(code,out.toString(StandardCharsets.US_ASCII.name())))return true;}
                return validResponse(code,out.toString(StandardCharsets.US_ASCII.name()));
            }
        }catch(IOException|RuntimeException e){return false;}finally{if(c!=null)c.disconnect();}
    }
}
