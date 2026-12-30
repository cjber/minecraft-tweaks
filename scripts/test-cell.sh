#!/usr/bin/env bash
# Every loader must register the same shared tests.
set -euo pipefail
mc=$1
loader=$2
project=":$loader:$mc"
log="$loader/versions/$mc/build/gametest.log"
mkdir -p "$(dirname "$log")"
tasks=(":$mc:test" "$project:build" "$project:runGameTest")
display=()
if [[ $loader == fabric && $mc == 26.* ]]; then
  # The curtain's client game test needs a display; the client stays muted. With CI set, Loom would
  # wrap the client in a second xvfb-run whose default screen is too shallow to create a window.
  tasks+=("$project:runClientGameTest")
  display=(env -u CI xvfb-run -n "$((400 + RANDOM % 400))" -a -s "-screen 0 1280x720x24")
  export ALSOFT_DRIVERS=null
fi
"${display[@]}" ./gradlew --no-daemon --max-workers=2 "${tasks[@]}" 2>&1 | tee "$log"
# Small Folk's 7 tests need the scale attribute, which 1.20.1 does not have.
expected=63
if [ "$mc" = 1.20.1 ]; then expected=56; fi
passed=$(sed -nE 's/.*All ([0-9]+) required tests passed.*/\1/p' "$log" | tail -n 1)
if [ "${passed:-0}" -lt "$expected" ]; then
  echo "::error::${passed:-No} required game tests passed, expected at least $expected"
  exit 1
fi
