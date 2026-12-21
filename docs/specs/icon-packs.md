# Icon packs, themed icons and icon shape

Functional spec for milestone M7. It follows the template and vocabulary in [README.md](README.md). Sources: the plan sections 1–5, the notes on Grace, Kvaesitso, Victoria, Ark and Pixel Launcher in research/, behaviour checked in reference launchers, the specs [customisation.md](customisation.md), [app-index-and-profiles.md](app-index-and-profiles.md) and [settings-backup-onboarding.md](settings-backup-onboarding.md), and official Android documentation (section 6 says what was confirmed). Everything here is free.

## 1. Purpose

The user decides what the icon of every app looks like, once or per app, and never has to tell DastLauncher where to look. Installed icon packs are found by themselves, several can be stacked in order, and anything a pack does not cover keeps the platform icon, reshaped to the user's shape and, where the app allows it, tinted to the accent. A single app can take any drawable of any installed pack or a picture from the phone. The result changes the moment the choice does, survives a pack update or removal without breaking a row, and never writes a private app anywhere.

## 2. Behaviour

Words used in this spec: a **pack** is an installed icon pack; its **mapping** says which drawable belongs to which app activity; a **drawable** is one named image in a pack; a **plate** is the filled shape behind an icon that cannot fill the shape itself; a **glyph** is a single-colour monochrome image. An **entry** is as defined in [app-index-and-profiles.md](app-index-and-profiles.md) rule 1: package, activity and profile.

### 2.1 Which apps are icon packs

1. A pack is an installed app that declares one of the signatures in section 6. DastLauncher asks the system which apps declare them, through targeted `<queries>` entries. It never lists every installed app to find packs and does not hold `QUERY_ALL_PACKAGES` ([app-index-and-profiles.md](app-index-and-profiles.md) section 6).
2. Packs are looked up in the personal profile only. A pack installed only in a work profile is not offered. One pack serves the entries of every profile.
3. A pack is usable when its mapping can be read and holds at least one valid item: an app activity, and a drawable the pack really contains. Items that fail either test are dropped one by one and the rest still count. A pack with no usable item is listed greyed, with the tag "No usable icons", and cannot be added.
4. Each pack shows its name (the app's label), its version name, and its icon count: the distinct drawables in its own drawable list, or, when it has none, the distinct drawables its mapping uses. Android has no author field for an app, so the line under the name is the package name (open question 1).
5. A pack with a drawable list but no usable mapping gets the tag "Picker only". It cannot be put in order and matches no app by itself, but its drawables can be picked for one app (rule 45).
6. Discovery and parsing run off the main thread: at process start; whenever the app index reports an added, removed or changed package ([app-index-and-profiles.md](app-index-and-profiles.md) rules 6–7); when Settings > Appearance > Icon packs opens; and on each return to Home. No scan runs while a row is drawn.

### 2.2 Several packs and their order

7. "Icon packs" opens a page with two groups. "In use" is an ordered list that always ends with the fixed entry "System icons". "Installed" lists every other pack alphabetically, by the collator of [app-index-and-profiles.md](app-index-and-profiles.md) rule 21, each with an "Add" button that appends it at the end of "In use", above "System icons".
8. **Choice:** "System icons" cannot be moved or removed, and always comes last. Reason: the platform has an icon for every entry, so a source below it would never be used.
9. The first pack in "In use" whose mapping names an entry wins. Each pack has a drag handle, "Move up", "Move down" and "Remove" ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 27). Each change redraws the sample pane ([customisation.md](customisation.md) rules 3 and 19).
10. **Choice:** nothing is in use by default, and installing a pack never adds it. Reason: restyling every row of Home because an app arrived is a surprise nobody asked for.
11. A pack that is in "In use" but no longer installed keeps its place, greyed, with the tag "Not installed". Lookup skips it. It returns to use when it is installed again. "Remove" takes it out.

### 2.3 Which icon an entry gets

12. An entry's icon is the first source in this table that gives one. Row 2 is tried pack by pack in the order of rule 9.

| Step | Source | Used when |
|---|---|---|
| 1 | The entry's own choice (rule 45) | The choice is a pack drawable or a picked image |
| 2 | A pack's drawable | The entry's choice is Automatic, and an in-use pack maps its package and activity |
| 3 | The platform's adaptive icon | The app has one |
| 4 | The platform's legacy icon | Otherwise |

