#!/usr/bin/env bash
set -euo pipefail
umask 077
cd "$(dirname "$0")"
command -v pkg >/dev/null || { echo 'Run this script inside Termux.' >&2; exit 1; }
export ANDROID_HOME=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/android-sdk}}
export ANDROID_SDK_ROOT=$ANDROID_HOME
export VEIL_OUTPUT=${VEIL_OUTPUT:-/sdcard/Download}
if [[ ! -d "$VEIL_OUTPUT" || ! -w "$VEIL_OUTPUT" ]]; then echo 'Run termux-setup-storage, grant storage access, then retry.' >&2; exit 1; fi
packages=()
command -v java >/dev/null && command -v javac >/dev/null && command -v keytool >/dev/null || packages+=(openjdk-21)
command -v curl >/dev/null || packages+=(curl)
command -v unzip >/dev/null || packages+=(unzip)
command -v aapt2 >/dev/null && command -v zipalign >/dev/null || packages+=(aapt)
command -v apksigner >/dev/null || packages+=(apksigner)
if ((${#packages[@]})); then pkg install -y "${packages[@]}" </dev/null; fi
T=$(mktemp -d)
trap 'rm -rf "$T"' EXIT
fetch(){ curl -fL --retry 3 --connect-timeout 30 "$1" -o "$2"; printf '%s  %s\n' "$3" "$2" | sha256sum -c -; }
G="$HOME/.local/opt/gradle-9.3.1"
if [[ ! -x "$G/bin/gradle" ]]; then
  fetch https://services.gradle.org/distributions/gradle-9.3.1-bin.zip "$T/gradle.zip" b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06
  mkdir -p "$HOME/.local/opt"; unzip -oq "$T/gradle.zip" -d "$HOME/.local/opt"
fi
export PATH="$G/bin:$PATH"
P="$ANDROID_HOME/platforms/android-37.0"
if [[ ! -s "$P/android.jar" ]]; then
  fetch https://dl.google.com/android/repository/platform-37.0_r01.zip "$T/platform.zip" 19bdcf42de0cb0e9500a27da6833fc30cdd49a7ec690aa5cabaa0ef893af9ebe
  unzip -q "$T/platform.zip" -d "$T/sdk"; J=$(find "$T/sdk" -name android.jar -type f -print -quit); test -n "$J"; mkdir -p "$P"; cp -a "$(dirname "$J")/." "$P/"
fi
export TERMUX_VERSION=${TERMUX_VERSION:-termux}
if [[ ! -d "$ANDROID_HOME/build-tools/36.0.0" ]]; then
  echo 'AGP requires Android SDK Build Tools 36.0.0. Gradle may install them if SDK licenses have been accepted.'
  echo 'If installation fails, configure SDK Build Tools 36.0.0 with sdkmanager and accept the SDK licenses.'
fi
bash build.sh
printf 'APK copied to %s\n' "$VEIL_OUTPUT"
