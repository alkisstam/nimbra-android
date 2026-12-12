#!/usr/bin/env bash
# Builds the app against a local checkout of nimbra-core in ../core instead of the release
# pinned in gradle.properties, as the iOS app's scripts/local-core.sh does.
#
#   scripts/local-core.sh on       # the engine from ../core/android (build it first:
#                                  # ../core/scripts/build-android-core.sh)
#   scripts/local-core.sh off      # back to the release
#   scripts/local-core.sh status   # which one the build uses
#
# It sets `nimbra.core=local` in the gitignored local.properties; nothing committed changes.
set -euo pipefail
cd "$(dirname "$0")/.."
PROPS=local.properties
touch "$PROPS"
without() { grep -v '^nimbra\.core=' "$PROPS" || true; } # allow-legacy-search

case "${1:-status}" in
  on)
    [ -d ../core/android/jniLibs ] || echo "note: ../core/android/jniLibs is missing: run ../core/scripts/build-android-core.sh" >&2
    { without; echo "nimbra.core=local"; } > "$PROPS.tmp" && mv "$PROPS.tmp" "$PROPS"
    echo "The engine comes from ../core/android."
    ;;
  off)
    without > "$PROPS.tmp" && mv "$PROPS.tmp" "$PROPS"
    echo "The engine comes from the release in gradle.properties."
    ;;
  status)
    if grep -qx 'nimbra.core=local' "$PROPS"; then echo "local (../core/android)"; else echo "release ($(sed -n 's/^nimbra.core.version=//p' gradle.properties))"; fi # allow-legacy-search
    ;;
  *) echo "usage: scripts/local-core.sh on|off|status" >&2; exit 1 ;;
esac
