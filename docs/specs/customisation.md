# Customisation: theme, colour, icons, fonts, clock, density and hand side

Functional spec for milestone M7, with the sample pane and hand side already needed in M3. It follows the template and vocabulary in [README.md](README.md). Sources: the plan sections 1–5, the notes on Niagara, Pixel Launcher, Grace, Kvaesitso and Victoria in research/, the specs [settings-backup-onboarding.md](settings-backup-onboarding.md), [app-index-and-profiles.md](app-index-and-profiles.md), [glance-header.md](glance-header.md), [app-popup.md](app-popup.md) and [icon-packs.md](icon-packs.md), the design-system notes in `docs/design/` (colour, type, shape and motion), and official Android documentation (section 6 says what was confirmed). Everything here is free. There is no paid tier, no theme store and no unlock.

## 1. Purpose

The user makes DastLauncher look and fit the way they want, and sees the result while they choose. Theme, accent, text on the wallpaper, icons, font, clock, row density and hand side are all one tap from Settings, take effect at once, and are drawn in a sample of home above the controls. Nothing needs the network, a file import or a restart.

## 2. Behaviour

Words used in this spec: the **sample pane** is the live picture of home at the top of a settings section (rules 1–5). **Seed** is the single colour from which a colour scheme is generated. **Effective theme** is light or dark after "System" is resolved. **Wallpaper colours** are what the platform reports for the system wallpaper.

### 2.1 Where it lives, and live previews

1. The rows of this spec sit in the group "Appearance and icons" of Settings: Theme, Black background in dark theme and Wallpaper dim in Theme and wallpaper; Icon pack and Icon shape in Icons; Font in Text and language. List density follows Theme and wallpaper, and Clock style sits in Clock and header. The rows "Show icons" and "Show labels" (home spec) and "Language" ([settings-backup-onboarding.md](settings-backup-onboarding.md)) follow them. Hand side is "Thumb side" in Settings > Alphabet rail (rule 41).
2. The sample pane opens with Appearance, App list and rail, and **Home** (this spec adds Home to the two sections that [settings-backup-onboarding.md](settings-backup-onboarding.md) rule 28 names, because thumb side changes the layout). It is made of the real home composables fed with fixed sample state, not of a second drawing. It holds: a glance header with the clock in the chosen style and today's date; three favourite rows (the user's first three favourites, or the first three launchable apps when there are none) drawn with the current icons, density and font; a short rail with the letter C selected; and a strip of surface with a search field, a switch and a filled button, so the surface roles show too.
3. The pane redraws in the same frame as a control changes. A slider redraws while the thumb moves. Reduced motion means no transition, only the new state.
4. The pane sits over the user's real wallpaper. The settings window leaves a transparent cut-out where the pane is, so the wallpaper shows through without any read permission (section 6). Touches on the pane do nothing. TalkBack reads one description, "Sample of home with your current settings", and not its parts.
5. On compact windows the pane is pinned at the top of the section, at most 40 % of the window height, with the controls scrolling under it. At 840 dp and wider it sits at the top of the detail pane. At 200 % font scale it collapses to one button, "Show sample", which opens the pane full screen with a close button ([settings-backup-onboarding.md](settings-backup-onboarding.md) section 5). The pane mirrors with the thumb side.

### 2.2 Theme

6. "Theme" is a connected button group: System (default), Light, Dark. System follows the platform's night mode and changes within 1 s of the system switching. At 200 % font scale the group becomes a list picker.
7. "Pure black" is a switch of its own, default Off, next to the theme and independent of it. It has an effect only while the effective theme is dark; its line says "For dark theme", and it rests while the theme is Light. An earlier version kept it as a fourth theme; that value is read as Dark with the switch on. When on, the theme generator turns `background`, `surface`, `surfaceDim` and `surfaceContainerLowest` pure black. The other container roles keep their dark values, so sheets and the search field still stand apart from black. Text on every surface stays at or above 4.5:1. Feature screens never read the switch.
8. **Choice:** the theme is System, Light or Dark and nothing else. It does not follow the wallpaper. Reason: the system's own dark mode is one source of truth the user already controls, and a launcher that flips its sheets because a wallpaper rotated is surprising. Wallpaper brightness drives the text on home only (section 2.9).
9. Home does not use the theme's surface roles. Text and icons on the wallpaper use `onWallpaper` and `onWallpaperVariant` (section 2.9). Sheets, search, dialogs and settings follow the effective theme.

