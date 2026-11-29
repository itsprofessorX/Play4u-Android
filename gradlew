#!/bin/sh
# Offline-friendly launcher script: fetches the pinned Gradle distribution on first run.
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
VERSION=8.9
BASE="$HOME/.gradle/wrapper/dists/gradle-$VERSION-bin/manual"
DIST="$BASE/gradle-$VERSION/bin/gradle"
if [ ! -x "$DIST" ]; then
  mkdir -p "$BASE"
  ARCHIVE="$BASE/gradle-$VERSION-bin.zip"
  echo "Downloading Gradle $VERSION..."
  if command -v curl >/dev/null 2>&1; then curl -fL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ARCHIVE"; else wget "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -O "$ARCHIVE"; fi || exit 1
  unzip -q -o "$ARCHIVE" -d "$BASE" || exit 1
fi
exec "$DIST" -p "$APP_HOME" "$@"
