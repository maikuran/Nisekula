#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if [[ -f build/libs/HachiCraft-Java-Edition-all.jar ]]; then
  exec java -jar build/libs/HachiCraft-Java-Edition-all.jar "$@"
fi
if ! command -v gradle >/dev/null 2>&1; then
  echo 'Build the self-contained jar first: gradle fatJar' >&2
  echo 'Then run: java -jar build/libs/HachiCraft-Java-Edition-all.jar' >&2
  exit 1
fi
gradle fatJar
exec java -jar build/libs/HachiCraft-Java-Edition-all.jar "$@"
