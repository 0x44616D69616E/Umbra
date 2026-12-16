<div align="center">
  <img src="router/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="112" alt="Umbra icon" />
  <h1>Umbra</h1>
  <p><strong>I2P routing and Android network isolation</strong></p>
  <p><em>Secure by default. Configurable by choice.</em></p>
  <p><a href="https://github.com/0x44616D69616E/i2p-android">i2p-android</a> · <a href="https://github.com/0x44616D69616E/Umbra/releases">Releases</a> · <a href="RELEASE_NOTES.md">Release notes</a></p>
  <p><a href="#getting-started">Getting started</a> · <a href="#recommended-security-settings-and-controls">Security settings</a> · <a href="#faq">FAQ</a> · <a href="#build-from-source">Build from source</a></p>
  <h2>Download</h2>
  <p><a href="https://github.com/0x44616D69616E/Umbra/releases/download/v0.2.5/Umbra-v0.2.5.apk"><strong>Download Umbra v0.2.5 APK</strong></a></p>
  <p>Android 10+ · v0.2.5 · Independent application</p>
</div>

## Overview

Umbra provides shared i2pd infrastructure for the suite, with configurable router settings and a dedicated Android VPN guard. Select a profile before connecting; interfaces are enabled according to the selected applications.

| Profile | SAM | HTTP | VPN guard |
|---|---|---|---|
| Hush | Yes | No | Strict |
| Shadowboard | Yes | No | Strict |
| Veil | No | Yes | Strict |
| Unified | Yes | Yes | Strict |
| Custom | Configurable | Configurable | Explicit choice |

Built-in profiles require Android Always-on VPN and lockdown, use randomized loopback ports, and disable outproxy access. Only installed, matching-signature clients selected for the profile are included in its VPN allowlist. Custom settings are preserved; reduced protection requires explicit confirmation and does not satisfy the current companion apps’ strict shared-mode requirements.

## Getting started

1. Install Umbra and the desired companion app from their official releases.
2. Open Umbra, tap Connect, and select the appropriate profile.
3. Complete Android's VPN consent, Always-on and lockdown configuration when prompted.
4. Wait for the router and required interface to become ready, then open the companion app.

Disconnect before changing the active profile. After upgrading, select a fresh profile. Strict lockdown can also block unrelated apps, including Termux. Umbra's guard drops direct client packets; it is not a transparent, general-purpose I2P VPN. Router transport and reseed connections use underlying network connectivity.

See [startup profiles](docs/STARTUP_PROFILES.md), [router settings](docs/ROUTER_SETTINGS.md) and [security notes](docs/SECURITY.md).

## Recommended security settings and controls

| Control | Recommended | Effect and tradeoff |
|---|---|---|
| Startup profile | Match the companion; Unified for multiple apps | Limits exposed interfaces and protected clients; Unified increases the shared surface. |
| VPN guard | Strict; Always-on and lockdown enabled | Drops protected apps' direct packets. Android lockdown can interrupt unrelated apps. |
| SAM / HTTP | Enable only the required interface | SAM serves messaging/chess; HTTP serves Veil. Local sockets are not authenticated. |
| Port allocation | Random loopback | Reduces accidental conflicts; does not authenticate a listener. |
| Extra interfaces, exit and server tunnels | Off unless needed | Extra listeners expand local attack surface; exits add third-party trust; server tunnels expose services. |
| Tunnel lengths and quantities | Keep profile defaults initially | More hops may cost latency; more tunnels cost bandwidth and memory. Short hops may reduce privacy. Neither guarantees anonymity. |
| Transport publication, floodfill, transit and reseed | Keep defaults; use signed reseeds | Changes affect reachability, resource use and network visibility. Avoid untrusted bootstrap sources. |
| Diagnostics | Minimal logs | More verbose logs can expose network details. Inspect exports before sharing. |

Custom retains saved advanced settings. Disconnect before changing configuration; validate and save drafts before reconnecting. Split allows ordinary connectivity for excluded apps without lockdown; Router-only provides no VPN guard. Neither meets the strict shared-client requirement. Bandwidth limits, IPv4/IPv6, address book, aliases, peer restrictions and optional tunnel definitions are described in the [router settings reference](docs/ROUTER_SETTINGS.md).

## FAQ

**Why is SAM enabled without HTTP in some profiles?** Hush and Shadowboard use SAM, not an HTTP proxy. Their built-in profiles still require strict VPN protection.

