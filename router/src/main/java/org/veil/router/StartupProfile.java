package org.veil.router;

import java.util.*;

/** Built-in launch policies. Custom settings are never overwritten by a preset. */
enum StartupProfile {
    HUSH("HUSH", "Messaging", "SAM · strict VPN protection for HUSH."),
    SHADOWBOARD("Shadowboard", "Chess", "SAM · strict VPN protection for Shadowboard."),
    VEIL("Veil", "Browsing", "HTTP proxy only · requires Always-on VPN and Android lockdown."),
    ALL("Unified", "Browsing, messaging and chess", "HTTP proxy + SAM · requires Always-on VPN and Android lockdown. Other apps may lose internet access."),
    CUSTOM("Custom", "Saved router settings", "Use your saved advanced configuration exactly as configured.");

    final String title, use, description;
    StartupProfile(String title, String use, String description) { this.title=title; this.use=use; this.description=description; }
    static StartupProfile from(String value) {
        try { return valueOf(value); } catch (IllegalArgumentException | NullPointerException e) { return VEIL; }
    }
    RouterConfig config(RouterConfig custom, Collection<String> installedTrustedApps) {
        if (this == CUSTOM) return Objects.requireNonNull(custom);
        Map<String,String> values = new LinkedHashMap<>(RouterConfig.defaults().values());
        boolean browser = this == VEIL || this == ALL;
        boolean sam = this != VEIL;
        values.put("mode", "strict");
        values.put("always", "true");
        values.put("lockdown", "true");
        values.put("httpproxy.enabled", Boolean.toString(browser));
        values.put("sam.enabled", Boolean.toString(sam));
        // Random loopback ports are discovered by compatible suite clients.
        if (sam) {
            List<String> apps = new ArrayList<>();
            for (String pkg : Arrays.asList("org.hush.messenger", "org.shadowboard.app"))
                if (installedTrustedApps.contains(pkg) && (this == ALL || this == HUSH && pkg.equals("org.hush.messenger") || this == SHADOWBOARD && pkg.equals("org.shadowboard.app"))) apps.add(pkg);
            values.put("apps", String.join(",", apps));
        }
        return new RouterConfig(values);
    }
    static boolean compatible(RouterConfig active, RouterConfig next) {
        return active != null && next != null && active.values().equals(next.values());
    }
    static String summary(RouterConfig c) {
        List<String> interfaces = new ArrayList<>();
        for(String s : RouterConfig.SERVICES) if(c.on(s+".enabled")) interfaces.add(s.equals("httpproxy")?"HTTP proxy":s.toUpperCase(Locale.ROOT));
        String protection = c.strict()?"Strict VPN · Always-on + lockdown required":c.routerOnly()?"Router only · no VPN isolation":"Split VPN · no Android lockdown";
        return protection+"\nInterfaces: "+(interfaces.isEmpty()?"None":String.join(", ", interfaces))+"\nProtected clients: "+(c.routerOnly()?"None":(c.on("httpproxy.enabled")?"Veil ":"")+String.join(", ",c.apps()))+"\nPorts: "+c.get("ports")+(c.exit()?"\nHTTP outproxy enabled":"")+(c.on("socksproxy.outproxy.enabled")?"\nExternal SOCKS upstream enabled":"");
    }
}
