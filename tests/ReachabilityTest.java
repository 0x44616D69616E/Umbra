import org.veil.router.Reachability;
public final class ReachabilityTest {
    private static int count;
    private static void check(boolean b){count++;if(!b)throw new AssertionError("Test "+count);}
    public static void main(String[] args){
        String entry="site.i2p="+"A".repeat(516)+"==";
        check(Reachability.validResponse(200,entry));
        check(Reachability.validResponse(200,"# feed\n"+entry+"#date=123\n"));
        check(!Reachability.validResponse(503,entry));
        check(!Reachability.validResponse(200,"<html>Proxy error</html>"));
        check(!Reachability.validResponse(200,"site.i2p=short"));
        check(Reachability.state(false,true,true,1,2).equals("offline"));
        check(Reachability.state(true,true,true,-1,2).equals("checking"));
        check(Reachability.state(true,false,false,-1,2).equals("unverified"));
        check(Reachability.state(true,false,true,-1,2).equals("unconfirmed"));
        check(Reachability.state(true,false,true,1,2).equals("verified"));
        check(Reachability.state(true,false,true,1,Reachability.FRESH_MS+1).equals("unverified"));
        check(Reachability.state(true,false,true,5,2).equals("unverified"));
        check(Reachability.shouldAutoCheck(true,false,-1,0,0,0));
        check(!Reachability.shouldAutoCheck(false,false,-1,0,0,0));
        check(!Reachability.shouldAutoCheck(true,true,-1,0,0,0));
        check(!Reachability.shouldAutoCheck(true,false,1,0,0,2));
        check(Reachability.shouldAutoCheck(true,false,-1,3,0,0));
        check(Reachability.state(true,true,true,1,2).equals("verified"));
        check(Reachability.shouldAutoCheck(true,false,1,3,0,240001));
        check(!Reachability.shouldAutoCheck(true,false,1,3,0,240000));
        check(Reachability.state(true,true,true,1,300001).equals("checking"));
        check(!Reachability.shouldAutoCheck(true,false,-1,1,60000,59999));
        check(Reachability.shouldAutoCheck(true,false,-1,1,60000,60000));
        System.out.println("Reachability tests passed: "+count);
    }
}
