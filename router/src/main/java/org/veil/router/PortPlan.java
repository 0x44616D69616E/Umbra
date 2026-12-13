package org.veil.router;
import java.io.*;
import java.net.*;
import java.util.*;
final class PortPlan implements AutoCloseable {
    final Map<String,Integer> ports=new LinkedHashMap<>();
    final List<Closeable> reservations=new ArrayList<>();
    final int console;
    PortPlan(RouterConfig cfg)throws IOException{try{InetAddress loop=InetAddress.getByName("127.0.0.1");for(TunnelSpec t:TunnelSpec.parse(cfg.get("tunnels"))){if(t.type.equals("client")){ServerSocket sock=new ServerSocket(t.port,1,loop);reservations.add(sock);ports.put("tunnel."+t.name,t.port);}}if(cfg.exit()){ServerSocket exit=new ServerSocket(cfg.configuredPort("exit",4445),1,loop);reservations.add(exit);ports.put("exit",exit.getLocalPort());}for(int i=0;i<RouterConfig.SERVICES.length;i++){String s=RouterConfig.SERVICES[i];if(!cfg.on(s+".enabled"))continue;ServerSocket sock=new ServerSocket(cfg.configuredPort(s,RouterConfig.STANDARD[i]),1,loop);reservations.add(sock);ports.put(s,sock.getLocalPort());}if(cfg.on("sam.enabled")){int p=cfg.get("ports").equals("random")?0:cfg.get("ports").equals("standard")?7655:cfg.num("sam.portudp");DatagramSocket udp=new DatagramSocket(new InetSocketAddress(loop,p));reservations.add(udp);ports.put("sam.udp",udp.getLocalPort());}ServerSocket c=new ServerSocket(0,1,loop);reservations.add(c);console=c.getLocalPort();}catch(IOException|RuntimeException e){close();throw e;}}
    @Override public void close(){for(Closeable c:reservations)try{c.close();}catch(IOException ignored){}reservations.clear();}
}