13. A mapping matches on package and activity only; the profile plays no part. A mapping that writes the activity in its short form (a leading dot) matches the same activity as the full name.
14. A pack drawable is drawn at the icon size that List density sets ([customisation.md](customisation.md) rule 37). A vector is redrawn at that size; a bitmap is scaled, never cropped.
15. If the drawable a pack names for an entry cannot be loaded, the pack counts as not matching that entry and the next pack is tried. The user sees no error.
16. **Choice:** an app no pack covers keeps its platform icon; DastLauncher draws no pack background, mask or recolouring behind it. Reason: most current packs ship none, a mixed list is honest, and the user can pick a drawable for any app by hand.
17. A drawable that is itself an adaptive icon is treated as an app's adaptive icon: Icon shape (rule 31) and Themed icons (rule 39) apply to it. Every other pack drawable follows rule 34.
18. A later pack fills what an earlier one does not cover. A user can put a broad pack under a small one.

### 2.4 Calendar icons

19. A pack can map an app to a set of day drawables, one for each day of the month, 1 to 31. The entry then shows the drawable for today's local date instead of the pack's plain drawable.
20. While Home is visible, the day changes at local midnight and when the date, the time or the time zone is changed; every visible calendar icon follows within 1 s. On each return to Home the day is checked again. Nothing runs while Home is not visible.
21. If the pack lacks today's drawable, its plain drawable for the entry is used, and failing that the next source. DastLauncher draws no day numbers of its own, and live clock icons are not in 1.0 (section 9).

### 2.5 Profiles and Private Space

22. The system's work badge is added over the finished icon, after pack, shape and theme, for work and clone entries ([app-index-and-profiles.md](app-index-and-profiles.md) rules 41 and 47). The badge is never clipped by the shape.
23. A choice belongs to one entry, so the personal and the work copy of an app can differ. Choices follow [app-index-and-profiles.md](app-index-and-profiles.md) rules 13–14 and 18: kept for 30 days after the entry goes, deleted at once with a removed profile.
24. Private entries take the pack, the shape and the theme like any other, in memory only. They have no choice of their own and no picker ([app-index-and-profiles.md](app-index-and-profiles.md) rule 56). They never write a cache row (rule 26), leave memory within 1 s of the lock (rule 53 of that spec), and no log line names them.

### 2.6 Caching and refresh

25. **Pack index, on disk.** Per pack: the version stamp, whether it could be read, whether it is themed, the drawable count, the drawable list in the pack's own category order, the mapping from package and activity to drawable, and the calendar prefixes. It holds the whole pack, so it says nothing about which apps are installed. It is written in one transaction per pack, so a half-read pack is never seen.
26. **Pack bitmaps, on disk.** A pack drawable rasterised at the row icon size, keyed by pack package, version stamp, drawable name and pixel size. The key has no entry and no profile. The bitmap is never shaped, tinted or badged. Only personal and work entries write one; a Private Space entry never does. The cache is capped at 20 MB, least recently used out first.
27. **Memory.** Finished icons are kept keyed by entry, source, shape, themed switch, accent, effective theme and size. Platform icons are not cached on disk in 1.0 (open question 2). A change of shape, switch, accent, density or order drops the affected keys and redraws in one step. Icons are fetched ahead through one queue with two lanes: the rows on screen (and the next few) go first and replace any older window still waiting; the warmup of every listed app follows in small batches, pauses whenever rows on screen ask, resumes where it stopped, and starts only once the shape and colours Home draws with are known, so its icons are the ones Home asks for. The icons of Home's first screen (at most 12 favourites, home-and-rail rule on coming back) are also held outside the size-limited cache, so they survive the image loader's own trim when Home goes to the background; they are dropped when the app is updated or forgotten, and under critical memory pressure (`TRIM_MEMORY_RUNNING_CRITICAL`, `TRIM_MEMORY_COMPLETE`). A private entry's icon is never held (app-index rule 63) (maintainer decision, 2026-12-21).
28. **Invalidation.** A pack whose version stamp (version code with last update time) has changed is read again; the old index and bitmaps keep serving until the new index is ready, then both are replaced in one step. A pack that is uninstalled loses both at once. Neither touches settings or per-app choices.
29. **Guarantee:** a pack that is installed, updated or removed shows up on the Icon packs page within 1 s of the system event, or at the latest on the next return to Home. For a pack in use, every visible icon is correct within 2 s of the event, with 300 apps and 5 000 mapped items on the reference emulator. Home never waits for a parse.