**Why is my ordinary internet unavailable?** Android lockdown can block unrelated apps. Disconnect and adjust Android VPN settings deliberately when returning to normal connectivity. This removes the corresponding protection; never assume the guard is still active.

**Does Umbra route all my Android traffic through I2P?** No. The VPN guard drops direct client packets; apps must use the appropriate I2P interface. Router transports and reseed connections use the underlying network.

**Why won't my companion connect?** Check the profile, protected membership, matching APK certificate, required interface and router readiness. A listening socket alone is not evidence of a working I2P route.

**Does randomizing a port or increasing hops make me anonymous?** No. Local socket impersonation, traffic correlation, compromised devices and peer observation remain relevant risks.

## Security and trust boundaries

The suite uses signature-protected status/control IPC with package, UID, signer and operation checks. This does not authenticate raw loopback SAM or HTTP proxy sockets. A malicious local app may interfere with these sockets. Shared routing pools resources and policies; embedded routing uses a separate router state where supported, without the shared VPN guard. Neither mode guarantees anonymity. Screenshots are enabled by default.

**Validation status:** This release has not undergone an independent security audit. Live network isolation and full device interoperability have not been independently verified. Do not rely on unvalidated protections for high-risk activity. No runtime post-quantum channel is implemented.

## Verify official APKs

Official APK file SHA-256:

`d68d4a38c91e00a1f3b066d60437b39cfe6db695c0c1eabe23614da658d3b580`

Official APK signing certificate SHA-256:

`8895bcfc9c9883ecd7d36e8b02543a87333940527baf5c3a8fee882316c80847`

Use `apksigner verify --print-certs` on the downloaded APK and compare the certificate SHA-256 digest with a separately trusted fingerprint. This is the certificate digest, not the APK file hash. Self-built APKs use your own signing certificate.

## Build from source

See [build documentation](docs/BUILD.md). Use a single persistent suite signing certificate for all four applications. Existing suite installations signed with that certificate can be updated without uninstalling; differently signed legacy installs require a one-time migration. Back up wanted data, and disable old VPN lockdown before uninstalling an old router. Never regenerate an existing key or publish its private material.

Install Termux from a maintained distribution, run `termux-setup-storage` once and grant access. Use an unrestricted connection for dependency downloads (Umbra lockdown may block Termux). The command clones the exact release tag into a new directory, initializes a signing identity only if both key files are absent, and builds a signed APK. Self-built APKs use your own certificate, not the official release certificate; use the same local key for all four apps. A self-built APK cannot update an official APK signed with a different key.

```bash
bash -ec '
pkg install -y git openjdk-21 coreutils
test -w /sdcard/Download || { echo "Run termux-setup-storage and grant access first."; exit 1; }
W=$(mktemp -d "$HOME/i2p-build.XXXXXXXX")
D="$HOME/.local/share/i2p-suite/signing"
if [ ! -e "$D/suite.p12" ] && [ ! -e "$D/certificate.sha256" ]; then
    git clone --branch v0.2.5 --single-branch --depth 1 https://github.com/0x44616D69616E/Umbra.git "$W/signing"
    printf "%s  %s\n" "aa72f82df6639051f82709ee6a3781075850e74ad1eed5f5770fae6d14842722" "$W/signing/scripts/init-signing.sh" | sha256sum -c -
    bash "$W/signing/scripts/init-signing.sh"
fi
test -s "$D/suite.p12" && test -s "$D/certificate.sha256" || { echo "Incomplete signing identity; recover it before building."; exit 1; }
unset SUITE_KEY_PASSWORD
git clone --branch v0.2.5 --single-branch --depth 1 https://github.com/0x44616D69616E/Umbra.git "$W/Umbra"
cd "$W/Umbra"
bash build-install-termux.sh
'
```

Expected APK: `/sdcard/Download/Umbra-v0.2.5.apk`. Verify its signing certificate against the independently trusted suite fingerprint. See [build documentation](docs/BUILD.md) for signing and migration guidance.

## Part of i2p-android

[Hush](https://github.com/0x44616D69616E/Hush) · [Veil](https://github.com/0x44616D69616E/Veil) · [Shadowboard](https://github.com/0x44616D69616E/Shadowboard) · [i2p-android](https://github.com/0x44616D69616E/i2p-android)

[Third-party components and notices](THIRD_PARTY.md)
