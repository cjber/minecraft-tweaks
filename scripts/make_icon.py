#!/usr/bin/env python3
"""Rebuild the mod icon: four inventory slots holding wheat, an oak door, TNT and a torch.

Every sprite is a real Minecraft 1.21.1 texture, scaled up with nearest neighbour.

Usage: scripts/make_icon.py [path/to/minecraft-client.jar]
"""

from __future__ import annotations

import io
import sys
import zipfile
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_JAR = Path.home() / ".gradle/caches/fabric-loom/1.21.1/minecraft-client.jar"
NATIVE_SIZE = 40
FINAL_SIZE = 400

# The vanilla inventory panel and slot colours.
PANEL = (198, 198, 198, 255)
SLOT = (139, 139, 139, 255)
SHADOW = (55, 55, 55, 255)
LIGHT = (255, 255, 255, 255)

SPRITES = [
    ("item/wheat.png", (1, 1)),
    ("item/oak_door.png", (21, 1)),
    ("block/tnt_side.png", (1, 21)),
    ("block/torch.png", (21, 21)),
]


def texture(jar: zipfile.ZipFile, name: str) -> Image.Image:
    data = jar.read(f"assets/minecraft/textures/{name}")
    return Image.open(io.BytesIO(data)).convert("RGBA").crop((0, 0, 16, 16))


def slot(draw: ImageDraw.ImageDraw, x: int, y: int) -> None:
    """An 18 pixel slot with the vanilla bevel: dark top and left, light bottom and right."""
    draw.rectangle((x, y, x + 17, y + 17), fill=SLOT)
    draw.line((x, y, x + 16, y), fill=SHADOW)
    draw.line((x, y, x, y + 16), fill=SHADOW)
    draw.line((x + 1, y + 17, x + 17, y + 17), fill=LIGHT)
    draw.line((x + 17, y + 1, x + 17, y + 17), fill=LIGHT)


def build(jar_path: Path) -> Image.Image:
    canvas = Image.new("RGBA", (NATIVE_SIZE, NATIVE_SIZE), PANEL)
    draw = ImageDraw.Draw(canvas)
    with zipfile.ZipFile(jar_path) as jar:
        for name, (x, y) in SPRITES:
            slot(draw, x, y)
            canvas.alpha_composite(texture(jar, name), (x + 1, y + 1))
    return canvas


def main() -> int:
    jar_path = Path(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT_JAR
    if not jar_path.is_file():
        print(f"Minecraft client jar not found: {jar_path}", file=sys.stderr)
        return 1
    out = ROOT / "media/icon-400.png"
    out.parent.mkdir(parents=True, exist_ok=True)
    build(jar_path).resize((FINAL_SIZE, FINAL_SIZE), Image.Resampling.NEAREST).save(
        out, optimize=True
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
