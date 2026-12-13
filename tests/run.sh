#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
T=$(mktemp -d)
trap 'rm -rf "$T"' EXIT
javac --release 17 -d "$T" router/src/main/java/org/veil/router/VpnSetupPrompt.java tests/VpnSetupTest.java
java -cp "$T" VpnSetupTest
javac --release 17 -d "$T" router/src/main/java/org/veil/router/VpnDisconnectPolicy.java tests/VpnDisconnectTest.java
java -cp "$T" VpnDisconnectTest
javac --release 17 -d "$T" router/src/main/java/org/veil/router/Reachability.java tests/ReachabilityTest.java tests/ProbeTest.java
java -cp "$T" ReachabilityTest
java -cp "$T" org.veil.router.ProbeTest
javac --release 17 -d "$T" router/src/main/java/org/veil/router/ConsoleStats.java tests/ConsoleStatsTest.java
java -cp "$T" org.veil.router.ConsoleStatsTest
javac --release 17 -d "$T" router/src/main/java/org/veil/router/{RouterConfig,PortPlan,TunnelSpec,ConfigText,AddressMappings,StartupProfile}.java tests/RouterConfigTest.java tests/StartupProfileTest.java
java -cp "$T" org.veil.router.RouterConfigTest
java -cp "$T" org.veil.router.StartupProfileTest
javac --release 17 -d "$T" router/src/main/java/org/veil/router/ClientPolicy.java tests/ClientPolicyTest.java
java -cp "$T" org.veil.router.ClientPolicyTest
javac -d "$T" tests/Parse.java
mapfile -t SRC < <(find router/src -name '*.java' | sort)
java -cp "$T" Parse "${SRC[@]}"
