package org.veil.router;
public final class ClientPolicyTest {
 public static void main(String[] args){int n=0;for(String pkg:new String[]{"org.veil.browser","org.hush.messenger","org.shadowboard.app","org.veil.router","org.evil","",null})for(String op:new String[]{"status","rotate","check","disconnect","unknown","",null}){boolean expect=pkg!=null&&op!=null&&((pkg.equals("org.veil.browser")&&(op.equals("status")||op.equals("rotate")||op.equals("check")||op.equals("disconnect")))||((pkg.equals("org.hush.messenger")||pkg.equals("org.shadowboard.app"))&&op.equals("status")));if(ClientPolicy.allowed(pkg,op)!=expect)throw new AssertionError(pkg+" "+op);n++;}System.out.println(n+" caller/operation policy cases passed");}
}