### 2.7 Shape, plates and themed icons

30. An adaptive icon's foreground is measured against the chosen shape: when its drawing reaches past the shape's inner circle (the teeth of a burst or cookie, or the corners of a square logo on a circle), the foreground alone is scaled down around the centre, by at most a quarter, so the drawing fits inside with a small margin while the background still fills the shape. A foreground that is itself a plate covering the tile is left as it is. "Icon shape" applies to icons DastLauncher draws from layers: platform adaptive icons, legacy icons on a plate, picked images, and the letter tile (rule 58). It does not change a pack's own art (rule 34).
31. Options: System (default), then the classic outlines Circle, Squircle, Rounded square, Square and Teardrop, then the six expressive shapes Cookie 4, Cookie 7, Clover 4, Arch, Soft burst and Pebble ([home-design-brief.md](home-design-brief.md) section 12). Every outline is a token in the design-system module, not a value in feature code; the expressive ones wrap `MaterialShapes` (`graphics-shapes`). The layers are scaled so that the part the mask shows fills the icon box.
32. System uses the device's own mask, so icons match the rest of the phone. If the mask cannot be read, Rounded square is used.
33. The 66 dp safe zone of the 108 dp layers is never clipped by any of the shapes. An icon whose art leaves the safe zone may be clipped by Circle, as on the system launcher.
34. **A pack's own bitmap gets no plate and no mask.** It is drawn as the pack drew it, filling the icon box, with transparent corners left transparent. Reason: a pack draws its own shape and background; masking it again clips art, and a plate shows through where the pack wanted none.
35. A legacy icon is scaled to fit inside the safe zone, centred on a plate, and masked. Before that it is fitted by its own drawing, not its canvas: the visible bounds are centred and scaled to fill the tile, at most 2.5× so a tiny drawing is not blown up into a blur, and a drawing that fills its bounds (a square) is scaled to 88–100 % so it weighs as much as a round one, so icons drawn with wide or no margins end the same size (maintainer request, 2026-12-21). The plate uses `surfaceContainerHigh` ([customisation.md](customisation.md) rule 21), follows the effective theme live, and scales with the icon.
36. An adaptive icon never gets a plate; its own background layer fills the shape. A picked image is centre-cropped to a square and drawn through the shape, with no plate.
37. Notification dots, progress rings and badges sit above the shaped icon and are not clipped by it.
38. "Themed icons" is a switch, Off by default, shown on every API level ([customisation.md](customisation.md) rule 20). It is the only theming control; there are no per-app or per-pack themed switches.
39. On Android 13 and later (API 33+) with the switch On, an entry whose adaptive icon has a monochrome layer shows that layer as a glyph on a plate; its other layers are not drawn.
40. A themed glyph is drawn in `onSecondaryContainer` on a `secondaryContainer` plate ([customisation.md](customisation.md) rule 21), and follows the accent and the effective theme live. Every glyph source (a monochrome layer, a themed pack's glyph, a lifted or tonal glyph) is measured, cropped to its drawing and scaled so that drawing fills the same share of the shape's safe zone, about 56 %, with no further inset in the UI. The share is weighted by how much of its own box the drawing inks: a solid shape is drawn up to a fifth smaller and a thin outline up to a fifth larger, so a filled radio and an outlined folder read as the same size (maintainer feedback from the phone, 2026-12-21). Reason: apps leave very different margins inside their monochrome layer (Google Drive's glyph covers about a third of its canvas), so a fixed inset on top of the layer drew some glyphs tiny (maintainer feedback, 2026-12-20). An entry with no monochrome layer keeps its normal icon, unchanged and unplated. **Choice:** a mixed list, and no glyph drawn by DastLauncher ([customisation.md](customisation.md) rule 20). Reason: a generated silhouette is wrong for many apps. Bundled symbols and monograms use the same plate and tint as a themed glyph. DastLauncher never inks a silhouette from an app's colours: an app without a monochrome layer keeps its own colour icon.
41. Below API 33 the platform has no monochrome layer to read, so a themed look there comes only from a themed pack (rule 42). The switch's summary says so ([customisation.md](customisation.md) rule 20). With no themed pack in use the switch changes nothing, and its summary reads "Needs a themed icon pack on this Android version".
42. A themed pack is a pack that declares the themed signature (section 6). Its drawables are glyphs and are drawn as in rule 40 while the switch is On. While the switch is Off, a themed pack is skipped in lookup as if it did not match, and its row carries the tag "Themed".
43. With the switch On the order is: the entry's choice, in-use packs in order (a themed pack's glyph tinted, an ordinary pack's art as it is), the platform's monochrome layer, then the platform's normal icon. An ordinary pack's art therefore beats the platform's monochrome layer.
44. A drawable picked from a themed pack follows rule 42. A drawable picked from an ordinary pack, a picked image and "App icon" ([customisation.md](customisation.md) rule 22) are never tinted. "App icon" still takes the shape and the switch.

### 2.8 Per-app icon and the picker

45. Each entry has one choice: Automatic (default), "App icon" (skip step 2 of rule 12), one drawable of an installed pack, or a picked image. It is stored as a reference on the entry ([app-index-and-profiles.md](app-index-and-profiles.md) rule 37).
46. The picker is described in [customisation.md](customisation.md) rules 22–25. It is offered for personal and work entries and never for a private one. Choosing saves at once ([customisation.md](customisation.md) rule 24). "Reset icon" and "Automatic" both delete the reference.
47. A pack drawable is stored as the pack's package and the drawable's name. The pack does not have to be "In use". If the pack goes, the reference is kept ([app-index-and-profiles.md](app-index-and-profiles.md) rule 37) and the entry shows its Automatic icon until the pack returns.
48. A picked image is read once from the system photo picker ([customisation.md](customisation.md) rule 25), centre-cropped to a square, scaled down to at most 512 px a side, and written as a file in private storage with a random name that says nothing about the app. The picker's address is not kept. Resetting or replacing the choice deletes the file, and so does the deletion of the entry's customisations. The file is in no backup channel (rule 65).
49. Search in the picker covers every installed pack at once and filters while typing. A drawable matches by its own name, its pack's name, and the shown name, system label and original name of every installed entry the pack maps it to. Case, accents, underscores and hyphens are ignored. Typing "mail" finds the drawable mapped to Gmail whatever the file is called. This extends [customisation.md](customisation.md) rule 23 (open question 3).
50. Results sit under each pack's name, packs in use first in their order, the others alphabetically. A query with no match shows "No icons match" and the query.
51. Without a query, each pack's section starts with "Suggested", the pack's own drawable for this entry if it has one, then the pack's categories in its own order, then drawables its list does not group. The section header shows the pack's name, its icon count (rule 4) and its tags.
52. Previews: each cell draws the drawable at 48 dp as it will look in a row. Pack art is shown as it is (rule 34), and a themed pack's glyph is tinted while the switch is On. Cells decode when they scroll into view and show an empty plate until then. The grid never decodes a whole pack.
53. A drawable that cannot be decoded shows a crossed placeholder in its cell and cannot be chosen. The rest of the grid is unaffected.

### 2.9 Failures and edge cases

54. **Pack uninstalled while chosen.** Within 1 s of the removal event the next pack, or the platform icon, takes over for every entry that used it, with no blank frame. The "In use" entry becomes "Not installed" (rule 11). Per-app references stay (rule 47).
55. **Pack update breaks the mapping.** If the new mapping cannot be read, the old index is discarded, the pack's row shows "Can't read this pack", and its entries use the next source. The read is retried after 1, 3 and 10 s, then on each return to Home. If it reads but an item's drawable has gone, only that entry falls through (rule 15).
56. **Picked drawable gone from its pack.** The entry shows its Automatic icon and keeps the reference, so the icon returns if a later update restores the drawable. The picker shows the entry as Automatic.
57. **Picked image missing or unreadable.** The entry shows its Automatic icon, and the picker shows Automatic selected. The reference stays until the user chooses again or resets.
58. **Entry with no icon at all.** If the system gives no usable icon, the entry shows a letter tile: the first letter of its shown name in `onSurface` on a `surfaceContainerHigh` plate, shaped like other icons. It is never blank.
59. **Out of memory or a corrupt drawable.** The failing source is skipped and the chain continues. The same entry does not retry until the next cache change or return to Home.
60. **Cache cannot be written** (disk full, process killed mid-write): icons still draw from memory, the write is skipped, and no half-written pack index or bitmap is read back.

### 2.10 Reset and backup

61. "Reset this section" on Appearance sets the pack list to empty, Themed icons to Off and Icon shape to System, with the Undo of [settings-backup-onboarding.md](settings-backup-onboarding.md) rule 42. It leaves per-app choices alone, as [customisation.md](customisation.md) section 4 says.
62. "Reset all settings" does the same for these rows and keeps per-app choices ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 41). "Reset all custom icons", an error-coloured text button at the foot of the Icon packs page with a confirmation, sets every entry to Automatic and deletes every picked image. Undo is offered for the rest of the session.
63. An export carries the pack order as package names, the switch and the shape by stable names, and each entry's pack choice as pack package and drawable name ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 44).
64. An import skips packs and per-app choices whose pack is not installed and lists them in the report; importing again after installing the pack picks them up ([settings-backup-onboarding.md](settings-backup-onboarding.md) rules 54 and 57). An unknown shape name falls back to System and is listed.
65. **Picked images are never exported.** The entry of a picked image is exported as Automatic, and the export screen says how many images were left out. Caches are never exported ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 45).
66. Nothing about Private Space is stored, so no backup channel can carry it. Android's own backup and device transfer are off ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 63).

