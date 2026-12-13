package org.veil.router;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

public final class ConsoleStatsTest {
    private static int count;
    private static final String BODY="<b>Uptime:</b> 2 minutes, 3 seconds<br>\r\n<b>Network status:</b> Firewalled (Testing)<br>\r\n<b>Tunnel creation success rate:</b> 83%<br>\r\n<b>Received:</b> 12.34 MiB (2.50 KiB/s)<br>\r\n<b>Sent:</b> 3.10 MiB (1.10 KiB/s)<br>\r\n<b>Router Ident:</b> private-value<br><b>Data path:</b> private-path<br><b>Routers:</b> 1000&nbsp;&nbsp;&nbsp;<b>Floodfills:</b> 50&nbsp;&nbsp;&nbsp;<b>LeaseSets:</b> 3<br>\r\n<b>Client Tunnels:</b> 7&nbsp;&nbsp;&nbsp;<b>Transit Tunnels:</b> 0<br>";
    private static void check(boolean ok){count++;if(!ok)throw new AssertionError("Console test "+count);}
    private static void request(int code,boolean expected)throws Exception{
        String secret="a".repeat(43);
        try(ServerSocket server=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"))){
            server.setSoTimeout(3000);ExecutorService worker=Executors.newSingleThreadExecutor();
            try{
                Future<?> f=worker.submit(()->{try(Socket socket=server.accept()){
                    socket.setSoTimeout(3000);BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream(),StandardCharsets.US_ASCII));if(!"GET / HTTP/1.1".equals(in.readLine()))throw new IOException("Unexpected path");String line;boolean authorized=false;while((line=in.readLine())!=null&&!line.isEmpty()){if(line.equalsIgnoreCase("Authorization: Basic "+Base64.getEncoder().encodeToString(("veil:"+secret).getBytes(StandardCharsets.US_ASCII))))authorized=true;}if(!authorized)throw new IOException("Missing auth");byte[] body=BODY.getBytes(StandardCharsets.UTF_8);String headers="HTTP/1.1 "+code+" Test\r\nContent-Length: "+body.length+"\r\nConnection: close\r\nLocation: http://example.invalid/\r\n\r\n";socket.getOutputStream().write(headers.getBytes(StandardCharsets.US_ASCII));socket.getOutputStream().write(body);
                }catch(IOException e){throw new UncheckedIOException(e);}});
                check(!ConsoleStats.fetch(server.getLocalPort(),secret).isEmpty()==expected);f.get(5,TimeUnit.SECONDS);
            }finally{worker.shutdownNow();}
        }
    }
    public static void main(String[] args)throws Exception{
        Map<String,String> stats=ConsoleStats.parse(BODY);check(stats.size()==10);check("1000".equals(stats.get("routers")));check("7".equals(stats.get("clientTunnels")));check("2 minutes, 3 seconds".equals(stats.get("uptime")));check("12.34 MiB (2.50 KiB/s)".equals(stats.get("received")));check("Firewalled (Testing)".equals(stats.get("routerStatus")));check(!stats.toString().contains("private-"));check(ConsoleStats.parse("<html>error</html>").isEmpty());check(ConsoleStats.parse(BODY.replace("1000","<script>bad</script>")).isEmpty());check(ConsoleStats.parse("x".repeat(262145)).isEmpty());check(ConsoleStats.fetch(0,"a".repeat(43)).isEmpty());request(200,true);request(401,false);request(302,false);System.out.println("Console statistics tests passed: "+count);
    }
}
