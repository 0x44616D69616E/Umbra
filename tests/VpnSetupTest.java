import org.veil.router.VpnSetupPrompt;

public final class VpnSetupTest {
    private static int count;
    private static void check(boolean value){count++;if(!value)throw new AssertionError("Test "+count);}
    public static void main(String[] args){
        VpnSetupPrompt p=new VpnSetupPrompt();
        check(!p.observe(true,false,false));
        for(boolean always:new boolean[]{false,true})for(boolean lockdown:new boolean[]{false,true}){
            p.arm();
            check(!p.observe(false,false,false));
            check(p.observe(true,always,lockdown)==(!always||!lockdown));
            check(!p.observe(true,false,false));
        }
        p.arm();p.cancel();check(!p.observe(true,false,false));
        p.arm();check(p.observe(true,false,true));
        p.arm();check(!p.observe(true,true,true));
        System.out.println("VPN setup prompt tests passed: "+count);
    }
}
