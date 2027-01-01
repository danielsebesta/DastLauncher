# Customization: theme, color, icons, fonts, clock and hand side

This spec follows the template and vocabulary in [README.md](README.md).

Sources:

- the specs [settings-backup-onboarding.md](settings-backup-onboarding.md), [app-index-and-profiles.md](app-index-and-profiles.md), [glance-header.md](glance-header.md), [app-popup.md](app-popup.md) and [icon-packs.md](icon-packs.md);
- official Android documentation (section 6 says what was confirmed).

Everything here is free.

## 1. Purpose

The user makes DastLauncher look and fit the way they want. Theme, text on the wallpaper, icons, font, clock and hand side are all one tap from Settings. They take effect at once. Nothing needs the network, a file import or a restart.

## 2. Behavior

Words used in this spec:

- **Seed:** the single color from which a color scheme is generated.
- **Effective theme:** light or dark after "System" is resolved.
- **Wallpaper colors:** what the platform reports for the system wallpaper.

### 2.1 Where it lives

1. The rows of this spec are in these pages of Settings:
   - Theme & wallpaper: Theme, Pure black, Wallpaper dim, and Icon size and spacing.
   - Icons: icon style, icon packs, Icon shape, Contrast and Invert colors.
   - Text & language: Font, Font size and Language ([settings-backup-onboarding.md](settings-backup-onboarding.md)).
   - Clock & header: Clock style.
   - Alphabet rail: Position (the hand side, rule 41).
2. Only Wallpaper dim has a live sample above its control, a small one with three app rows. A sample of the whole home (rules 2 to 5) is not built yet (section 9).

### 2.2 Theme

6. "Theme" is a connected button group: System (default), Light, Dark. System follows the platform's night mode and changes within 1 s of the system switching. Battery Saver also makes it dark. At 200 % font scale, the group becomes a list picker.
7. "Pure black" is a separate switch next to the theme, independent of it. Its default is Off.
   - It has an effect only while the effective theme is dark. Its supporting line says "For dark theme", and it is inactive while the theme is Light.
   - An earlier version had it as a fourth theme. That stored value is read as Dark with the switch on.
   - When on, the theme generator makes `background`, `surface`, `surfaceDim` and `surfaceContainerLowest` pure black. The other container roles keep their dark values, so sheets and the search field still stand out from black.
   - Text on every surface stays at or above 4.5:1.
   - Feature screens never read the switch.
8. **Choice:** the theme is System, Light or Dark and nothing else. It does not follow the wallpaper. Reason: the system's own dark mode is one source of truth that the user already controls, and a launcher whose sheets change between light and dark because the wallpaper changed would surprise the user. Wallpaper brightness affects only the text on home (section 2.9).
9. Home does not use the theme's surface roles. Text and icons on the wallpaper use `onWallpaper` and `onWallpaperVariant` (section 2.9). Sheets, search, dialogs and settings follow the effective theme.

### 2.3 Accent color

10. **Choice:** color always comes from the wallpaper. There is no accent setting, no preset catalog and no Themes page. Reason: a launcher with one Material 3 Expressive look that follows the wallpaper looks right with no setup, and static presets do not fit well with either the wallpaper or the expressive look. The user can still choose the theme (rules 6–7), the icon shape and style, and the clock.
11. **Wallpaper** colors depend on the Android version:
    - On Android 12 and later (API 31+), DastLauncher uses the platform's dynamic color scheme. So it follows the colors that the system derived, including a basic color that the user picked in the system wallpaper settings. The row says so.
    - At standard and reduced contrast, the accent container pairs (`primaryContainer`, `secondaryContainer`, `tertiaryContainer` and their `on*` roles) are rebuilt from the platform's tone 30 and tone 90 accent shades. Reason: from API 36, the platform scheme follows the 2025 color spec, whose dark containers are bright mid tones with black content, which turns every plate and the Dast Button into a filled button. At medium and high contrast, the platform's own containers stay.
    - On API 29–30, there is no platform scheme. The seed is the wallpaper's primary color, put through the seed generator.
    - When the platform reports no wallpaper colors (some live wallpapers), the seed is one built-in default seed from the design-system module. Nothing in the UI names it.