### 2.3 Accent colour

10. **Choice:** colour always comes from the wallpaper; there is no accent setting, no preset catalogue and no Themes page (maintainer decision, 2026-12-20). Reason: a launcher with one Material 3 Expressive face that follows the wallpaper looks right with no setup, and static presets fought both the wallpaper and the expressive look. What stays to choose is the theme (rules 6–7), the icon shape and style, and the clock.
11. **Wallpaper** on Android 12 and later (API 31+) uses the platform's dynamic colour scheme, so it follows whatever colours the system derived, including a basic colour the user picked in system wallpaper settings. The row says so. The accent container pairs (`primaryContainer`, `secondaryContainer`, `tertiaryContainer` and their `on*` roles) are rebuilt from the platform's tone 30 and tone 90 accent shades at standard and reduced contrast: from API 36 the platform scheme follows the 2025 colour spec, whose dark containers are bright mid tones with black content, which turns every plate and the Dast Button into a filled button. At medium and high contrast the platform's own containers stay. On API 29–30 there is no platform scheme: the seed is the wallpaper's primary colour, put through the seed generator. When the platform reports no wallpaper colours (some live wallpapers), the seed is one built-in default seed from the design-system module; nothing in the UI names it.
12. Retired: preset accents. A backup or stored setting from 0.1.0 that names an accent source, a preset or a custom colour restores without an error; the accent keys are ignored and colour follows the wallpaper.
13. Retired: custom accents and the colour picker sheet.
14. One scheme style is used for every seed (the generator's default tonal style). There is no style picker. **Choice:** no style picker. Reason: nobody can tell what "vibrant" or "fidelity" will do before trying it, and the plan's rule is that no setting ships unless the change is felt.
15. The `error` roles stay fixed under every source, as the Material colour-roles page says for dynamic colour.
16. On Android 14 and later (API 34+) the system contrast setting (standard, medium, high) is honoured for seed schemes: the generator is given the matching contrast level. Whether the platform's dynamic palette follows the same setting is not documented (section 6), so it is not promised.
17. Every generated scheme keeps each `on*` role at 4.5:1 or better against its own container, for every seed, light and dark, with and without the black switch, at every contrast level. A scheme that cannot is a bug, not a user problem.
18. Wallpaper colours are re-read when the wallpaper changes, and the accent follows within 2 s while DastLauncher is visible.

### 2.4 Icons

[icon-packs.md](icon-packs.md) owns how an icon is chosen: discovery of installed packs, the order in which packs and the platform icon are tried, calendar icons, shapes and plates, themed monochrome icons, the per-app override, profile rules, and what a backup carries. This spec owns where the controls sit and the icon picker. Where the two overlap, [icon-packs.md](icon-packs.md) wins.

19. The two Appearance rows are the ones that spec defines, with its defaults: "Icon pack" (one choice from a list, Material You) and "Icon shape" (list picker: System, Circle, Squircle, Rounded square, Square, Teardrop, then the six expressive shapes — Cookie 4, Cookie 7, Clover 4, Arch, Soft burst, Pebble ([home-design-brief.md](home-design-brief.md) section 12); System). Each change redraws the sample pane.
20. **Icons are themed by default** (maintainer decisions, 2026-12-22 and 2026-12-23). "Icon style" offers two looks: "Material You", where every icon is a glyph in the wallpaper's colours on a plate, and "Default", where every app shows its own icon in the chosen shape. With wallpaper colours, on API 33+ the glyph is the app's monochrome layer, and where an app has none, DastLauncher lifts one from its icon (rule 21a). Listed shortcut rows are drawn the same way. Two choices of the user stay as they are: an ordinary icon pack keeps its own art ([icon-packs.md](icon-packs.md) rule 43), and one app can be set back to its colour icon in the icon picker.
21. Plate colour: a plate behind a single-layer icon uses `surfaceContainerHigh`; a plate behind a themed glyph uses `secondaryContainer` with the glyph in `onSecondaryContainer`, the calmest accent container, so themed icons read as a quiet tint rather than filled buttons. Every container pair is tonal: tone 30 under tone 90 content in the dark theme, tone 90 under tone 30 in the light theme, also with wallpaper colour (rule 11). Whether a pack's own bitmap gets a plate is decided by [icon-packs.md](icon-packs.md) rule 34.
21a. **Icons without a monochrome layer.** DastLauncher tries, in order: (1) the app's own monochrome layer; (2) a glyph lifted from a foreground with a transparent edge, cropped to its drawing and scaled to the shared glyph size; (3) a glyph lifted from the whole icon by removing the plate flood-filled in from its edges: a translucent rim or drop shadow around the plate is cleared, a plate with a smooth gradient is matched by a planar colour fit, when the edge holds two colours and removing both leaves almost nothing only the dominant one is removed, and a plate left inside a plate is peeled once more; a legacy icon with a transparent margin whose own shape is a plate goes through this too; (4) a **tonal** version of the whole icon: its lightness measured against the plate's, so the drawing keeps its shading and detail and is drawn in the glyph colour on the themed plate (duotone); (5) a Material symbol for the app's category. A closed area in the colour of the plate, such as the hole of an O, is removed like the plate, and so is the haze a gradient plate leaves behind. When less than 4.5 % of the plate is left, the drawing covered the whole icon, and the tonal version is used. A lifted glyph is thrown away when it covers almost nothing or when it fills more than 82 % of its own bounding box, which is a plate or a blob rather than a drawing (an opaque white square with a logo, for example); a tonal version is thrown away when the icon is one flat colour. Reason: a hard silhouette destroys logos made of shading, and a solid square reads as a broken icon (maintainer decision, 2026-12-20).
22. **The icon picker** opens from the edit sheet's icon ([app-popup.md](app-popup.md) rule 23), for personal and work entries and for no private entry. It is a modal bottom sheet at full height with a search field at the top, the entry's current icon beside it, and from top to bottom:
    - three list items: "Automatic" (follow the rules above; this is what "Reset icon" does), "App icon" (ignore packs for this entry) and "Pick an image";
    - then, per installed icon pack, a section with the pack's name and a grid of its drawables, in the pack's own category order. A grid is used here because choosing a picture is the one place where looking beats a list.
23. Search matches the drawable name (case, underscores and hyphens ignored), the pack's label, and the shown names of the apps the drawable is mapped to ([icon-packs.md](icon-packs.md) rule 49), and filters while typing. Grid cells are 48 dp or larger, each named by its drawable name.
23a. **"Adjust icon"** opens from the edit sheet and from the picker, for personal and work entries. It works on the app's own icon and shows the result large and at once: a slider redraws the icon at every step while the thumb moves, without waiting for anything to be saved, and Thickness grows evenly from its first step. Themed icons offer what the glyph is made from (Automatic, Symbol only, Whole icon, Original colors), Invert, Size (50–150 %), Thickness and Background removal; original colours offer Invert and Contrast. Invert fills what was empty: a shape with a mark cut out becomes the mark, and a solid mark is cut out of a round badge. Each change is saved with the entry when it is made, a slider when it is let go, "Reset icon" returns every control to its default, and an app without changes follows the global icon settings. The global "Invert colors" switch works on both looks: it turns a themed glyph inside out the same way, including an app's own monochrome layer, and inverts original colours; an app whose own Invert is on is inverted back.
24. Choosing anything in the picker saves at once and returns to the edit sheet with the new icon shown. Back in the edit sheet cancels only an unsaved name; it never undoes a picker choice. "Reset icon" appears whenever the choice is not Automatic.
25. "Pick an image" opens the system photo picker for one image, with no storage permission. The result is copied into private storage as [icon-packs.md](icon-packs.md) rule 48 describes. If the picker is cancelled or the image cannot be read, the previous choice stays and a snackbar says "Couldn't use that image" for the second case.

### 2.5 Fonts

26. "Font" is a list picker that previews each option in its own typeface, name and summary: **Allo** (bundled, default), **Plus Jakarta Sans** (bundled), **System font** and, once one was added, the user's own font file.
27. The font applies to all of DastLauncher's own text: home, sheets, search and settings. Hosted widgets are drawn by their own apps and are not changed. A glyph missing from the chosen font is drawn from the system font, per character, so app names in any script stay readable.
28. Only the weight axis of a bundled variable font is used. The emphasised styles (the type notes in `docs/design/type-shape-motion.md`) pick heavier weights from the same family. With "System font" the same roles ask the family for those weights and take the nearest the family has.
29. **Choice:** bundled fonts, the system font, and one font file the user picks from the phone with "Add font file"; a file that is no usable font is refused before it is stored. Picking another font keeps the stored file offered in the list, so the user can compare and come back to it; only "Remove font file" deletes it, after a confirmation dialog with an error-coloured "Remove". Nothing is downloaded: no font catalogue and no theme catalogue either. Reason: the app has no network (the ban stays, decided 2026-12-12), and each bundled font has its licence recorded in `NOTICE`.
30. DastLauncher has no text-size setting. The system font scale is honoured at every size, and so is the system's bold-text option on Android 12 and later. Layouts hold at 200 %.
31. Changing the font redraws the sample pane and every open screen at once, without recreating the activity.

### 2.6 Clock style

32. "Clock style" is a grid of eight typographic styles, two to a row, each a live sample of the real time with its name under it. It changes only the clock on the first line of the glance header ([glance-header.md](glance-header.md) rule 3); the date, slot and search button are unchanged. The same grid opens from the header menu.
33. The eight styles, in grid order: **Default** (the device's time, one line), **Compact** (the same, a smaller step, for a minimal Home), **Bold two-line** (hours over minutes in the heaviest weight, the lines close but not touching), **Tonal two-line** (the same, with the minutes in a muted tone of the same ink), **Bold and light** (heavy hours, regular minutes, one line), **Spaced thin** (regular digits with open, even tracking), **Spelled out** (the hour and the minutes in words, the minutes muted) and **Divided** (hours and minutes either side of a hairline rule). Every style is in the system's 12-hour or 24-hour form, never shows seconds, keeps its digits in left-to-right order in every locale, and uses `onWallpaper` for the main digits and a fixed share of it for the muted ones.
34. The glance spec owns the step-down at large font scale. Every style obeys it, so digits never wrap.
35. **Choice:** typographic styles only, no analogue face and no clock designer. Reason: the glance spec keeps clock faces out of 1.0, and each face has to be readable, spoken and kept up to date. Typographic styles cost none of that. Eight styles, not a dozen: each one is meant to be one a person would keep, and the grid has no orphan tile. A style the app no longer offers, in settings or in an older backup, reads as Default: it never fails an import and never costs the file its other settings, and a retired style id is never reused.
36. The clock tap target and every other clock behaviour are unchanged by the style.

### 2.7 List density

37. "List density" is a connected button group: Compact, Comfortable (default), Spacious. It sets the minimum row height and the icon size:

| Density | Minimum row height | Icon size |
|---|---|---|
| Compact | 48 dp | 32 dp |
| Comfortable | 56 dp | 40 dp |
| Spacious | 64 dp | 48 dp |

38. These are design-system tokens, not values in feature code. Text size does not change with density. A row grows past its minimum when the font scale needs it. A row is never under 48 dp, so the touch target rule holds in Compact.
39. Density applies to favourite rows, folder members and rows in the app list. It does not apply to search results, settings, sheets, the rail or section headers. A notification Preview under a row ([notifications-and-media.md](notifications-and-media.md)) is shown at every density and adds its own line.
40. When "Show icons" is off the row keeps its minimum height, so switching icons on or off does not move the list.

### 2.8 Hand side

41. The setting is "Position" (Left, Right), default Right in every locale, in Settings > Alphabet rail. [settings-backup-onboarding.md](settings-backup-onboarding.md) rule 39 owns it. This section says what changes.
42. **Mirrored with Left:** the rail and its touch strip; the letter bubble; search results alignment; the action grid and placement of a sheet on wide windows ([app-popup.md](app-popup.md) rule 4); widget placement; the glance header's alignment ([glance-header.md](glance-header.md) rule 1); and the meaning of "toward the thumb side" in every gesture ([gestures.md](gestures.md)).
43. **Not mirrored:** settings and the setup guide; the system bars; the order of icon and label inside a row, which follows the language's layout direction; digits and times; the internals of hosted widgets.
44. Thumb side is a physical edge. It does not flip with the layout direction. With a right-to-left language and Right selected, the rail is on the physical right and the text in each row runs right to left.
45. The change is live: the sample pane and home move together. It needs no restart.

### 2.9 Wallpaper dim and text on the wallpaper

46. "Wallpaper dim" is a slider from 0 % to 80 % in steps of 5 %, default 25 %, with its value shown. It draws a black layer between the wallpaper and everything on home and in the app list. It stays under the overlay of the app list and search (home-and-rail.md rule 31). It is not drawn behind sheets or settings, which have their own scrims and surfaces. It does not recolour any role.
47. `onWallpaper` and `onWallpaperVariant` are one light or one dark pair, chosen as follows. The platform's dark-text hint decides first: no hint means light text. Then the dim is applied to the wallpaper's primary colour (blended toward black by the dim value), and if the chosen dark text now has less contrast against it than light text would, the pair switches to light. Dim can turn dark text light, never the other way, because dimming only darkens. With no wallpaper colours, the pair is light. The hint is about the whole picture, the reported colours are not: Android 12 and later put vivid colours first, so a black wallpaper with a yellow moth reports three yellows. Contrast against those colours therefore never overrides a missing hint, for the text or for the system bar icons over the bare wallpaper; light text that does not read on them raises the dim instead. With the hint it is the other way round: a pale wallpaper with a small dark green motif may report only the dark green. A reported colour on which black has under 5.5:1, the platform's own limit for a dark pixel, is such a motif and is left out; when nothing is left, the darkest picture the hint allows (mean luminance 0.7) stands in, so only the dim can turn dark text light.
48. Whatever the pair, a scrim sits behind a text region when its contrast against the dimmed wallpaper colour is under 4.5:1 (an adaptive scrim), and a fixed scrim sits there when the wallpaper reports no colours. The scrim is a theme treatment; screens do not set it. Opacity is computed in the theme.
49. The pair is recomputed when the wallpaper colours change, when the dim changes and when the window is first shown. Reading the colours can block, so it happens off the main thread. Until the first answer arrives, the fixed scrim and light text are used, and the swap, when it comes, is a crossfade (an instant swap under reduced motion).
50. These roles follow the wallpaper, not the theme. Dark theme with a bright wallpaper keeps dark text on home.
51. **A global hint cannot vouch for a region.** The platform's wallpaper colours are computed for the whole picture and are at most a primary, a secondary and a tertiary colour, so a wallpaper that is dark overall can have a bright patch behind the favourites, and rules 47–48 would pick light text with no scrim. The wallpaper's pixels cannot be read to check (`getDrawable` throws a `SecurityException` from Android 14 unless the app has all-files access, which the plan rules out). So the text zones, which are the favourites block, the glance header and the notification previews, always keep a **minimum scrim** behind the text even when rule 48 computes none; the glance and favourites zones use a soft edge (a gradient that fades out beyond the text) so that it reads as shading and not as a box. The minimum is a theme token chosen in the M2 audit on worst-case wallpapers (a near-white patch behind favourites under light text, a near-black patch under dark text) and recorded in design/color.md; its alpha is computed in the theme and never set by a screen. A text shadow may be added for icons and glyphs, but it is not counted towards the 4.5:1 floor, because contrast is measured against the scrimmed backdrop. "Wallpaper dim" (rule 46) stays the user's own way to darken further.

### 2.10 Choices made

| Choice | Instead of | Why |
|---|---|---|
| Everything free | A paid tier, as Niagara has | The plan's decision; features are the point |
| Theme is System, Light or Dark | A mode that follows the wallpaper | One source of truth; no flipping when a wallpaper changes |
| Wallpaper accent uses the platform scheme on API 31+ | Our own extraction everywhere | Matches the rest of the phone; one path for seeds below 31 |
| Presets are named seeds | Hand-picked tonal palettes | One generator, so contrast is guaranteed |
| Typographic clock styles | A clock designer or face gallery | Out of scope in the glance spec; no new accessibility work |
| Bundled fonts, the system font and one checked font file from the phone | Downloading fonts, a font catalogue | Offline, safe and licensed |
| Three densities with a 48 dp floor | A free row-height slider | The touch target rule cannot be broken |
| Sample pane built from real composables | A static screenshot | It cannot drift from the real screen |
| Icon packs defer to icon-packs.md | A second description here | One owner for the rules |

## 3. States

| State | What shows | Way out |
|---|---|---|
| Wallpaper colours still loading | Fixed scrim and light text on home; accent from the last known scheme | They arrive; the change is a crossfade |
| Wallpaper reports no colours | Fixed scrim; Wallpaper accent uses the first preset below API 31 | Choose Preset or Custom |
| Dynamic colour missing on a phone that should have it | The Wallpaper source uses the seed path | None needed |
| Hex field invalid | Inline error under the field; value not saved | Fix or cancel |
| Sample pane cannot show the wallpaper | The pane uses a neutral surface and its label says "Sample" | None; settings still work |
| Chosen font cannot be loaded | The system font is used and settings shows the row as "System font" | Choose another |
| Font scale at 200 % | Pane collapses to "Show sample"; button groups become list pickers | Open the sample |
| No icon pack installed | See [icon-packs.md](icon-packs.md) states | Install one; DastLauncher does not offer a store link |
| Image decode failed | Snackbar "Couldn't use that image"; previous choice stays | Pick another |
| Settings save failed | Value reverts; snackbar | Try again |

## 4. Settings

Defaults here win over the table in [settings-backup-onboarding.md](settings-backup-onboarding.md) section 4. Rows marked "new" are not in that table and need adding there.

| Section | Setting | Control | Default |
|---|---|---|---|
| Theme and wallpaper | Theme | Button group: System, Light, Dark | System |
| Theme and wallpaper | Black background in dark theme | Switch | Off |
| Theme and wallpaper | Wallpaper dim | Slider, 0–80 %, step 5 | 25 % |
| Text and language | Font | List picker | Roboto Flex |
| Clock and header | Clock style (new) | Grid of eight typographic samples (rules 32–35) | Default |
| Theme and wallpaper | List density (new) | Button group: Compact, Comfortable, Spacious | Comfortable |
| Icons | Icon pack, Icon shape | As [icon-packs.md](icon-packs.md) | Material You, System |
| Alphabet rail | Position | Button group: Left, Right | Right |

"Reset this section" on Appearance returns every Appearance row to its default and leaves per-app icon choices alone, as [settings-backup-onboarding.md](settings-backup-onboarding.md) rules 41–42 say. The same action on Home resets Thumb side.

Settings search finds the rows by their titles and these hidden synonyms: dark mode, night mode, amoled, pitch black, oled (Black background); brightness, darken (Wallpaper dim); typeface, text, letters (Font); time, clock face, digits (Clock style); compact, spacing, rows, size (List density); left-handed, lefty, mirror, handedness (Thumb side); icon theme, monochrome (Material You in Icon pack). A search for "custom colour" opens Appearance and highlights Accent source.

## 5. Accessibility

- **TalkBack.** Every row reads title, value and state. The Wallpaper dim slider reads its percentage and moves in steps with the standard increase and decrease actions. The sample pane is one described element (rule 4). The icon picker's cells read the drawable name, and its sections are headings. In "Adjust icon" the sources are one radio group, each slider is one focus stop that reads its name and its value with the unit ("Size, 100 %"), and the large icon is silent, because the controls under it say what changes. Changes to theme, font, density and thumb side are announced by the control's new value, not by describing the whole screen.
- **Switch Access.** Every control works without dragging: the slider has increase and decrease, and an icon source is one selectable row ([icon-packs.md](icon-packs.md)).
- **Large text.** Rows wrap. Button groups whose labels do not fit become list pickers. The sample pane becomes "Show sample" (rule 5). Density never reduces a row below what the text needs.
- **Reduced motion.** The sample pane, theme changes, font changes and icon changes swap with no transition. The wallpaper text pair swaps instantly.
- **RTL.** Settings follow the layout direction and are not mirrored by thumb side. Home keeps the thumb side physical (rule 44). Clock digits stay left to right.
- **Contrast and state.** Every accent keeps 4.5:1 (rule 17). The selected theme, source, style and density are shown by shape and label as well as colour.
- **Keyboard.** Tab moves through the rows, Enter opens a picker, arrow keys move inside it, Esc closes it. The slider takes arrow keys.

## 6. Platform notes

Checked against developer.android.com on 2026-12-12.

| Need | Public API | API level |
|---|---|---|
| Platform dynamic colour | Compose Material 3 dynamic colour schemes; the Material 3 in Compose guide says dynamic colour is available on Android 12 and above | 31 |
| Wallpaper colours | `WallpaperManager.getWallpaperColors(int)`, `WallpaperColors.getPrimaryColor()`, `HINT_SUPPORTS_DARK_TEXT` | 27 |
| Wallpaper colour changes | `WallpaperManager.addOnColorsChangedListener` | 27 |
| Dark-theme hint | `WallpaperColors.HINT_SUPPORTS_DARK_THEME`. Not used: the theme does not follow the wallpaper (rule 8) | 31 |
| System contrast | `UiModeManager.getContrast()` | 34 |
| Bold text | `Configuration.fontWeightAdjustment` | 31 |
| Variable fonts | Compose `FontVariation` with a variable font file; the Compose fonts guide says variable fonts need Android 8.0 or later | 26 |
| Device icon mask | `AdaptiveIconDrawable.getIconMask()` | 26 |
| Monochrome layer | `AdaptiveIconDrawable.getMonochrome()`, may be null | 33 |
| Pick one image without a permission | The Jetpack photo-picker contract, which uses the system picker when present and falls back to `ACTION_OPEN_DOCUMENT`; since Activity 1.10 it no longer delegates to Google Play services | Fallback works on API 19+ |
| Wallpaper behind a window | Window theme attribute `windowShowWallpaper` | 1 |

- `getWallpaperColors` returns null while colours are still being processed and for live wallpapers that do not compute colours. The reference warns that the call goes through IPC and can block, so it must not run on the main thread. Confirmed (rules 11, 49).
- The adaptive-icon guide gives 108 dp layers with a 66 dp safe zone and says a themed icon is shown only if the user enabled it, the launcher supports it and the app has a monochrome layer. It also says Android 16 QPR 2 themes apps without one. How a launcher can read that glyph is covered in [icon-packs.md](icon-packs.md) section 6. Confirmed.
- Icon-pack intent signatures and package visibility are in [icon-packs.md](icon-packs.md) section 6 and are not repeated here.
- **Not confirmed in official documentation:** that the platform's dynamic palette follows the user's contrast setting (rule 16); that a transparent cut-out in the settings window shows the real wallpaper in every case (rule 4), to be tried on the emulator and on the maintainer's phone in M3; whether some phone makers ship Android 12 or later without dynamic colour (rule 11 handles it by falling back to the seed path); the licence text and size of the subsetted bundled fonts (open question 1).

## 7. Data

- **DataStore (settings):** theme, black switch, wallpaper dim, font, clock style, list density, thumb side. The icon rows are stored as [icon-packs.md](icon-packs.md) section 7 says.
- **Room and private files:** per-app icon choices and picked images, owned by [icon-packs.md](icon-packs.md) and [app-index-and-profiles.md](app-index-and-profiles.md). Nothing about a Private Space entry is stored.
- **Memory only:** the current wallpaper colours and the on-wallpaper pair, the generated scheme, the sample pane's state.
- **Bundled resources:** the two font files, with their licences in `NOTICE`.
- **Backup export:** every DataStore value above, by stable names. Not exported: the wallpaper, wallpaper colours, font files, generated schemes, picked images ([icon-packs.md](icon-packs.md) rule 65). On import an unknown font, style, density or source name falls back to its default and is listed in the report, and a custom accent that is not a valid colour becomes the first preset.

## 8. Acceptance criteria

1. Opening Appearance, App list and rail, or Home shows the sample pane over the real wallpaper; a screenshot test confirms it contains a clock, three rows, a rail with C selected and a surface strip.
2. Changing Theme, Font, Clock style, List density, Icon shape or Thumb side redraws the pane in the same frame; a screenshot test of each change shows the new state with no intermediate frame.
3. With the emulator's night mode switched on and off, "System" follows within 1 s; Light and Dark ignore it.
4. With Dark and Black on, a screenshot has `surface` and `background` at pure black and a sheet visibly lighter; `onSurface` against `surface` is at least 4.5:1. With the effective theme light, the switch changes nothing.
5. A unit test generates a scheme for every preset, for light, dark and black, at the three contrast levels, and checks every `on*` role against its container at 4.5:1 or better.
6. On API 33 with Wallpaper selected, `primary` equals the platform dynamic colour; on API 29 it equals the generator's output for the fake wallpaper's primary colour; with a null wallpaper-colour answer on API 29 it equals the first preset.
7. Changing the wallpaper on the emulator updates the accent within 2 s while home is visible.
8. A backup from 0.1.0 with `accent_source` set to `custom` restores without an error and the launcher keeps the wallpaper's colours.
9. A table test of the on-wallpaper pair covers: a light wallpaper with the dark-text hint at 0 % dim gives dark text; the same wallpaper at 60 % dim gives light text; a dark wallpaper gives light text at every dim; so do vivid colours without the hint; a null colour gives light text and a fixed scrim; dimming never turns light text dark.
10. At 80 % dim a screenshot pixel on bare wallpaper is 80 % darker than at 0 %; rows and widgets are not dimmed; a sheet's own scrim is unchanged.
11. The three fonts render differently in a screenshot of the same sample; with a system font, a font scale of 2.0 and bold text on, no label in the sample is truncated; a glyph from a script the bundled fonts lack (for example Japanese) still draws.
12. A manifest test shows no `INTERNET` permission, and the font list has exactly two bundled files, the system font and, once added, the user's own file.
13. The one-line clock styles stay on one line at font scale 2.0 on a 360 dp wide window, the two-line styles on two; "Bold and light" uses a heavier weight for the hour than for the minutes; the digits read left to right in an Arabic locale.
14. Density measured on rows gives minimum heights of 48, 56 and 64 dp at font scale 1.0 and never under 48 dp; a row grows at font scale 2.0; search results, the rail and sheets are unchanged by the setting.
15. With Left selected, the rail strip and letter bubble are on the physical left, the favourites stay left-aligned (rows start after the strip), and "toward the thumb side" in a gesture test means leftward; with a right-to-left locale and Right selected, the rail is on the physical right.
16. The icon picker opens from the edit sheet for a work entry, shows "Automatic", "App icon", "Pick an image" and one section per installed pack, and is absent for a Private Space entry. Choosing a drawable saves at once and Back in the edit sheet does not undo it; "Reset icon" returns the entry to Automatic.
17. "Pick an image" with the fake picker copies the image to private storage, and a cancelled picker changes nothing; the manifest has no storage permission.
18. Settings search for "amoled", "typeface", "clock face", "compact", and "left-handed" finds Black background, Font, Clock style, List density and Thumb side.
19. "Reset this section" on Appearance restores every default in section 4 and keeps per-app icon choices.
20. An export contains the section 7 values and no wallpaper, font file, scheme or picked image; an import with an unknown font name falls back to Roboto Flex and lists it.
21. With TalkBack on, every control in section 4 can be read and changed; with Switch Access, the slider can be operated without dragging.
22. At font scale 2.0 the pane shows "Show sample", the Theme group is a list picker, and nothing is clipped; screenshot tests of Appearance pass in light, dark, black, 200 % font, RTL and Left thumb side.
23. Screenshot tests with a mostly dark wallpaper that has a near-white patch behind the favourites, and the mirror case, show the text at 4.5:1 or better against the pixels behind it, measured in the test, with the hint reporting "no scrim needed" (rule 51).

## 9. Out of scope for 1.0

A theme store or catalogue, whether downloaded or bundled as a feed, sharing or importing theme files; paid or locked options; downloaded fonts, more than one imported font file; a text-size slider; analogue clocks, clock faces and a clock designer; a theme that follows the wallpaper's brightness or a schedule; per-app colours or themes; wallpaper blur and a wallpaper picker; custom icon shapes and per-app shapes; generated monochrome icons; icon sizes or label sizes set apart from density; a free row-height slider; scheme style pickers; sound and haptic themes.

## 10. Open questions

1. **Bundled fonts.** Roboto Flex and Atkinson Hyperlegible Next are both published under the SIL Open Font Licence, but this has not been read in their repositories, and the size after subsetting is not measured. *Recommended:* keep both, subset to Latin, Latin Extended, Cyrillic and Greek, aim for under 700 KB together, record both licences in `NOTICE` and confirm before M7.
2. **A theme that follows the wallpaper.** Niagara offers "device plus wallpaper". *Recommended:* not in 1.0 (rule 8). Revisit only if testing shows users asking for it.
3. **Contrast setting and the dynamic palette.** The documentation gives `getContrast()` but does not say whether the platform's palette follows it. *Recommended:* promise it for seed schemes only, and test on an Android 14 and an Android 17 emulator in M7.
4. **Wallpaper cut-out in settings.** The sample pane relies on a transparent window region. *Recommended:* ship it; if the maintainer's phone or the emulator shows it black or blank, fall back to a neutral surface labelled "Sample", as section 3 says.
5. **Presets.** The eight hues are chosen by arithmetic, not by eye. *Recommended:* the maintainer judges them on the test phone in M7 and moves any hue that looks too close to a neighbour.
