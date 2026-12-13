# Third-party components

Umbra packages PurpleI2P's Android standalone i2pd executable, release 3.0.0. i2pd and i2pd-android are BSD-3-Clause projects. The build script downloads the official release and verifies its published SHA-256 before packaging; it also retrieves both projects' license texts. Upstream native build dependencies include Boost (Boost Software License), OpenSSL (Apache-2.0 for 3.x), miniupnpc (BSD), and the Android NDK C++ runtime (LLVM licensing). This notice does not establish complete redistribution compliance. Upstream component licenses and notices apply.

- https://github.com/PurpleI2P/i2pd-android/releases/tag/3.0.0
- https://github.com/PurpleI2P/i2pd-android/tree/3.0.0
- https://github.com/PurpleI2P/i2pd/tree/3.0.0
- https://github.com/PurpleI2P/i2pd-android/blob/3.0.0/binary/jni/Application.mk
- https://github.com/PurpleI2P/i2pd-android/blob/3.0.0/contrib/binary_pack/build-archive

Release binary ZIP SHA-256: 38b7ab84347153bd048134d6d2a13a7582a70b0c90d2e63261608223e752b9d6.

The native homepage adapts the section organization of the upstream Java I2P console, without redistributing its JSP, themes, logos or artwork. The status parser targets the English output of i2pd 3.0.0's existing web console. Upstream references:

- https://github.com/i2p/i2p.i2p/blob/master/apps/routerconsole/jsp/home.jsp
- https://github.com/i2p/i2p.i2p/blob/master/apps/routerconsole/java/src/net/i2p/router/web/helpers/HomeHelper.java
- https://github.com/PurpleI2P/i2pd/blob/3.0.0/daemon/HTTPServer.cpp
