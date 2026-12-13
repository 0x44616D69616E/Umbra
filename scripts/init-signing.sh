#!/usr/bin/env bash
set -euo pipefail
umask 077
D="$HOME/.local/share/i2p-suite/signing"
mkdir -p "$D"; chmod 700 "$D"
L="$D/.init-lock"
mkdir "$L" || { echo 'Signing initialization already locked. Inspect before removing an abandoned lock.' >&2; exit 1; }
T=''
trap 'if [[ -n "$T" ]]; then rm -rf "$T"; fi; rmdir "$L"; unset PW PW2' EXIT
[[ ! -e "$D/suite.p12" && ! -e "$D/certificate.sha256" ]] || { echo 'Signing material already exists. Refusing to overwrite.' >&2; exit 1; }
T=$(mktemp -d "$D/.init.XXXXXXXX")
read -r -s -p 'New suite key password (at least 12 characters): ' PW </dev/tty; printf '\n' >/dev/tty
read -r -s -p 'Repeat password: ' PW2 </dev/tty; printf '\n' >/dev/tty
[[ ${#PW} -ge 12 && "$PW" == "$PW2" ]] || { echo 'Password too short or mismatch.' >&2; exit 1; }
export PW; unset PW2
keytool -genkeypair -noprompt -keystore "$T/suite.p12" -storetype PKCS12 -storepass:env PW -keypass:env PW -alias suite -keyalg RSA -keysize 4096 -sigalg SHA256withRSA -validity 10000 -dname 'CN=I2P Suite'
keytool -exportcert -keystore "$T/suite.p12" -storepass:env PW -alias suite -file "$T/certificate.der"
sha256sum "$T/certificate.der" | cut -d ' ' -f 1 > "$T/certificate.sha256"
# Lock protects cooperating initializers; no hard links on Android.
# If interrupted after moving the key, recover the fingerprint from the existing key; never regenerate it.
mv -n "$T/suite.p12" "$D/suite.p12"; [[ ! -e "$T/suite.p12" ]]
mv -n "$T/certificate.sha256" "$D/certificate.sha256"; [[ ! -e "$T/certificate.sha256" ]]
chmod 600 "$D/suite.p12" "$D/certificate.sha256"
printf 'Suite certificate SHA-256: '; cat "$D/certificate.sha256"
echo 'Back up the key and password securely, offline. Never put the private key in Git or shared Downloads.'