## 3. States

| State | What shows | Way out |
|---|---|---|
| No icon pack installed | The page lists only "System icons" and the line "No icon packs installed". The row's summary is "System icons" | Install one from any source; DastLauncher does not link a store |
| Pack installed, not in use | Under "Installed" with "Add" | Add it |
| Pack being read | The row tag "Reading…". Home unchanged | It finishes (rule 29) |
| Pack not readable | Tag "Can't read this pack"; its entries use the next source | Retry runs by itself (rule 55) |
| Pack with no usable icons | Greyed, tag "No usable icons"; no "Add" | None needed |
| Picker only | Tag "Picker only"; cannot be added | Pick its drawables for one app |
| Pack in use but uninstalled | Greyed, tag "Not installed" | Install it again, or "Remove" |
| Themed icons On, below API 33, no themed pack | Summary "Needs a themed icon pack on this Android version"; nothing changes | Add a themed pack |
| Themed icons On, app without a monochrome layer | Normal icon, unplated | None needed |
| Picked image or pack drawable missing | The Automatic icon; reference kept | Choose again or "Reset icon" |
| Entry with no icon | Letter tile (rule 58) | None needed |
| Picker with no pack installed | "Automatic", "App icon", "Pick an image" and "No icon packs installed" | Use the first three |
| Picker search finds nothing | "No icons match" and the query | Edit the query |
| Private Space locked | Nothing about its icons exists (rule 24) | Unlock |

