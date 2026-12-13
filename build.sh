#!/usr/bin/env bash
set -euo pipefail
umask 077
cd "$(dirname "$0")"
for c in gradle java javac keytool curl unzip sha256sum; do command -v "$c" >/dev/null || { echo "Missing $c" >&2; exit 1; }; done
SDK=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/android-sdk}}
export ANDROID_HOME="$SDK"
test -f "$SDK/platforms/android-37.0/android.jar" || { echo 'Android SDK platform 37.0 required.' >&2; exit 1; }
SIGNER=${APKSIGNER:-$(command -v apksigner || true)}
ALIGNER=${ZIPALIGN:-$(command -v zipalign || true)}
if [[ -z "$SIGNER" || -z "$ALIGNER" ]]; then
  BT=$(find "$SDK/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -1)
  SIGNER=${SIGNER:-$BT/apksigner}; ALIGNER=${ALIGNER:-$BT/zipalign}
fi
test -x "$SIGNER"; test -x "$ALIGNER"
bash tests/run.sh
bash prepare-router.sh
ARGS=()
if [[ -n ${TERMUX_VERSION:-} ]] && command -v aapt2 >/dev/null; then ARGS+=("-Pandroid.aapt2FromMavenOverride=$(command -v aapt2)"); fi
gradle --no-daemon "${ARGS[@]}" :router:assembleRelease
T=$(mktemp -d)
trap 'rm -rf "$T"' EXIT
OUT=${VEIL_OUTPUT:-$PWD/dist}; mkdir -p "$OUT"
"$ALIGNER" -f 4 router/build/outputs/apk/release/router-release-unsigned.apk "$T/aligned.apk"
APKSIGNER="$SIGNER" bash scripts/sign-suite.sh "$T/aligned.apk" "$T/signed.apk"
"$ALIGNER" -c 4 "$T/signed.apk"
unzip -tq "$T/signed.apk"
cp "$T/signed.apk" "$OUT/Umbra-v0.2.5.apk"
echo "Built: $OUT/Umbra-v0.2.5.apk"
