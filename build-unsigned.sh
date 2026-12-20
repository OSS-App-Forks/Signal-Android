#!/usr/bin/env bash
# Match Signal's reproducible build toolchain (including native library stripping).
SDK_VERSION="37.0"
JDK_VERSION="21"
NDK="1"

# Build the side-by-side AMOLED app, not the stock Signal package.
export GRADLE_TASK=":Signal-Android:assemblePlayProdAmoled"
export PACKAGE_ID="org.thoughtcrime.securesms.amoled"
# Signal emits ABI splits and renames APKs to include the version after 'unsigned'.
export APK_GLOB="app/build/outputs/apk/playProd/amoled/*-universal-amoled-unsigned-*.apk"
set -euo pipefail

if command -v fdroid-build-unsigned >/dev/null 2>&1; then
  exec fdroid-build-unsigned -- -PfdroidUnsigned "$@"
fi
exec ./gradlew "$GRADLE_TASK" --no-daemon -PfdroidUnsigned "$@"
