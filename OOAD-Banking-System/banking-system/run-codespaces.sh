#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
export DISPLAY="${DISPLAY:-:1}"
if ! command -v mvn >/dev/null; then echo 'Maven missing. Rebuild the dev container.'; exit 1; fi
if ! command -v xdpyinfo >/dev/null || ! xdpyinfo -display "$DISPLAY" >/dev/null 2>&1; then echo "Display $DISPLAY unavailable. Rebuild the desktop-lite dev container and check DISPLAY."; exit 1; fi
exec mvn -U javafx:run