12. Retired: preset accents. A backup or stored setting from 0.1.0 that names an accent source, a preset or a custom color is restored without an error. The accent keys are ignored, and color follows the wallpaper.
13. Retired: custom accents and the color picker sheet.
14. One scheme style is used for every seed (the generator's default tonal style). There is no style picker. **Choice:** no style picker. Reason: nobody can tell what "vibrant" or "fidelity" will do before trying it, and no setting ships unless the user can feel the change.
15. The `error` roles stay fixed with every source, as the Material color-roles page says for dynamic color.
16. On Android 14 and later (API 34+), the system contrast setting (standard, medium, high) applies to seed schemes: the generator receives the matching contrast level. It is not documented whether the platform's dynamic palette follows the same setting (section 6), so this is not promised.
17. Every generated scheme keeps each `on*` role at 4.5:1 or better against its own container. This applies to every seed, in light and dark, with and without the black switch, at every contrast level. A scheme that cannot do this is a bug, not a user problem.
18. Wallpaper colors are read again when the wallpaper changes, and the accent follows within 2 s while DastLauncher is visible.

### 2.4 Icons

[icon-packs.md](icon-packs.md) defines how an icon is chosen: discovery of installed packs, the order in which packs and the platform icon are tried, calendar icons, shapes and plates, themed monochrome icons, the per-app override, profile rules, and what a backup contains. This spec defines where the controls are, and the icon picker. Where the two overlap, [icon-packs.md](icon-packs.md) wins.

19. The two Appearance rows are the ones defined in that spec, with its defaults.
    - Icon style or an icon pack: one choice from two lists. The default is Material You.
    - "Icon shape": a list picker with System, Circle, Squircle, Rounded square, Square and Teardrop, then the six expressive shapes: Cookie 4, Cookie 7, Clover 4, Arch, Soft burst, Pebble. The default is System.
20. **Icons are themed by default**.
    - "Icon style" offers two looks: "Material You", where every icon is a glyph in the wallpaper's colors on a plate, and "Default", where every app shows its own icon in the chosen shape.
    - With wallpaper colors, on API 33+, the glyph is the app's monochrome layer. Where an app has none, DastLauncher creates one from its icon (rule 21a). Listed shortcut rows are drawn the same way.
    - Two choices of the user stay as they are: an ordinary icon pack keeps its own art ([icon-packs.md](icon-packs.md) rule 43), and one app can be set back to its color icon in the icon picker.
21. Plate color:
    - A plate behind a single-layer icon uses `surfaceContainerHighest`.
    - A plate behind a themed glyph uses `secondaryContainer`, with the glyph in `onSecondaryContainer`. This is the least prominent accent container, so themed icons look like a light tint, not like filled buttons.
    - Every container pair is tonal: tone 30 under tone 90 content in the dark theme, tone 90 under tone 30 in the light theme, also with wallpaper color (rule 11).
    - [icon-packs.md](icon-packs.md) rule 34 decides whether a pack's own bitmap gets a plate.
21a. **Icons without a monochrome layer.** DastLauncher tries these, in order:
    1. The app's own monochrome layer.
    2. A glyph lifted from a foreground with a transparent edge, cropped to its drawing and scaled to the shared glyph size.
    3. A glyph lifted from the whole icon, by removing the plate flood-filled in from its edges:
       - a translucent rim or drop shadow around the plate is cleared;
       - a plate with a smooth gradient is matched by a planar color fit;
       - when the edge has two colors and removing both leaves almost nothing, only the dominant one is removed;
       - a plate left inside a plate is peeled once more;
       - a legacy icon with a transparent margin, whose own shape is a plate, goes through this too.
    4. A **tonal** version of the whole icon (duotone): its lightness is measured against the plate's, so the drawing keeps its shading and detail and is drawn in the glyph color on the themed plate.
    5. A Material symbol for the app's category.

    Further rules:

    - A closed area in the color of the plate, such as the hole of an O, is removed like the plate. The haze that a gradient plate leaves behind is removed too.
    - When less than 4.5 % of the plate is left, the drawing covered the whole icon, and the tonal version is used.
    - A lifted glyph is discarded when it covers almost nothing, or when it fills more than 82 % of its own bounding box. In the second case it is a plate or a blob, not a drawing (for example, an opaque white square with a logo).
    - A tonal version is discarded when the icon is one flat color.

    Reason: a hard silhouette destroys logos made of shading, and a solid square looks like a broken icon.
22. **The icon picker** opens from the icon in the edit sheet ([app-popup.md](app-popup.md) rule 23), for personal and work entries and not for any private entry. It is a page of the edit sheet, with the entry's current icon at the top. From top to bottom it has:
    - "System default", which uses the chosen source ("Reset icon" does the same);
    - "Adjust icon" (rule 23a);
    - "Icon packs": one row per installed pack, with a preview of the drawable that the row gives;
    - "Monogram": one or two letters.
23. Not built yet: search in the picker (section 9).
23a. **"Adjust icon"** opens from the edit sheet and from the picker, for personal and work entries.
    - It works on the app's own icon and shows the result large and at once. A slider redraws the icon at every step while the thumb moves, without waiting for anything to be saved. Thickness grows evenly from its first step.
    - Themed icons offer what the glyph is made from (Automatic, Symbol only, Whole icon, Original colors), Invert, Size (50–150 %), Thickness and Background removal. Original colors offer Invert and Contrast.
    - Invert fills what was empty: a shape with a mark cut out becomes the mark, and a solid mark is cut out of a round badge.
    - Each change is saved with the entry when it is made. A slider is saved when the user lets go.
    - "Reset icon" returns every control to its default. An app without changes follows the global icon settings.
    - The global "Invert colors" switch works on both looks. It turns a themed glyph inside out in the same way, including an app's own monochrome layer, and it inverts original colors. An app whose own Invert is on is inverted back.
24. Choosing anything in the picker saves at once and returns to the edit sheet, which shows the new icon. Back in the edit sheet cancels only an unsaved name. It never undoes a picker choice. "Reset icon" appears whenever the choice is not "System default".
25. Not built yet: a picture from the phone as an icon (section 9).

### 2.5 Fonts

26. "Font" is a list picker that shows each option in its own typeface, with a name and summary: **Allo** (bundled, default), **Plus Jakarta Sans** (bundled), **System font** and, after one was added, the user's own font file.
27. The font applies to all of DastLauncher's own text: home, sheets, search and settings. Hosted widgets are drawn by their own apps and are not changed. A glyph that the chosen font does not have is drawn from the system font, per character, so app names in any script stay readable. Allo has Latin letters, Czech included, and Cyrillic, but no Greek. Plus Jakarta Sans has Latin letters only.
28. The bundled fonts are variable fonts. Every text style takes one of these settings:

    | Text | Weight | Allo optical size | Allo roundness | Digits |
    |---|---|---|---|---|
    | Display styles, large and medium headlines and every emphasized headline, such as the clock | 600 | 32 | 90 | Same width |
    | The heavy clock styles | 800 | 32 | 90 | Same width |
    | Small headlines | 500 | 14 | 50 | Same width |
    | Titles and labels, such as app names | 500 | 14 | 50 | As drawn |
    | Body text, such as previews and descriptions | 400 | 14 | 50 | As drawn |

    Plus Jakarta Sans has only the weight axis. Other emphasized styles have the same weight as the plain ones. With "System font", the Material 3 type scale is used as it is, and the system takes the nearest weight that the font has.
29. **Choice:** bundled fonts, the system font, and one font file that the user picks from the phone with "Add font file".
    - A file that is not a usable font is refused before it is stored.
    - Picking another font keeps the stored file in the list, so the user can compare and come back to it.
    - Only "Remove font file" deletes it, after a confirmation dialog with an error-colored "Remove".
    - Nothing is downloaded: there is no font catalog and no theme catalog either.

    Reason: the app has no network access, and each bundled font has its license recorded in `NOTICE`.
30. "Font size" (Small, Default, Large, Larger) scales DastLauncher's own text by 0.875, 1, 1.125 or 1.25 on top of the system font scale. The system font scale is honored at every size, and so is the system's bold-text option on Android 12 and later. Layouts work at 200 %.
31. Changing the font redraws every open screen at once, without recreating the activity.

### 2.6 Clock style

32. "Clock style" is a grid of eleven styles, two per row. Each is a live sample of the real time with its name under it. It changes only the clock on the first line of the glance header ([glance-header.md](glance-header.md) rule 3). The date and the lines under it do not change. The same grid opens from the header menu and from Settings. For Dot matrix it also shows that style's options.
33. The eleven styles, in grid order. The four with a character of their own come right after Default:
    - **Default:** the device's time, one line.
    - **Dot matrix:** a grid of lit dots ([glance-header.md](glance-header.md) rule 3).
    - **Segments:** slanted seven-segment digits, like a digital watch. The segments that are off stay faintly visible (12 % of the ink). On a minute change, only the segments that differ fade; reduced motion swaps them at once.
    - **Stripes:** heavy digits cut by thin, even horizontal lines, like an old screen.
    - **Rings:** the hours and the minutes in two rings. The arc of the left ring shows how much of the twelve hours has passed, the right one how much of the hour. When the width is short, the rings shrink instead of wrapping.
    - **Bold two-line:** hours over minutes in the heaviest weight, with the lines close but not touching.
    - **Tonal two-line:** the same, with the minutes in a muted tone of the same ink.
    - **Bold and light:** heavy hours, regular minutes, one line.
    - **Spaced thin:** regular digits with open, even tracking.
    - **Divided:** hours and minutes on either side of a hairline rule.
    - **Compact:** one step smaller than Default, for a minimal Home.

    Every style uses the system's 12-hour or 24-hour format, keeps its digits in left-to-right order in every locale, and uses `onWallpaper` for the main digits and a fixed share of it for the muted ones. Only Dot matrix can show seconds, as an option that is off by default.
34. The glance spec defines the step-down at large font scale. Every style follows it, so digits never wrap.
35. **Choice:** no analog face and no clock designer. Every style shows the time in digits, in one ink, without a container, so each one stays readable and spoken. "Spelled out", the time in words, was retired in 0.2.0. A style that the app no longer offers, in settings or in an older backup, is read as Default. It never makes an import fail and never makes the file lose its other settings. A retired style ID is never reused.
36. The clock tap target and every other clock behavior are the same in every style.

### 2.7 Icon size and spacing

36a. The top bar of the page can undo the most recent change during the settings session. An external change invalidates a stale undo. The preview uses visible personal apps and updates as the selection changes.
37. "Icon size and spacing" is a connected button group with Compact, Default and Spacious. It sets the minimum row height and the icon size:

| Density | Minimum row height | Icon size |
|---|---|---|
| Compact | 48 dp | 32 dp |
| Default | 56 dp | 40 dp |
| Spacious | 64 dp | 48 dp |

38. These are design-system tokens, not values in feature code. Text size does not change with density. A row grows past its minimum when the font scale needs it. A row is never under 48 dp, so the touch target rule also applies in Compact.
39. Density applies to favorite rows, folder members and rows in the app list. It does not apply to search results, settings, sheets, the rail or section headers. A notification Preview under a row ([notifications-and-media.md](notifications-and-media.md)) is shown at every density and adds its own line.
40. When "Show icons" is off, the row keeps its minimum height, so turning icons on or off does not move the list.

### 2.8 Hand side

41. The setting is "Position" (Left, Right), in Settings > Alphabet rail. The default is Right in every locale. [settings-backup-onboarding.md](settings-backup-onboarding.md) rule 39 defines it. This section says what changes.
42. **Mirrored with Left:**
    - the rail and its touch strip;
    - the letter bubble;
    - the Dast Button;
    - the side on which the rows, the header and the widgets on Home leave room for the strip;
    - the placement of a sheet on wide windows ([app-popup.md](app-popup.md) rule 4);
    - the meaning of "toward the thumb side" in every gesture ([gestures.md](gestures.md)).
43. **Not mirrored:** the alignment of the rows and the glance header, which follows the language ([home-and-rail.md](home-and-rail.md) rule 6); search results; the Row popup and the Folder sheet, which are centered; the action grid; settings and the setup guide; the system bars; the order of icon and label inside a row, which follows the language's layout direction; digits and times; the inside of hosted widgets.
44. Thumb side is a physical edge. It does not flip with the layout direction. With a right-to-left language and Right selected, the rail is on the physical right and the text in each row runs from right to left.
45. The change is live. No restart is needed.

### 2.9 Wallpaper dim and text on the wallpaper

46. "Wallpaper dim" is a slider from 0 % to 80 % in steps of 5 %, default 25 %, with its value shown. The sample updates while dragging. The choice is saved on release.
    - It draws a black layer between the wallpaper and everything on home and in the app list.
    - It stays under the overlay of the app list and search (home-and-rail.md rule 31).
    - It is not drawn behind sheets or settings, which have their own scrims and surfaces.
    - It does not recolor any role.
47. `onWallpaper` and `onWallpaperVariant` are one light pair or one dark pair, chosen as follows:
    1. The platform's dark-text hint decides first. No hint means light text.
    2. Then the dim is applied to the wallpaper's primary color (blended toward black by the dim value). If the chosen dark text now has less contrast against it than light text would, the pair changes to light. Dim can turn dark text light, never the other way, because dimming only darkens.
    3. With no wallpaper colors, the pair is light.

    How the reported colors relate to the hint:

    - The hint is about the whole picture. The reported colors are not: Android 12 and later put vivid colors first, so a black wallpaper with a yellow moth reports three yellows.
    - So contrast against these colors never overrides a missing hint, for the text or for the system bar icons over the bare wallpaper. If light text does not read well on them, the dim is raised instead.
    - With the hint, it is the other way around: a pale wallpaper with a small dark green motif may report only the dark green. A reported color on which black has under 5.5:1 (the platform's own limit for a dark pixel) is such a motif and is left out. When no color is left, the darkest picture that the hint allows (mean luminance 0.7) is used instead, so only the dim can turn dark text light.
48. A scrim sits behind a text region, with either pair, in these cases:
    - an adaptive scrim, when the region's contrast against the dimmed wallpaper color is under 4.5:1;
    - a fixed scrim, when the wallpaper reports no colors.

    The scrim is a theme treatment. Screens do not set it. The theme computes its opacity.
49. The pair is computed again when the wallpaper colors change, when the dim changes and when the window is first shown. Reading the colors can block, so it happens off the main thread. Until the first answer arrives, the fixed scrim and light text are used. When the answer comes, the change is a crossfade (an instant change with reduced motion).
50. These roles follow the wallpaper, not the theme. Dark theme with a bright wallpaper keeps dark text on home.
51. **A global hint does not describe every region.** The platform computes the wallpaper colors for the whole picture, and they are at most a primary, a secondary and a tertiary color. So a wallpaper that is dark overall can have a bright patch behind the favorites, and rules 47–48 would pick light text with no scrim. The wallpaper's pixels cannot be read to check this (from Android 14, `getDrawable` throws a `SecurityException` unless the app has all-files access, which DastLauncher never asks for).
    - So the text zones (the favorites block, the glance header and the notification previews) always keep a **minimum scrim** behind the text, even when rule 48 computes none.
    - The glance and favorites zones use a soft edge (a gradient that fades out beyond the text), so that it looks like shading and not like a box.
    - The minimum is a theme token. It is chosen on worst-case wallpapers (a near-white patch behind favorites under light text, a near-black patch under dark text). The theme computes its alpha, and a screen never sets it.
    - A text shadow may be added for icons and glyphs, but it is not counted toward the 4.5:1 minimum, because contrast is measured against the background with the scrim.
    - "Wallpaper dim" (rule 46) stays the user's own way to make the wallpaper darker.

### 2.10 Pages, sheets, lists and snackbars

These rules apply on every surface of DastLauncher.

52. **Edge to edge.** Pages and sheets run to the bottom edge of the screen. Scrolling content passes under the gesture bar, and only the end of the content stays above it. A page or a sheet is never cut off in a line above the bar. Only the keyboard shortens it.
53. **Sheets** use `surfaceContainer` and 28 dp top corners.
    - The title is `titleLarge` and a heading. It is 16 dp from the sides and 12 dp below the drag handle, and the content starts 16 dp under it. A subtitle or a search field that belongs to the title sits closer.
    - The name in the header of the App sheet has the same style. The headers of the Shortcut sheet, the Row popup and the Folder sheet use `titleMedium`.
    - A sheet always leaves the way it came, also when an item in it was chosen: it slides down while the chosen action begins, and takes no touch on the way. Reason: a sheet that vanishes in one frame breaks the visible link between an action and its result.
54. **Grouped lists**, in Settings and in sheets, are columns of `surfaceContainerHigh` items with 2 dp between them. The first and the last item have 20 dp outer corners, and the inner corners are 4 dp. A single choice in such a list is a row with the radio button at its end.
55. **Snackbars** are 16 dp from the edges, at most 560 dp wide and have `large` corners. From 130 % font scale, the action is on its own line.
    - On Home, they sit above the Dast Button and the gesture bar.
    - In search, they sit between the results and the field.
    - In a sheet, they sit at its bottom, above the gesture bar. With the Row popup or the Folder sheet open, they sit at the bottom of the screen.

## 3. States

| State | What shows | Way out |
|---|---|---|
| Wallpaper colors still loading | Fixed scrim and light text on home; accent from the last known scheme | They arrive; the change is a crossfade |
| Wallpaper reports no colors | Fixed scrim; below API 31 color uses the built-in default seed | None needed |
| Dynamic color missing on a phone that should have it | Color uses the seed path | None needed |
| Chosen font cannot be loaded | The system font is used and settings shows the row as "System font" | Choose another |
| Font scale at 200 % | Button groups wrap or become list pickers | None needed |
| No icon pack installed | See [icon-packs.md](icon-packs.md) states | Install one; DastLauncher does not offer a store link |
| Settings save failed | Value reverts; snackbar | Try again |

## 4. Settings

The defaults here take priority over [settings-backup-onboarding.md](settings-backup-onboarding.md) section 4.

| Section | Setting | Control | Default |
|---|---|---|---|
| Theme & wallpaper | Theme | Button group: System, Light, Dark | System |
| Theme & wallpaper | Pure black | Switch | Off |
| Theme & wallpaper | Wallpaper dim | Slider, 0–80 %, step 5 | 25 % |
| Icons | Icon style and icon packs, Icon shape | As [icon-packs.md](icon-packs.md) | Material You, System |
| Icons | Contrast, Invert colors | Slider, switch | 0 %, Off |
| Text & language | Font | List picker | Allo |
| Text & language | Font size | List picker: Small, Default, Large, Larger | Default |
| Theme & wallpaper | Icon size and spacing | Button group: Compact, Default, Spacious | Default |
| Clock & header | Clock style | Grid of eleven live samples (rules 32–35) | Default |
| Alphabet rail | Position | Left, Right | Right |

"Reset all settings" returns every row to its default and does not change per-app icon choices, as [settings-backup-onboarding.md](settings-backup-onboarding.md) rule 41 says.

Settings search finds the rows by their titles and by hidden synonyms, for example: dark mode, night mode, amoled, oled (Pure black); brightness, darken (Wallpaper dim); typeface, text, letters (Font); time, clock face, digits (Clock style); left-handed, lefty, mirror, handedness (Position).

## 5. Accessibility

- **TalkBack.** Every row reads title, value and state. The Wallpaper dim slider reads its percentage and moves in steps with the standard increase and decrease actions. The icon picker's sections are headings. In "Adjust icon" the sources are one radio group, each slider is one focus stop that reads its name and its value with the unit ("Size, 100 %"), and the large icon is silent, because the controls under it say what changes. Changes to theme, font and position are announced by the control's new value, not by describing the whole screen.
- **Switch Access.** Every control works without dragging: the slider has increase and decrease, and an icon source is one selectable row ([icon-packs.md](icon-packs.md)).
- **Large text.** Rows wrap. Button groups whose labels do not fit become list pickers.
- **Reduced motion.** Theme changes, font changes and icon changes swap with no transition. The wallpaper text pair swaps instantly.
- **RTL.** Settings follow the layout direction and are not mirrored by thumb side. Home keeps the thumb side physical (rule 44). Clock digits stay left to right.
- **Contrast and state.** Every accent keeps 4.5:1 (rule 17). The selected theme, icon style and clock style are shown by shape and label as well as color.
- **Keyboard.** Tab moves through the rows, Enter opens a picker, arrow keys move inside it, Esc closes it. The slider takes arrow keys.

## 6. Platform notes

Checked against developer.android.com on 2026-12-12.

| Need | Public API | API level |
|---|---|---|
| Platform dynamic color | Compose Material 3 dynamic color schemes; the Material 3 in Compose guide says dynamic color is available on Android 12 and above | 31 |
| Wallpaper colors | `WallpaperManager.getWallpaperColors(int)`, `WallpaperColors.getPrimaryColor()`, `HINT_SUPPORTS_DARK_TEXT` | 27 |
| Wallpaper color changes | `WallpaperManager.addOnColorsChangedListener` | 27 |
| Dark-theme hint | `WallpaperColors.HINT_SUPPORTS_DARK_THEME`. Not used: the theme does not follow the wallpaper (rule 8) | 31 |
| System contrast | `UiModeManager.getContrast()` | 34 |
| Bold text | `Configuration.fontWeightAdjustment` | 31 |
| Variable fonts | Compose `FontVariation` with a variable font file; the Compose fonts guide says variable fonts need Android 8.0 or later | 26 |
| Device icon mask | `AdaptiveIconDrawable.getIconMask()` | 26 |
| Monochrome layer | `AdaptiveIconDrawable.getMonochrome()`, may be null | 33 |
| Pick one image without a permission | The Jetpack photo-picker contract, which uses the system picker when present and falls back to `ACTION_OPEN_DOCUMENT`; since Activity 1.10 it no longer delegates to Google Play services | Fallback works on API 19+ |
| Wallpaper behind a window | Window theme attribute `windowShowWallpaper` | 1 |

- `getWallpaperColors` returns null while colors are still being processed, and for live wallpapers that do not compute colors. The reference warns that the call uses IPC and can block, so it must not run on the main thread. Confirmed (rules 11, 49).
- The adaptive-icon guide gives 108 dp layers with a 66 dp safe zone. It says that a themed icon is shown only if the user turned it on, the launcher supports it and the app has a monochrome layer. It also says that Android 16 QPR 2 themes apps without one. [icon-packs.md](icon-packs.md) section 6 covers how a launcher can read that glyph. Confirmed.
- Icon-pack intent signatures and package visibility are in [icon-packs.md](icon-packs.md) section 6 and are not repeated here.
- **Not confirmed in official documentation:**
  - that the platform's dynamic palette follows the user's contrast setting (rule 16);
  - whether some phone makers ship Android 12 or later without dynamic color (rule 11 handles this by using the seed path).

## 7. Data

- **DataStore (settings):** theme, black switch, wallpaper dim, font, font size, clock style, icon size and spacing, position. The icon rows are stored as [icon-packs.md](icon-packs.md) section 7 says.
- **Room and private files:** per-app icon choices, owned by [icon-packs.md](icon-packs.md) and [app-index-and-profiles.md](app-index-and-profiles.md). Nothing about a Private Space entry is stored.
- **Memory only:** the current wallpaper colors and the on-wallpaper pair, and the generated scheme.
- **Bundled resources:** the two font files, with their licenses in `NOTICE`.
- **Backup export:** every DataStore value above, by stable names. Not exported: the wallpaper, wallpaper colors, font files, generated schemes. On import an unknown font, style or source name falls back to its default and is listed in the report, and a stored accent is ignored (rule 12).

## 8. Acceptance criteria

1. Not built yet: the live sample of home.
2. Changing Theme, Font, Font size, Clock style, Icon shape or Position takes effect at once, with no intermediate frame.
3. With the emulator's night mode switched on and off, "System" follows within 1 s; Light and Dark ignore it.
4. With Dark and Black on, a screenshot has `surface` and `background` at pure black and a sheet visibly lighter; `onSurface` against `surface` is at least 4.5:1. With the effective theme light, the switch changes nothing.
5. A unit test generates a scheme for the default seed, for light, dark and black, at the three contrast levels, and checks every `on*` role against its container at 4.5:1 or better.
6. On API 33, `primary` equals the platform dynamic color; on API 29 it equals the generator's output for the fake wallpaper's primary color; with a null wallpaper-color answer on API 29 it equals the output for the default seed.
7. Changing the wallpaper on the emulator updates the accent within 2 s while home is visible.
8. A backup from 0.1.0 with `accent_source` set to `custom` restores without an error and the launcher keeps the wallpaper's colors.
9. A table test of the on-wallpaper pair covers: a light wallpaper with the dark-text hint at 0 % dim gives dark text; the same wallpaper at 60 % dim gives light text; a dark wallpaper gives light text at every dim; so do vivid colors without the hint; a null color gives light text and a fixed scrim; dimming never turns light text dark.
10. At 80 % dim a screenshot pixel on bare wallpaper is 80 % darker than at 0 %; rows and widgets are not dimmed; a sheet's own scrim is unchanged.
11. The three fonts render differently in a screenshot of the same sample; with a system font, a font scale of 2.0 and bold text on, no label in the sample is truncated; a glyph from a script the bundled fonts lack (for example Japanese) still draws.
12. A manifest test shows no `INTERNET` permission, and the font list has exactly two bundled files, the system font and, once added, the user's own file.
13. The one-line clock styles stay on one line at font scale 2.0 on a 360 dp wide window, the two-line styles on two; "Bold and light" uses a heavier weight for the hour than for the minutes; the digits read left to right in an Arabic locale.
14. Rows measured with "Icon size and spacing" have minimum heights of 48, 56 and 64 dp at font scale 1.0 and never under 48 dp; a row grows at font scale 2.0; search results, the rail and sheets are unchanged by the setting.
15. With Left selected, the rail strip and letter bubble are on the physical left, the favorites stay left-aligned (rows start after the strip), and "toward the thumb side" in a gesture test means leftward; with a right-to-left locale and Right selected, the rail is on the physical right.
16. The icon picker opens from the edit sheet for a work entry, shows the parts of rule 22, and is absent for a Private Space entry. A choice saves at once and Back in the edit sheet does not undo it; "Reset icon" returns the entry to "System default".
17. Not built yet: a picture from the phone as an icon. The manifest has no storage permission.
18. Settings search for "amoled", "typeface", "clock face" and "left-handed" finds Pure black, Font, Clock style and Position.
19. "Reset all settings" restores every default in section 4 and keeps per-app icon choices.
20. An export contains the section 7 values and no wallpaper, font file or scheme; an import with an unknown font name falls back to Allo and lists it.
21. With TalkBack on, every control in section 4 can be read and changed; with Switch Access, the slider can be operated without dragging.
22. At font scale 2.0 nothing is clipped; screenshot tests of these pages pass in light, dark, black, 200 % font, RTL and Left thumb side.
23. Screenshot tests with a mostly dark wallpaper that has a near-white patch behind the favorites, and the mirror case, show the text at 4.5:1 or better against the pixels behind it, measured in the test, with the hint reporting "no scrim needed" (rule 51).

## 9. Out of scope for 1.0

- a theme store or catalog, whether downloaded or bundled as a feed, sharing or importing theme files;
- paid or locked options;
- downloaded fonts, more than one imported font file;
- analog clocks, clock faces and a clock designer;
- a theme that follows the wallpaper's brightness or a schedule;
- per-app colors or themes;
- wallpaper blur and a wallpaper picker;
- custom icon shapes and per-app shapes;
- scheme style pickers;
- sound and haptic themes.

### Not built yet

- A live sample of the whole home above the controls (rules 2 to 5).
- Search in the icon picker, and a picture from the phone as an icon (rules 23 and 25).
- "Reset this section".

## 10. Open questions

1. **A theme that follows the wallpaper.** *Recommended:* not in 1.0 (rule 8). Consider it again only if testing shows that users ask for it.
2. **Contrast setting and the dynamic palette.** The documentation gives `getContrast()` but does not say whether the platform's palette follows it. *Recommended:* promise it for seed schemes only, and test on an Android 14 and an Android 17 emulator.
3. **Wallpaper cut-out in settings.** Open until the live sample is built: whether a transparent window region shows the real wallpaper on every phone.
