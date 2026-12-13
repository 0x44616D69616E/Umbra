package org.veil.router;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

public final class ProbeTest {
    private static final String FEED="sample.i2p="+"A".repeat(516)+"==\n";
    private static int count;
    private static void check(boolean ok){if(!ok)throw new AssertionError("Probe test "+(++count));count++;}
    private static void test(String[] bodies,int[] codes,boolean expected)throws Exception{
        try(ServerSocket server=new ServerSocket(0,5,InetAddress.getByName("127.0.0.1"))){
            server.setSoTimeout(3000);
            ExecutorService worker=Executors.newSingleThreadExecutor();
            try{
                Future<?> replies=worker.submit(()->{for(int i=0;i<bodies.length;i++){try(Socket socket=server.accept()){socket.setSoTimeout(3000);BufferedReader reader=new BufferedReader(new InputStreamReader(socket.getInputStream(),StandardCharsets.US_ASCII));String req=reader.readLine();String host="udhdrtrcetjm5sxzskjyr5ztpeszydbh4dpl3pl4utgqqw2v4jna.b32.i2p";if(req==null||!req.startsWith("GET http://"+host+"/hosts.txt HTTP/"))throw new IOException("Unexpected proxy request");String line;while((line=reader.readLine())!=null&&!line.isEmpty()){}byte[] body=bodies[i].getBytes(StandardCharsets.US_ASCII);String headers="HTTP/1.1 "+codes[i]+" Test\r\nContent-Type: text/plain\r\nContent-Length: "+body.length+"\r\nConnection: close\r\n\r\n";socket.getOutputStream().write(headers.getBytes(StandardCharsets.US_ASCII));socket.getOutputStream().write(body);socket.getOutputStream().flush();}catch(IOException e){throw new UncheckedIOException(e);}}});
                boolean result=Reachability.probe(server.getLocalPort());replies.get(5,TimeUnit.SECONDS);check(result==expected);
            }finally{worker.shutdownNow();}
        }
    }
    public static void main(String[] args)throws Exception{
        test(new String[]{FEED},new int[]{200},true);
        test(new String[]{"<html>Proxy error</html>"},new int[]{200},false);
        test(new String[]{FEED},new int[]{503},false);
        check(!Reachability.probe(0));System.out.println("Loopback proxy tests passed: "+count);
    }
}
