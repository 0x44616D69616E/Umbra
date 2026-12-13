package org.veil.router;
/** Pure operation policy; OS caller identity must be verified before use. */
final class ClientPolicy {
 static boolean allowed(String pkg,String method){
  if(pkg==null||method==null)return false;
  if(pkg.equals("org.veil.browser"))return method.equals("status")||method.equals("rotate")||method.equals("check")||method.equals("disconnect");
  return (pkg.equals("org.hush.messenger")||pkg.equals("org.shadowboard.app"))&&method.equals("status");
 }
}
