# Security model

Umbra runs i2pd and a packet-drop Android VPN guard. Built-in profiles require Always-on VPN, lockdown and membership of the selected installed suite clients. The guard is not a transparent forwarding VPN: applications must use the configured SAM or HTTP interface. Router transport and reseed traffic uses the underlying network.

- Signature permissions, UID/package ownership, signer allowlisting and operation checks protect the control/status API. They do not authenticate raw local SAM or HTTP proxy sockets. Random loopback ports reduce conflicts, not impersonation.
- Strict mode can block unrelated apps under Android lockdown. Split allows connectivity for excluded apps and lacks lockdown; Router-only has no guard. Neither satisfies the current strict shared-client policy. Do not assume protection during VPN revocation or process failure.
- Outproxies, server tunnels, external listeners, persistent destinations, peer restrictions and transport publication change the trust and exposure boundary. Keep unused interfaces disabled and avoid untrusted bootstrap sources.
- Shared routing pools resources and creates a common router trust boundary; standalone clients have separate router state but lack Umbra's guard.

No independent audit or comprehensive device leak test has been completed. See [startup profiles](STARTUP_PROFILES.md) and [recommended settings](../README.md#recommended-security-settings-and-controls).
