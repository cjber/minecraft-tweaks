#!/usr/bin/env python3
"""Draw the mod icon: one scarecrow on a plain green background, in the style of a vanilla item sprite.

Every pixel is set by the map below, so the icon uses no texture from the game.

Usage: scripts/make_icon.py
"""

from __future__ import annotations

from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "media/icon-400.png"
ICON_SIZE = 400
PIXEL = 14  # leaves a clear margin around the 24-row sprite

BACKGROUND = (74, 104, 58)
COLOURS = {
    "o": (62, 36, 16),  # outline
    "L": (244, 168, 56),  # lit pumpkin
    "M": (214, 120, 32),  # pumpkin
    "D": (156, 78, 22),  # shaded pumpkin
    "k": (40, 22, 12),  # carved face
    "F": (252, 214, 96),  # glow in the carving
    "y": (236, 200, 96),  # straw
    "Y": (200, 156, 58),  # shaded straw
    "t": (250, 232, 150),  # bright straw
    "w": (122, 84, 46),  # post wood
    "W": (88, 58, 30),  # post grain
    "b": (74, 54, 40),  # hat felt
    "r": (170, 52, 40),  # hat band
}
SPRITE = """
......ooooooo......
.....obbbbbbbo.....
.....orrrrrrro.....
..ooooooooooooooo..
..obbbbbbbbbbbbbo..
..ooooooooooooooo..
....oLMMMMMMMDo....
....oMkkMMMkkMo....
....oMkFMMMFkMo....
....oMMMMkMMMMo....
....oMkMMMMMkMo....
....oMkkkFkkkMo....
....oDMMMMMMMDo....
....ooooooooooo....
.ooooooooooooooooo.
.otyyYyytyyYyytyyo.
.oyYyytyyYyytyyYyo.
.ooooooooooooooooo.
......oyyYyyto.....
......oYyytyYo.....
......oyYyyYyo.....
.......owwwo.......
.......owWwo.......
.......ooooo.......
""".split()


def main() -> None:
    sprite = Image.new("RGB", (len(SPRITE[0]), len(SPRITE)), BACKGROUND)
    for y, row in enumerate(SPRITE):
        for x, key in enumerate(row):
            if key != ".":
                sprite.putpixel((x, y), COLOURS[key])
    sprite = sprite.resize(
        (sprite.width * PIXEL, sprite.height * PIXEL), Image.Resampling.NEAREST
    )
    icon = Image.new("RGB", (ICON_SIZE, ICON_SIZE), BACKGROUND)
    icon.paste(sprite, ((ICON_SIZE - sprite.width) // 2, (ICON_SIZE - sprite.height) // 2))
    icon.save(OUT, optimize=True)


if __name__ == "__main__":
    main()
