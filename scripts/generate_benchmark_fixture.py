#!/usr/bin/env python3
"""Generate the deterministic data set used by the `benchmark` build type.

Writes app/src/benchmark/assets/characters.json (200 characters) and a fixed
set of locally generated WebP images, so the measured scroll journey never
touches the network. Re-running the script produces identical output.

Requires Pillow: `pip install pillow`.
"""
import json
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "app" / "src" / "benchmark" / "assets"
IMAGES = ASSETS / "characters"

CHARACTER_COUNT = 200
IMAGE_COUNT = 20
IMAGE_SIZE = (600, 900)
NAMES = ["Goku", "Vegeta", "Piccolo", "Bulma", "Freezer",
         "Zarbon", "Dodoria", "Ginyu", "Celula", "Gohan"]


def color(index: int, shift: int) -> tuple:
    return ((index * 53 + shift) % 256, (index * 97 + shift * 2) % 256, (index * 151 + shift * 3) % 256)


def write_image(index: int) -> None:
    image = Image.new("RGB", IMAGE_SIZE, color(index, 0))
    draw = ImageDraw.Draw(image)
    width, height = IMAGE_SIZE
    # Vertical gradient bands plus shapes give the decoder real work to do.
    for y in range(0, height, 6):
        draw.rectangle([0, y, width, y + 5], fill=color(index, y // 6))
    for ring in range(12):
        inset = ring * 22
        draw.ellipse([inset, inset + 150, width - inset, height - inset - 150],
                     outline=color(index + ring, 90), width=8)
    draw.text((40, 40), f"#{index}", fill=(255, 255, 255))
    image.save(IMAGES / f"{index}.webp", "WEBP", quality=90, method=6)


def main() -> None:
    IMAGES.mkdir(parents=True, exist_ok=True)
    for index in range(IMAGE_COUNT):
        write_image(index)
    items = []
    for position in range(CHARACTER_COUNT):
        name = NAMES[position % len(NAMES)]
        items.append({
            "id": position + 1,
            "name": f"{name} {position + 1}",
            "description": f"{name} (benchmark fixture item {position + 1}).",
            "image": f"file:///android_asset/characters/{position % IMAGE_COUNT}.webp",
        })
    (ASSETS / "characters.json").write_text(
        json.dumps({"items": items}, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
