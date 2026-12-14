"""One-off helper to subset Material Symbols Rounded for lane 19a. Not part of the app build."""

from __future__ import annotations

import pathlib
import sys

from fontTools.subset import Subsetter, Options
from fontTools.ttLib import TTFont

FONT_SOURCE = (
    "https://github.com/google/material-design-icons/raw/master/variablefont/"
    "MaterialSymbolsRounded%5BFILL%2CGRAD%2Copsz%2Cwght%5D.ttf"
)
COMMIT = "master"  # recorded in ASSET-NOTES

# Curated launcher-relevant symbols; invalid names are resolved below.
REQUESTED = [
    "phone",
    "call",
    "mail",
    "chat",
    "public",
    "language",
    "photo_camera",
    "photo_library",
    "image",
    "map",
    "pin_drop",
    "calendar_today",
    "schedule",
    "music_note",
    "movie",
    "sticky_note_2",
    "checklist",
    "account_balance_wallet",
    "account_balance",
    "shopping_cart",
    "settings",
    "wb_sunny",
    "cloud",
    "sports_esports",
    "terminal",
    "folder",
    "lock",
    "shield",
    "monitor_heart",
    "fitness_center",
    "menu_book",
    "newspaper",
    "radio",
    "mic",
    "headphones",
    "calculate",
    "download",
    "upload",
    "share",
    "search",
    "home",
    "star",
    "favorite",
    "business_center",
    "school",
    "flight",
    "directions_car",
    "directions_bus",
    "directions_train",
    "restaurant",
    "local_cafe",
    "science",
    "translate",
    "vpn_key",
    "savings",
    "credit_card",
    "receipt_long",
    "qr_code_2",
    "qr_code_scanner",
    "restart_alt",
]

SUBSTITUTIONS: dict[str, str] = {
    "phone": "phone_in_talk",
    "directions_train": "train",
}


def glyph_codepoints(font: TTFont) -> dict[str, int]:
    out: dict[str, int] = {}
    for table in font["cmap"].tables:
        for cp, gname in table.cmap.items():
            if cp >= 0xE000:
                out.setdefault(gname, cp)
    return out


def resolve_name(name: str, by_glyph: dict[str, int], glyphs: set[str]) -> tuple[str, int]:
    for candidate in (name, SUBSTITUTIONS.get(name), name.replace("_", "")):
        if candidate and candidate in glyphs and candidate in by_glyph:
            return candidate, by_glyph[candidate]
    raise KeyError(name)


def main(src: pathlib.Path, dest: pathlib.Path) -> None:
    font = TTFont(src)
    by_glyph = glyph_codepoints(font)
    glyphs = set(font.getGlyphOrder())
    resolved: list[tuple[str, int]] = []
    subs: list[str] = []
    for raw in REQUESTED:
        try:
            resolved.append(resolve_name(raw, by_glyph, glyphs))
        except KeyError:
            print(f"MISSING: {raw}", file=sys.stderr)
            sys.exit(1)
    for raw in REQUESTED:
        final, _ = resolve_name(raw, by_glyph, glyphs)
        if final != raw:
            subs.append(f"{raw} -> {final}")
    unicodes = sorted({cp for _, cp in resolved})
    opts = Options()
    opts.drop_tables += ["GSUB", "GSUP", "GDEF", "GPOS"]
    opts.layout_features = []
    opts.recalc_bounds = True
    opts.recalc_timestamp = True
    subsetter = Subsetter(opts)
    subsetter.populate(unicodes=unicodes)
    subsetter.subset(font)
    dest.parent.mkdir(parents=True, exist_ok=True)
    font.save(dest)
    size = dest.stat().st_size
    print(f"subset: {dest}")
    print(f"bytes: {size}")
    print(f"glyphs: {len(unicodes)}")
    if subs:
        print("substitutions:")
        for line in subs:
            print(f"  {line}")
    print("catalog:")
    for raw in REQUESTED:
        final, cp = resolve_name(raw, by_glyph, glyphs)
        print(f"  {raw}: {final} U+{cp:04X}")


if __name__ == "__main__":
    src_path = pathlib.Path(sys.argv[1])
    dest_path = pathlib.Path(sys.argv[2])
    main(src_path, dest_path)