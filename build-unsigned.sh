#!/usr/bin/env bash
# Match Signal's reproducible build toolchain (including native library stripping).
SDK_VERSION="37.0"
JDK_VERSION="21"
NDK="1"

# Use the standard GitHub release without the website self-updater.
export GRADLE_TASK=":Signal-Android:assembleGithubProdRelease"
export PACKAGE_ID="org.thoughtcrime.securesms.black"
# Signal emits ABI splits and renames APKs to include the version after 'unsigned'.
export APK_GLOB="app/build/outputs/apk/githubProd/release/*-universal-release-unsigned-*.apk"
set -euo pipefail

if command -v fdroid-build-unsigned >/dev/null 2>&1; then
  exec fdroid-build-unsigned -- "$@"
fi
exec ./gradlew "$GRADLE_TASK" --no-daemon "$@"