## 4. Settings

All three rows sit in Settings > Appearance, in the order of [customisation.md](customisation.md) rule 1. Defaults do not change what other specs set: "Show icons" On, "Show labels" On, List density Comfortable, Thumb side Right.

| Section | Setting | Control | Default |
|---|---|---|---|
| Appearance | Icon packs (opens the page of rule 7) | Reorderable list | Empty: "System icons" only |
| Appearance | Themed icons | Switch | Off |
| Appearance | Icon shape | List picker: the shapes of rule 31 | System |
| Appearance | Reset all custom icons (on the Icon packs page) | Action with confirmation | Not applicable |

"Reset this section" on Appearance: rule 61. Settings search finds these rows by their titles and the synonyms: icon set, theme pack, restyle icons (Icon packs); round icons, circle icons, squircle, mask (Icon shape). "Icon theme" and "monochrome" already belong to Themed icons ([customisation.md](customisation.md) section 4).

## 5. Accessibility

- **TalkBack.** A pack row reads its name, its place in the list, its state and its tags: "Example pack, position 2 of 3, in use". Rows in the app list and on Home read the app's label, as before; their icons are not announced. Picker cells read the drawable name, and "Suggested" when it applies. Section headers are headings.
- **Switch Access.** Ordering uses "Move up", "Move down" and "Remove" and needs no dragging ([customisation.md](customisation.md) section 5). "Add" is a button.
- **Large text.** Pack rows wrap and tags move under the name. Picker cells stay at 48 dp or larger and the grid has fewer columns.
- **Reduced motion.** Icon changes swap with no transition, as in [customisation.md](customisation.md) section 5. Otherwise a short crossfade.
- **RTL.** The pack list and the picker follow the layout direction. Icons are never mirrored; a pack's art is drawn as it is.
- **Contrast.** The themed glyph and plate use the scheme's `onSecondaryContainer` and `secondaryContainer`, so the 4.5:1 of [customisation.md](customisation.md) rule 17 holds for them. Tags are text, never colour alone.
- **Keyboard.** Tab moves between rows; Alt+Up and Alt+Down move the focused pack; Delete removes it; arrow keys move across the picker grid and Enter chooses.

