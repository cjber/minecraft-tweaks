#!/usr/bin/env bash
# Rebuild docs/screenshots from a new fixed-seed world with the mod loaded.
# Runs the client muted on its own Xvfb display and never on the user's desktop.
set -euo pipefail
cd "$(dirname "$0")/.."

shots=(
  harvest
  sprinkler
  scarecrow
  double-doors
  small-folk-picker
  small-folk
  farmland
  tnt-witness
  cave-curtain-off
  cave-curtain
  glasses-off
  glasses
)
rm -rf run/saves/minecraft-tweaks-capture
rm -f run/config/minecraft-tweaks.json
mkdir -p run/screenshots run/logs docs/screenshots
for shot in "${shots[@]}"; do
  rm -f "run/screenshots/${shot}.png"
  rm -f "docs/screenshots/${shot}.png"
done

pid=
cleanup() {
  set +e
  trap - EXIT INT TERM
  if [ -n "$pid" ]; then
    kill -- -"$pid" 2>/dev/null
    sleep 1
    kill -9 -- -"$pid" 2>/dev/null
    wait "$pid" 2>/dev/null
  fi
}
trap cleanup EXIT INT TERM

setsid env MINECRAFTTWEAKS_CAPTURE=1 LIBGL_ALWAYS_SOFTWARE=1 SDL_AUDIODRIVER=dummy ALSOFT_DRIVERS=null \
  timeout --signal=TERM --kill-after=15s 900s \
  xvfb-run -n "$((400 + RANDOM % 400))" -a -s "-screen 0 1600x900x24" nice ./gradlew --no-daemon --max-workers=2 :fabric:1.21.1:runCaptureClient --console=plain \
  > run/capture.log 2>&1 &
pid=$!
if ! wait "$pid"; then
  tail -n 100 run/capture.log >&2
  exit 1
fi
pid=

if grep -q 'Capture failed' run/capture.log \
  || ! grep -q 'Homestead Tweaks screenshots captured' run/capture.log; then
  tail -n 100 run/capture.log >&2
  echo "Capture run did not finish" >&2
  exit 1
fi

for shot in "${shots[@]}"; do
  if [ ! -s "run/screenshots/${shot}.png" ]; then
    echo "Missing capture run/screenshots/${shot}.png" >&2
    exit 1
  fi
  mv "run/screenshots/${shot}.png" "docs/screenshots/${shot}.png"
done

echo "Captured ${shots[*]}"
