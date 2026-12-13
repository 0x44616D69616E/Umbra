# Router settings

Select a built-in profile to enable the interfaces needed by the desired companion. Custom preserves independently saved settings. Disconnect before editing the active configuration; validate and save changes before reconnecting. See [startup profiles](STARTUP_PROFILES.md).

| Category | Guidance |
|---|---|
| Guard mode | Strict requires Always-on and lockdown. Split disables lockdown; Router-only provides no guard. Only Strict satisfies current shared-client checks. |
| Interfaces and ports | Enable only needed SAM, HTTP, SOCKS, I2CP, or I2PControl interfaces. Random loopback ports reduce conflicts but are not authentication. Fixed ports must be distinct. I2PControl requires a password. |
| Tunnels | Inbound/outbound lengths, quantities and variance affect latency, bandwidth and anonymity tradeoffs. Very short paths weaken separation. Keep defaults unless you understand the network impact. |
| Bandwidth, transit and floodfill | Limits and participation affect network resources and visibility. Floodfill requires transit. |
| Transport | IPv4/IPv6 and NTCP2/SSU2 determine connectivity; at least one address family and transport are required. Publication and NAT options change reachability. |
| Peer restrictions and reseed | Restricting peers can reduce diversity. Use verified signed reseed sources; bootstrap proxies add their own trust boundary. |
| Address book | Subscriptions and local aliases affect name resolution. Use trusted sources and verify destinations independently. |
| Outproxy and custom tunnels | Disabled unless explicitly needed. Exit operators may observe destinations or unencrypted content. Server tunnels expose a local service and require Router-only mode. |
| Logging | Prefer minimal logs; diagnostics may contain identifying network details. |

The dashboard displays assigned endpoints and status. A TCP listener or reachability result alone does not establish anonymity, socket ownership or leak-free operation. See [security model](SECURITY.md).
