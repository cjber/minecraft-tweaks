#!/usr/bin/env bash
# Every loader must register the same shared tests.
set -euo pipefail
mc=$1
loader=$2
project=":$loader:$mc"
log="$loader/versions/$mc/build/gametest.log"
mkdir -p "$(dirname "$log")"
./gradlew --no-daemon --max-workers=2 ":$mc:test" "$project:build" "$project:runGameTest" 2>&1 | tee "$log"
passed=$(sed -nE 's/.*All ([0-9]+) required tests passed.*/\1/p' "$log" | tail -n 1)
if [ "${passed:-0}" -lt 54 ]; then
  echo "::error::${passed:-No} required game tests passed, expected at least 54"
  exit 1
fi
