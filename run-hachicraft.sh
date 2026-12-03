#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if ! command -v gradle >/dev/null 2>&1; then echo 'Gradle 8.5+ is required. Install Gradle, then run this script again.' >&2; exit 1; fi
gradle run
