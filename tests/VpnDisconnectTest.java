import org.veil.router.VpnDisconnectPolicy;

public final class VpnDisconnectTest {
    public static void main(String[] args){
        int count=0;
        for(boolean known:new boolean[]{false,true})for(boolean always:new boolean[]{false,true})for(boolean lockdown:new boolean[]{false,true}){
            boolean expected=!(known&&!always&&!lockdown);
            if(VpnDisconnectPolicy.requiresSettings(known,always,lockdown)!=expected)throw new AssertionError();
            count++;
        }
        System.out.println("VPN disconnect policy tests passed: "+count);
    }
}