## 6. Platform notes

Checked against developer.android.com on 2026-12-12.

| Need | Public API | API level |
|---|---|---|
| Find packs | `PackageManager.queryIntentActivities`; from API 33 the `ResolveInfoFlags` form replaces the integer one | 1, 33 |
| Package visibility | `<queries>` with `<intent>` entries (action and category). Enforced from Android 11; on API 29 every package is visible and the element is ignored | 30 |
| Read a pack | `PackageManager.getResourcesForApplication`; `Resources.getIdentifier` to reach a drawable by name | 1 |
| Pack version stamp | `PackageInfo.longVersionCode` and `lastUpdateTime` | 28, 1 |
| Platform icon | `LauncherActivityInfo.getIcon(density)` and `getBadgedIcon(density)` | 21 |
| Badge over a finished icon | `PackageManager.getUserBadgedIcon(Drawable, UserHandle)`, which badges a managed profile | 21 |
| Layers and mask | `AdaptiveIconDrawable.getBackground`, `getForeground`, `getIconMask` | 26 |
| Monochrome layer | `AdaptiveIconDrawable.getMonochrome`, may be null | 33 |
| Icon for a system surface | `Icon.createWithAdaptiveBitmap`. Not used in 1.0: no icon leaves the app | 26 |
| Day changes | `ACTION_DATE_CHANGED`, `ACTION_TIME_CHANGED`, `ACTION_TIMEZONE_CHANGED`, registered at run time while Home is visible | 1 |
| Package events | `LauncherApps.Callback` and the snapshots of [app-index-and-profiles.md](app-index-and-profiles.md) section 6 | 21–36 |
| Pick one image | The photo-picker contract of [customisation.md](customisation.md) section 6 | Fallback works on API 19+ |

**Signatures.** Packs follow community conventions, not an Android document. DastLauncher declares each as an intent action and as a main-action intent with that category, which is fourteen narrow `<queries>` entries (seven signatures × two forms). Actions: `org.adw.launcher.THEMES`, `com.novalauncher.THEME`, `com.gau.go.launcherex.theme`, `com.fede.launcher.THEME_ICONPACK`. Categories: `com.anddoes.launcher.THEME`, `com.teslacoilsw.launcher.THEME`. Themed packs: `app.lawnchair.icons.THEMED_ICON`. These strings are the other apps' public interface, listed because compatibility needs the exact text.

**Mapping files.** By convention a pack publishes its mapping as an `appfilter` file in its xml resources, its raw resources or its assets, with one item per app naming a component in `ComponentInfo{package/activity}` form and a drawable; its drawable list as `drawable` in xml resources or assets, grouped by category; a `calendar` element with a drawable-name prefix and days 1–31; and optional `scale`, `iconback`, `iconmask` and `iconupon` elements that section 11 says 1.0 ignores when a named drawable cannot be loaded.

- Confirmed: that `<queries>` entries match by action, category and data and make the matching apps visible; that `getUserBadgedIcon` badges a managed profile; that adaptive layers are 108 dp with a 66 dp safe zone that is never clipped; that `getMonochrome` is API 33 and `createWithAdaptiveBitmap` is API 26.
- **Not confirmed in official documentation:** every signature above and every convention under "Mapping files", including whether a pack declares a signature as an action or a category (hence both forms); the 72 dp visible window inside the 108 dp layers, which rule 31 assumes only as "the part the mask shows"; whether `getUserBadgedIcon` badges private and clone profiles (open question 5); whether the platform's own theming of apps without a monochrome layer (Android 16 QPR 2) is available to a third-party launcher; that reading a pack's resources by name works for every pack, which holds in practice and is the only route the platform offers; which API reports a pack-only package change when the pack has no launcher activity (the snapshot on return to Home covers it, rule 29).

## 7. Data

