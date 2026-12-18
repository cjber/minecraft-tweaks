#!/usr/bin/env python3
"""Draw the Sprinkler and Scarecrow block textures, 16x16 like every vanilla block texture.

Every pixel is set by the character maps below, so no vanilla texture is tinted, filtered or
copied. Each texture is an atlas of the regions its model samples (see the block models).

Usage: scripts/make_textures.py
"""

from __future__ import annotations

from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/minecrafttweaks/textures/block"

SPRINKLER_COLOURS = {
    "o": (52, 28, 22),  # outline
    "h": (250, 196, 148),  # highlight
    "l": (226, 140, 92),  # light copper
    "m": (190, 100, 62),  # copper
    "d": (136, 66, 42),  # shaded copper
    "g": (62, 150, 124),  # verdigris
    "G": (104, 192, 160),  # lit verdigris
    "k": (38, 22, 20),  # nozzle hole
    "w": (96, 150, 232),  # water
}

# Left column: pedestal and head sides (top half, bottom half). Right column: top, then base.
SPRINKLER = """
ohllmmdoooooooo.
ohllmmdoohllllmo
ohlmmddoolmmmmdo
oGggggdoolmkkmdo
ohllmmdoolmkkmdo
ohllmmdoolmmmmdo
ohlmmddooddddddo
oooooooooooooooo
ohllmmdoodddddd.
ohlmmddoodmmmmd.
okwwwwkoodmddmd.
ohlmmddoodmddmd.
ohllmmdoodmmmmd.
oddddddoodddddd.
oooooooooooooooo
oooooooooooooooo
""".split()

SCARECROW_COLOURS = {
    "o": (62, 36, 16),  # outline
    "L": (244, 168, 56),  # lit pumpkin
    "M": (214, 120, 32),  # pumpkin
    "D": (156, 78, 22),  # shaded pumpkin
    "k": (40, 22, 12),  # carved face
    "F": (252, 214, 96),  # candle glow in the carving
    "y": (236, 200, 96),  # straw
    "Y": (200, 156, 58),  # shaded straw
    "t": (250, 232, 150),  # bright straw
    "w": (122, 84, 46),  # post wood
    "W": (88, 58, 30),  # post grain
    "b": (74, 54, 40),  # hat felt
    "B": (46, 32, 24),  # hat shade
    "r": (170, 52, 40),  # hat band
}

# Top left: the carved face. Top middle: the plain pumpkin. Top right: post wood, then the hat.
# Bottom: straw for the body and arms.
SCARECROW = """
LMMMMDDLMDMLMDww
MkMMkDDMLDMLMMWw
MFkkFMDLMDMMLDww
MkFFkMDLMDMMMDwW
MkkkkMDMLDMLMDww
DMMMMDDLMDMLLDwW
bbbbbbbbbbbbbBBB
bBbbbbBbbbBbbBBB
rrrrrrrrrrrrrrrr
bbbBbbbbBbbbbBbB
yytyyYyytyyYyyty
yYyyYyyyyYyytyYy
tyyYyyytyyYyYyyy
yyYyyytyyYyyyyty
YyyyYyyyyYytyyYy
yyyytyYyyyYyyyyY
""".split()


def draw(rows: list[str], colours: dict[str, tuple[int, int, int]], name: str) -> None:
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, (name, y)
        for x, ch in enumerate(row):
            if ch != ".":
                image.putpixel((x, y), (*colours[ch], 255))
    OUT.mkdir(parents=True, exist_ok=True)
    image.save(OUT / name)


def main() -> None:
    draw(SPRINKLER, SPRINKLER_COLOURS, "sprinkler.png")
    draw(SCARECROW, SCARECROW_COLOURS, "scarecrow.png")


if __name__ == "__main__":
    main()
