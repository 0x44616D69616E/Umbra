# Startup profiles — v0.2.5

**Secure by default. Configurable by choice.**

| Profile | Interfaces | Strict guard | Protected clients |
|---|---|---|---|
| HUSH | SAM | Required | HUSH |
| Shadowboard | SAM | Required | Shadowboard |
| Veil | HTTP | Required | Veil |
| Unified | SAM + HTTP | Required | Veil and installed trusted messaging/chess clients |
| Custom | Explicit saved selection | User choice | Configured clients |

Every built-in profile uses random loopback ports, no outproxy, Android Always-on VPN and lockdown. SAM-only profiles no longer require Veil or an HTTP listener. Protected app membership is exposed by signature-authorized status IPC, not inferred from a running VPN. Raw local sockets are not authenticated. Custom reduced protection requires explicit confirmation; current shared companion clients still require strict VPN and their own protected membership. Standalone/externally configured modes retain separate trade-off disclosures.

Old launch snapshots are rejected until a fresh profile is selected. Custom settings are not overwritten. Disconnect and disable Android VPN lockdown/Always-on when Android requires it before switching an active profile. Strict allowlisting may block unrelated apps, including Termux. The VPN drops direct client packets; it is not a transparent I2P forwarder. Router UID remains separate.

## Validation

Independent device-level verification remains outstanding. Review the security model and limitations before relying on these controls.
