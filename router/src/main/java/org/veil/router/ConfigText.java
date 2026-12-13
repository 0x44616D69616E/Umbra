package org.veil.router;
import java.util.*;
final class ConfigText {
    static String export(RouterConfig config){StringBuilder b=new StringBuilder();for(Map.Entry<String,String> e:config.values().entrySet())if(!e.getKey().equals("i2pcontrol.password"))b.append(e.getKey()).append('=').append(e.getValue()).append('\n');return b.toString();}
    static RouterConfig parse(String text,String password){if(text.length()>65536)throw new IllegalArgumentException("Configuration too large");Map<String,String> m=new LinkedHashMap<>();for(String line:text.split("\\R")){if(line.trim().isEmpty())continue;int n=line.indexOf('=');if(n<1)throw new IllegalArgumentException("Invalid configuration line");String key=line.substring(0,n);if(key.equals("i2pcontrol.password")||m.putIfAbsent(key,line.substring(n+1))!=null)throw new IllegalArgumentException("Duplicate or private key: "+key);}m.put("i2pcontrol.password",password);return new RouterConfig(m);}
}
