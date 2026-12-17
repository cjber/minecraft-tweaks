#!/usr/bin/env python3
"""Draw the mod icon: one wheat sheaf on a plain green background, in the style of a vanilla item sprite.

Every pixel is set by the map below, so the icon uses no texture from the game.

Usage: scripts/make_icon.py
"""

from __future__ import annotations

from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "media/icon-400.png"
NATIVE_SIZE = 25
FINAL_SIZE = 400

BACKGROUND = (74, 104, 58)
COLOURS = {
    "o": (74, 52, 18),  # outline
    "l": (247, 224, 139),  # lit grain
    "y": (222, 184, 82),  # grain
    "d": (176, 131, 44),  # shaded grain
    "s": (201, 164, 76),  # stalk
    "t": (139, 101, 36),  # shaded stalk
    "b": (178, 66, 48),  # twine
    "r": (122, 38, 32),  # shaded twine
}
SHEAF = """
.........o.........
....o...olo...o....
...olo..oyo..oyo...
.o.olyo.ldy.olyo.o.
olo.oydoyldoyyo.oyo
oyyooyyoldyolyooyyo
olydoldyyldyydolydo
.oydyoyyldyyyoydyo.
.olyydolyldlyoyydo.
..oydyoydyydyyydo..
..oolyydyldyydyoo..
...ooydysydysydo...
....osysdsysdso....
.....osysyssto.....
.....obbbbbbro.....
.....orrrrrrro.....
.....osytsysto.....
....osstsytssto....
....osytsysytso....
...osyttsystsyto...
...oystosytosyto...
...ooooooooooooo...
""".split()


def main() -> None:
    icon = Image.new("RGB", (NATIVE_SIZE, NATIVE_SIZE), BACKGROUND)
    left = (NATIVE_SIZE - len(SHEAF[0])) // 2
    top = (NATIVE_SIZE - len(SHEAF)) // 2
    for y, row in enumerate(SHEAF):
        for x, key in enumerate(row):
            if key != ".":
                icon.putpixel((left + x, top + y), COLOURS[key])
    icon.resize((FINAL_SIZE, FINAL_SIZE), Image.Resampling.NEAREST).save(OUT, optimize=True)


if __name__ == "__main__":
    main()
