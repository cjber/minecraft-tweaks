#!/usr/bin/env bash
# Rebuild docs/screenshots from a fresh fixed-seed flat world with the mod loaded.
# Runs the client muted on its own Xvfb display and never on the user's desktop.
set -euo pipefail
cd "$(dirname "$0")/.."

shots=(
  harvest
  double-doors
  tnt-witness
  cave-curtain
  cave-curtain-colour
  cave-curtain-off
  commands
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
  xvfb-run -a -s "-screen 0 1600x900x24" nice ./gradlew --no-daemon runCaptureClient --console=plain \
  > run/capture.log 2>&1 &
pid=$!
if ! wait "$pid"; then
  tail -n 100 run/capture.log >&2
  exit 1
fi
pid=

if grep -q 'Capture failed' run/capture.log \
  || ! grep -q 'Minecraft Tweaks screenshots captured' run/capture.log; then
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

python3 - "${shots[@]}" <<'PY'
from pathlib import Path
from PIL import Image, ImageStat
import sys

expected = [f"{name}.png" for name in sys.argv[1:]]
failed = False
for name in expected:
    path = Path("docs/screenshots") / name
    if not path.is_file():
        print(f"Missing capture: {path}", file=sys.stderr)
        failed = True
        continue
    image = Image.open(path).convert("RGB")
    mean = sum(ImageStat.Stat(image).mean) / 3
    spread = max(ImageStat.Stat(image).stddev)
    print(f"{name}: {image.width}x{image.height}, mean brightness {mean:.1f}, spread {spread:.1f}")
    if image.width < 1600 or image.height < 900:
        print(f"Rejected {name}: expected at least 1600x900, got {image.size}", file=sys.stderr)
        failed = True
    # A frame that failed to render is near-black or a single flat colour; the cave
    # scenes are dark by design, so brightness alone only rejects near-black frames.
    if mean < 20 or spread < 20:
        print(f"Rejected {name}: black or blank capture", file=sys.stderr)
        failed = True
extra = sorted(p.name for p in Path("docs/screenshots").glob("*.png") if p.name not in expected)
if extra:
    print(f"Unreferenced screenshots present: {', '.join(extra)}", file=sys.stderr)
    failed = True
sys.exit(1 if failed else 0)
PY
echo "Captured ${shots[*]}"