- **DataStore (settings):** the ordered list of pack package names, Themed icons, Icon shape. Unknown values fall back to the defaults.
- **Room:** each entry's choice as a reference: Automatic, "App icon", pack package and drawable name, or the name of a picked-image file. Keyed by entry identity with the profile serial ([app-index-and-profiles.md](app-index-and-profiles.md) section 7), personal and work only. The pack index (rule 25).
- **Files:** picked images, in private storage (rule 48). The pack bitmap cache, in the cache directory (rule 26), which the system may clear.
- **Memory only:** finished icons, parse state and retry timers, and every icon and key of a Private Space entry.
- **Backup export:** rule 63, the stable names; not the picked images, the pack index, the bitmap cache or anything private.

## 8. Acceptance criteria

1. With two fake packs installed, the Icon packs page lists both under "Installed" with name, version and icon count, and "In use" holds only "System icons". The manifest has no `QUERY_ALL_PACKAGES`.
2. Adding both packs, moving one up and removing the other changes Home within the same frame as the sample pane; "System icons" cannot be dragged and has no "Remove".
3. An app mapped in both packs shows the drawable of the higher pack; swapping them swaps the icon. An app mapped only in the lower pack shows the lower pack's drawable.
4. An app mapped by no pack shows the platform icon with no pack background; a pack drawable is drawn with no plate and no mask, in every shape.
5. A pack whose named drawable is missing for one app: that app falls to the next pack or the platform icon; the other apps keep the pack icons; no message is shown.
6. A work copy of a mapped app shows the same pack drawable with the system's work badge on top, unclipped. Giving only the work copy a custom icon leaves the personal copy unchanged.
7. A calendar-mapped app shows the drawable for today. With the clock moved past midnight, every visible calendar icon changes within 1 s; with a pack lacking that day, the plain drawable shows.
8. Shape: every shape of rule 31, System included, redraws the sample pane and Home in one frame. A legacy icon sits on a `surfaceContainerHigh` plate, an adaptive icon has none, a picked image fills the shape with none.
9. API 33 with Themed icons On: an app with a monochrome layer shows `onPrimaryContainer` on `primaryContainer`; an app without one is unchanged; changing the accent recolours the glyph live.
10. API 29–32 with Themed icons On and no themed pack: nothing changes and the summary reads as in rule 41. With a themed pack in use, its glyphs are tinted; with the switch Off they are skipped.
11. With Themed icons On and an ordinary pack in use, a pack-covered app shows the pack art untinted and an uncovered app shows its monochrome glyph.
12. The picker for a work entry offers "Automatic", "App icon", "Pick an image" and a section per installed pack; it is absent for a private entry. Searching "mail" finds the drawable mapped to a mail app whatever its file name; accents, case, underscores and hyphens are ignored.
13. The picker opens on "Suggested" when the pack maps the entry. A grid of 5 000 drawables scrolls without decoding more than the visible cells and a screen of look-ahead.
14. "Pick an image" with the fake picker writes one square file of at most 512 px to private storage with a random name; a cancelled picker changes nothing; resetting deletes the file; the manifest has no storage permission.
15. Uninstalling a pack in use changes every entry that used it to the next source within 1 s with no blank frame; the pack shows "Not installed"; reinstalling it restores the icons and every per-app choice.
16. Updating a pack with the same drawables changes nothing visible; updating it to an unreadable mapping shows "Can't read this pack" and falls back; a later fixed update restores icons within 2 s.
17. Installing a pack with Icon packs open lists it within 1 s. The reference run (300 apps, 5 000 mapped items) shows every visible icon of a changed pack correct within 2 s, and Home stays scrollable throughout.
18. The pack index and bitmap cache hold no row for a Private Space app after unlock, launch, lock and process kill; a grep of the database, files and cache directories finds no private package name, and memory holds no private icon 1 s after the lock.
19. An entry whose system icon is null shows the letter tile; no entry is ever blank.
20. "Reset this section" on Appearance restores empty, Off and System and keeps per-app choices; "Reset all custom icons" asks first and sets every entry to Automatic, deleting every picked image; Undo restores both.
21. An export holds the pack order, switch, shape and each pack choice by name, and no picked image, index or cache; the entry of a picked image is exported as Automatic and the export screen counts it. An import on a phone without one pack skips it, lists it and picks it up on a second import after installing it.
22. With TalkBack, a pack row reads name, position and state, and "Move up" changes the order; at font scale 2.0 the page and picker have nothing clipped; with reduced motion an icon change has no transition; screenshot tests pass in light, dark, RTL and Left thumb side.

