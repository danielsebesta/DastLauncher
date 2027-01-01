# Material Symbols Rounded (subset)

- **Family:** Material Symbols Rounded variable font (Apache-2.0)
- **Upstream:** https://github.com/google/material-design-icons
- **File:** `variablefont/MaterialSymbolsRounded[FILL,GRAD,opsz,wght].ttf` on `master` (fetched 2026-12-13)
- **Bundled as:** `material_symbols_rounded_subset.ttf` (60 codepoints, ~135 KiB)
- **Regenerate:** from repo root, with fontTools 4.68+ installed:

```bash
# Download upstream once, then:
python data/icons/tools/subset_material_symbols.py /path/to/MaterialSymbolsRounded.ttf \
  data/icons/src/main/res/font/material_symbols_rounded_subset.ttf
```

Substitutions when subsetting: `phone_in_talk` replaces `phone`, and `train` replaces `directions_train`.