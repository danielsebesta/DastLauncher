# Home design brief

Status: this file is binding for all home, search, rail, popup and settings UI work. If another spec gives a different
number than this file, this file wins and the other spec must be updated in the same PR.

Source: maintainer review of the phone build on 2026-12-12 ("it looks like Niagara from a fast train: the spacing is
random"). The goal is the Niagara experience (behavior, rhythm, one-thumb reach) in our own Material 3 Expressive
look. Never copy Niagara assets, code or pixel-identical visuals.

## 1. Geometry: one grid, no guessed paddings

- Every dimension is a multiple of 4 dp and comes from `HomeTokens` / design-system tokens. No literal `dp` values in
  feature code.
- One vertical axis: header, rows, section letters and cards all start at **24 dp** from the start edge (mirrored for
  the left thumb, where the rail is on the left and rows start after the rail strip).

### App row

| Part | Value |
|---|---|
| Hit target | full width, from the screen start edge to the rail strip; tapping right of a short label still opens the app |
| Start padding | 24 dp |
| Icon | 40 dp, one shared mask shape |
| Icon → label gap | 16 dp |
| Label | 1 line, ellipsis, `Medium` weight (see typography) |
| Notification preview | 1 line under the label, 2 dp gap, smaller, `onWallpaperVariant` |
| Row height | 56 dp; 64 dp with a preview line |
| Decoration | none at rest (no cards, no borders); press feedback is a rounded-rect ripple, 16 dp corners |
| Label end | at least 8 dp before the rail strip |

### Rail

- Strip **48 dp** wide at the thumb edge, up to 64 dp with large letters; transparent, no background.
- Glyphs: a star at the top (favorites), the sections that exist, `#` after the letters and a gear at the bottom
  (Settings).
- The rail spans from under the status bar to above the action button (section 3). With few entries or less letter
  spacing, it is shorter and keeps its lower end (home-and-rail.md rule 21).
- Scrubbing:
  - glyphs bow sideways in a bell curve whose peak starts at 25 % of the safe width and stays ahead of the finger;
  - the letter bubble is level with the finger, **11 dp** beyond the peak, so the thumb never covers it
    (home-and-rail.md rules 28 and 29);
  - haptic tick on each section change.
- **Home at rest shows no A–Z list.** Rail glyphs at rest are visible by default (maintainer decision, 2026-12-13, which
  reversed the earlier hidden-at-rest draft; home-and-rail.md rule 1). A setting "Show letters on Home" hides them at
  rest until the list opens.

### Vertical layout of home

- Header (glance):
  - starts at status-bar inset + 32 dp, on the 24 dp axis;
  - clock → date gap at most 4 dp; date → context line (battery, alarm, calendar) at most 8 dp;
  - about 20 dp of free space under the header, measured as it looks: from the text of the last header line to the first
    icon, paddings included (maintainer request, 2026-12-24; it was 32 dp before). The token is `HomeTokens.HeaderGap`,
    4 dp, because the header and the row bring 16 dp of their own.
- Favorites are directly under the header, however short it is. "Move clock and favorites" moves both down into
  thumb reach.
- At rest, home shows only: the header, the optional media card / widget, the favorites and the action button. No
  section letters, no list rows, no lone search icon in a top corner.

## 2. Insets: gesture navigation first, three buttons must also work

- `enableEdgeToEdge()`; on API 29+ `window.isNavigationBarContrastEnforced = false` (no gray bar over the wallpaper with
  three-button navigation). Light/dark navigation icons follow the wallpaper's dark-text hint.
- Never hard-code bottom space.
  - The home column runs to the bottom edge. Its bottom `contentPadding` is only the `WindowInsets.navigationBars`
    bottom.
  - Rows fade out across that inset while more content follows, and the action button floats over them (spec
    `home-and-rail.md` rule 7).
  - The rail ends above the action button's 88 dp zone (56 dp + 16 dp + 16 dp).
- Settings and sheets run to the bottom edge too. Scrolling content passes under the gesture bar, and only the end of
  the content stays above it. A page or a sheet is never cut off in a line above the bar; only the keyboard shortens it.
- The action button and the bottom end of the rail use `navigationBarsPadding()`. Horizontal navigation-bar insets
  (landscape, three buttons on the side) are respected too.
- System-gesture exclusion for the rail applies only when `WindowInsets.systemGestures` is non-zero on that edge
  (gesture navigation). It covers the whole strip: the home activity is exempt from the 200 dp limit (home-and-rail.md
  rule 55).
- Every screen is checked with both gesture and three-button navigation (phone checklist).

## 3. The action button (bottom corner on the thumb side)

A deliberate change by the maintainer: the first plan had no floating action button.

- 56 dp, `primaryContainer` / `onPrimaryContainer`, bottom corner on the thumb side, `navigationBarsPadding()` + 16 dp
  from the bottom, 20 dp from the side edge.
- Tap: primary action (default **Search**; Camera or any app/shortcut can be selected in settings).
- Swipe up from the button: secondary action (default **Camera**).
- Long-press: choose the button's actions (jumps to the setting).
- M3 Expressive shape morph: a rounded shape at rest (20 dp corners). On press it springs to a different corner radius
  with the expressive fast spatial spec.
- In the open A–Z list (maintainer request, 2026-12-23):
  - the button is always **Search**: the glyph changes with a short expressive scale and fade;
  - a tap opens search; the swipe up and the long-press are off, because they belong to the user's own button;
  - it is there even when the button is turned off on Home, in the same corner;
  - it changes back as the list closes.
- When the action is Search, the lone search icon in the top corner is removed.

## 4. Gestures (muscle memory; all of them must work on home)

| Gesture | Result |
|---|---|
| Swipe up anywhere on home | Search, keyboard up at once, field at the bottom above the keyboard |
| Swipe down anywhere on home | notification shade (#73); never conflicts with the list scroll |
| Swipe a row to either side | Row popup (shortcuts, notifications, widget) growing from the row |
| Long-press a row | App sheet (rename, change icon, hide, remove from favorites, info, uninstall) |
| Home key while on home at rest | Search after 1500 ms settle (D3, #73); closes an open sheet/list first |
| Long-press empty space | Home menu (search, app list, widgets, settings and more) |
| Long-press the header | Header menu (clock style, calendar, battery, weather and more) |
| Touch and drag the rail strip | scrub the A–Z list |

## 5. Layers: wallpaper, dimming, Material You scrim

1. **Wallpaper**: always visible behind home (`Theme.Wallpaper`, transparent Compose root, no opaque `Surface`).
2. **Home dim**: a black layer, 25 % by default; adjustable in settings (0–80 %). On light wallpapers, on-wallpaper text gets a light shadow.
3. **One Material You overlay** for the scrub, the A–Z list and search:
   - `surface` from the dynamic scheme at 77–78 % (home-and-rail.md rule 31);
   - animated in once (about 200 ms, effects spec), so the wallpaper still shows through and body text keeps 4.5:1 on a
     white one;
   - popups have their own surfaces at 92–100 %;
   - every list is fully readable;
   - it animates out with predictive back.

## 6. Material You and M3 Expressive, where it shows

- Rows stay plain on the wallpaper. Color is in the controls: action button, letter bubble, active rail glyph,
  notification dot, media card, search field, sheet containers. All of it comes from the dynamic scheme (API 31+), with
  the fallback palette below.
- Themed (single-color) icons are the default on every API level ([customisation.md](customisation.md) rule 20), tinted
  to `secondaryContainer` / `onSecondaryContainer`; one shared icon mask for adaptive icons; legacy icons without a white plate.
- Sheets and the search surface: 28 dp corners, `surfaceContainer`.
- A sheet's title is `SheetTitle`: `titleLarge` with heading semantics, 16 dp from the sides and 12 dp below the drag
  handle, with its content 16 dp below it (a subtitle or a search field that belongs to the title sits closer). The name
  in the header of the App sheet and the Shortcut sheet uses the same role. Compact popups that grow out of a row (Row
  popup, Folder sheet) title their header in `titleMedium`.
- A sheet always leaves the way it came. Also when an item in it was chosen, the sheet slides down while the chosen
  action begins, and it takes no touch on the way (maintainer request, 2026-12-24; a sheet that vanished in one frame
  broke the visible link between every action and its result).
- Snackbars all come from `DastSnackbarHost`: 16 dp from the edges, `large` corners, at most 560 dp wide, with the
  action on its own line from 130 % font. On home they sit above the Dast Button and the gesture bar; in search, between
  the results and the field; in a popup or sheet, at its bottom above the gesture bar.
- Settings use M3 Expressive grouped lists. Each group is a column of `surfaceContainerHigh` items with 2 dp gaps. The
  first and last item get 20 dp outer corners; inner corners are 4 dp. A single choice in such a list is a
  `SettingsRadioRow`, with the radio button at the end of the row, in Settings and in sheets alike.
- Motion: `MotionScheme.expressive()` everywhere (rail wave, search sheet, action button, glance slot changes);
  reduced motion switches to the reduced scheme.

## 7. Typography: Allo

- Bundle the Allo variable font (built on Inter metrics, rounded axis `ROND`, SIL OFL 1.1) in
  `core/designsystem/src/main/res/font/`, with its `OFL.txt` and a NOTICE entry. Verify the license and the source
  URL before adding it. Latin Extended-A must cover Czech (Č Š Ž Ř Ě Ů). Cyrillic/Greek fall back to the system font.
- Use variation settings per role (`FontVariation.Settings`; minSdk 29 supports variable fonts):

| Role | wght | opsz | ROND | Features |
|---|---|---|---|---|
| Clock, letter bubble (display) | 600 | 32 | 90 | `tnum` |
| App labels | 500 | 14 | 50 | — |
| Secondary text (date, battery, previews, settings descriptions) | 400 | 14 | 50 | — |

- Connect it through the M3 `Typography` in `core/designsystem` so every component uses it. A font setting may switch
  back to the system font.

## 8. Settings entry points

- `SettingsActivity` is its own activity with an opaque M3 Expressive theme. Its groups are listed in
  [settings-backup-onboarding.md](settings-backup-onboarding.md) rule 25.
- Reached from: the last item of the A–Z list, the launcher's own app entry, long-press on empty home space, and search
  ("DastLauncher settings").

## 9. Launch and return animations

- Launch: every icon tracks its window bounds. Launches pass those `sourceBounds` to
  `LauncherApps.startMainActivity` with `ActivityOptions.makeScaleUpAnimation` anchored on the icon.
- Return from an app: rules 50a and 50b of [home-and-rail.md](home-and-rail.md). Where the system offers the gesture
  navigation contract, the window lands in the icon. Elsewhere home settles from 97.5 % and the icon bounces once.
  With reduced motion: no animation.
- If the app was launched from the A–Z list, reset home to rest in `onStop()`, never in `onResume()`, so nothing jumps
  on return.
- API 30+: `WallpaperManager.setWallpaperZoomOut` is slightly zoomed while the list/search is open and released to 0 on
  return to home.
- Predictive back for every own layer (list, search, popups).
- No I/O or index recomputation on the resume path. The first frame after return must not wait for the list.
- A window-to-icon return morph drawn by the launcher itself needs the system recents component and is not possible for
  us. The gesture navigation contract (rule 50b) is the supported way: the system draws it with the icon that we give it.

## 10. Ordering

1. Layers and insets (sections 2, 5) and the row/rail geometry (section 1), since everything else builds on them.
2. Action button and gestures (sections 3, 4).
3. Typography and color (sections 6, 7).
4. Settings entry points (section 8), then launch/return animations (section 9).

Each step ships with re-recorded goldens (light, dark, 200 % font, RTL, left thumb) and is checked on the phone with
gesture and three-button navigation.

## 11. System states

### Theme: system / light / dark / pure black

- Setting: Follow system (default) · Light · Dark · Pure black (AMOLED).
- Surfaces and overlays (A–Z scrim, search, popups, media card, action button, settings) follow the chosen theme plus
  the dynamic scheme. Pure black puts the A–Z scrim, search and settings backgrounds on `#000000`; controls and cards
  keep a light tint from the wallpaper.
- Text drawn directly on the wallpaper never follows the theme. It follows the brightness of the wallpaper
  (`WallpaperColors.HINT_SUPPORTS_DARK_TEXT`) and the home dim. A dark wallpaper gets light text even in the light theme,
  and the other way around.

### Suspended apps (extreme battery saver, Digital Wellbeing timers, focus mode, bedtime, device admin)

- One mechanism covers all of them: `ApplicationInfo.FLAG_SUSPENDED`, updated through
  `LauncherApps.Callback.onPackagesSuspended` / `onPackagesUnsuspended`; the app index carries `isSuspended`.
- Look: icon desaturated (saturation 0) at about 60 % alpha, label in `onWallpaperVariant`, TalkBack state "Paused".
- Tap: do not block. Launch normally; Android shows its own "app paused" dialog.

### Do Not Disturb, bedtime, battery saver, screen saver

- A notification whose `Ranking.matchesInterruptionFilter()` is false (suppressed by DND / modes) gets no row badge or
  preview on home; setting "Respect Do Not Disturb", default on. It still appears in the Row popup.
- `NotificationManager.currentInterruptionFilter` drives a small moon glyph on the header's date line while DND is on.
- Bedtime switches the system to dark and suspends apps; the two rules above cover it.
- Battery saver (`PowerManager.isPowerSaveMode`, `ACTION_POWER_SAVE_MODE_CHANGED`): with "Follow system" the theme goes
  dark; heavy effects pause (wallpaper zoom, rail wave animation reduced, no return pulse).
- Never set `FLAG_KEEP_SCREEN_ON` on the home window, so the screen saver can start while charging.

## 12. Icon shapes

- Setting with a live preview.
  - Classic: System (device mask) · Circle · Squircle · Rounded square · Square · Teardrop.
  - Expressive (`androidx.compose.material3.MaterialShapes` from graphics-shapes): Cookie 4 · Cookie 7 · Clover 4 ·
    Arch · Soft burst · Pebble.
- Adaptive icons are clipped to the chosen shape. Legacy (non-adaptive) icons get a backing plate in the chosen shape
  (`surfaceContainerHighest`, or a color sampled from the icon's edge) so the list never looks ragged.
- Optional micro-interaction: the shape morphs (`Morph`) on press in the preview and on the action button.