## 9. Out of scope for 1.0

Generated icons for apps no pack covers (background, mask and overlay layers); live clock icons; icons made by DastLauncher's own monochrome silhouettes; per-app or per-pack theming switches and tints; custom shapes and per-app shapes; an icon designer; browsing or installing packs from a store; packs from the work profile; disk caching of platform icons; sizes set apart from List density; hiding an app by icon; importing pack-specific settings from another launcher.

## 10. Open questions

1. **Pack author.** Android keeps no author for an installed app, so rule 4 shows the package name. *Recommended:* ship that; add an author line only if a documented, common metadata entry turns up.
2. **Platform icons on disk.** Rule 27 keeps them in memory only, so a cold start reads about 300 icons from the system. *Recommended:* measure in M7 on the maintainer's phone; add a disk cache of platform icons for personal and work entries only if the cold start is slower than the label cache's.
3. **Picker search and customisation.md rule 23.** That rule names the drawable and pack names only; rule 49 here adds app names. *Recommended:* amend rule 23 to defer to rule 49, since this spec wins where they overlap.
4. **Signature set.** Seven strings are declared, each in two forms (rule 1 and section 6). *Recommended:* ship these; add one only when a real pack fails to appear, and keep a test per string.
5. **Badge for private and clone entries.** Whether `getUserBadgedIcon` badges them is not confirmed. *Recommended:* test on an Android 15 and an Android 16 emulator in M8; if it does not, show those entries' platform icon from `getBadgedIcon` unchanged and skip the pack for them.
6. **Automatic theming of apps with no monochrome layer.** Android 16 QPR 2 does it for the system launcher. *Recommended:* not in 1.0 (rule 40); look again when documentation says a third-party launcher can use it.

## 11. Pack conventions (implementation)

These clauses extend section 2 for milestone M7 Wave 2. They are the contract in `docs/specs/icon-packs.md` alongside the behaviour above.

1. **Manifest.** `data/icons` declares every signature in section 6, including `com.fede.launcher.THEME_ICONPACK`, each as an action and as a main intent with that category. The merged app manifest is audited with `tools/check-merged-manifest.ps1`.

2. **Night drawables.** Pack drawables are read through `Resources` whose `Configuration.uiMode` matches the launcher's effective night mode (user theme plus system when the theme is System). Night `-night` variants follow the system without a separate pack setting.

3. **Finished-icon memory cache.** Keys include shape, themed switch, accent inputs and effective night mode. A change of night mode, wallpaper colours (when accent follows wallpaper), or non-wallpaper accent raises the icon loader revision and clears the in-memory cache in one step (rule 27).

4. **Generic fallback keys.** After an exact `ComponentInfo{package/activity}` match and before the platform icon, each pack is tried for generic keys. Items may use a lone `:KEY` component or `ComponentInfo{…}:KEY`. Keys are tried only in this order: `:FOLDER`, `:PHONE`, `:SMS`, `:CAMERA`, `:BROWSER`, `:CALENDAR`, `:CONTACTS`, `:EMAIL`, `:GALLERY`, `:MAPS`, `:MUSIC`, `:NEWS`, `:NOTES`, `:SETTINGS`, `:TODO`. A key runs only when the launcher classifies the entry as that kind (package, activity name, or Play category).

5. **Legacy composition ignored.** When the drawable an item names cannot be loaded, `iconback`, `iconmask`, `iconupon` and `scale` are not composed; the pack does not match that entry and lookup continues (rule 15).

6. **Adaptive pack art.** A pack drawable that decodes as an adaptive icon follows rule 17: Icon shape applies. With System shape the device's mask is used; with any other shape the pack layers are rasterised and clipped to that shape. Ordinary pack bitmaps and vectors still follow rule 34 (no plate, fitted, not cropped).

7. **Preset icon sources (API only).** `IconSourcePreset` in `data/icons` lists three stable ids for future settings: `system` (platform icons), `material_you` (themed monochrome from the platform when the themed switch is on), and `material_symbols` (bundled Material Symbols subset). Each has an English and Czech label resource. Category default symbols (`MaterialSymbolCategoryDefaults`) stay unwired until the picker wires them. No settings row uses these presets in 1.0.
