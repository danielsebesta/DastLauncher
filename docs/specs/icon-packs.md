# Icon packs, themed icons and icon shape

Functional spec for milestone M7. It follows the template and vocabulary in [README.md](README.md). Sources: the plan sections 1–5, the notes on Grace, Kvaesitso, Victoria, Ark and Pixel Launcher in research/, behavior checked in reference launchers, the specs [customisation.md](customisation.md), [app-index-and-profiles.md](app-index-and-profiles.md) and [settings-backup-onboarding.md](settings-backup-onboarding.md), and official Android documentation (section 6 says what was confirmed). Everything here is free.

## 1. Purpose

The user decides what the icon of every app looks like, once for all apps or per app, and never has to tell DastLauncher where to look.

- Installed icon packs are found automatically.
- One source is chosen for the whole launcher.
- Anything a pack does not cover keeps the app's own icon, reshaped to the user's shape and tinted to the accent.
- A single app can use any drawable of any installed pack or a picture from the phone.

The result changes as soon as the choice changes. It survives a pack update or removal without breaking a row, and a private app is never written anywhere.

## 2. Behavior

Words used in this spec:

- A **pack** is an installed icon pack.
- Its **mapping** says which drawable belongs to which app activity.
- A **drawable** is one named image in a pack.
- A **plate** is the filled shape behind an icon that cannot fill the shape itself.
- A **glyph** is a single-color monochrome image.
- An **entry** is as defined in [app-index-and-profiles.md](app-index-and-profiles.md) rule 1: package, activity and profile.

### 2.1 Which apps are icon packs

1. A pack is an installed app that declares one of the signatures in section 6. DastLauncher asks the system which apps declare them, through targeted `<queries>` entries. It never lists every installed app to find packs and does not hold `QUERY_ALL_PACKAGES` ([app-index-and-profiles.md](app-index-and-profiles.md) section 6).
2. Packs are looked up in the personal profile only. A pack installed only in a work profile is not offered. One pack serves the entries of every profile.
3. A pack is usable when its mapping can be read and holds at least one valid item: an app activity, and a drawable that the pack really contains. Items that fail either test are dropped one by one and the rest still count. A pack with no usable item changes nothing when it is chosen: every app keeps the icon of the next source.
4. Each pack shows its own icon and its name (the app's label). A themed pack also says so.
5. A pack with a drawable list but no usable mapping matches no app by itself, but its drawables can be picked for one app (rule 45).
6. Discovery and parsing run off the main thread:
   - at process start;
   - whenever the app index reports an added, removed or changed package ([app-index-and-profiles.md](app-index-and-profiles.md) rules 6–7);
   - when Settings > Icons opens;
   - and on each return to Home.

   No scan runs while a row is drawn.

### 2.2 Choosing the source

7. The page "Icons" has one choice in two cards: "Icon style" with "Material You" and "Default" (the apps' own icons), and below it "Icon packs" with every installed pack in alphabetical order, by the collator of [app-index-and-profiles.md](app-index-and-profiles.md) rule 21.
8. **Choice:** one source at a time, not an ordered list. Reason: the order of several packs was hard to explain and to predict, and an app that the pack misses can be given any icon by hand (rule 45).
9. A tap chooses the source at once and redraws Home. There is nothing to confirm.
10. **Choice:** "Material You" is the default, and installing a pack never chooses it. Reason: a user who installs an app has not asked to change every icon on Home.
11. A chosen pack that is no longer installed stays chosen. Lookup skips it, and it is used again when it is installed again.

### 2.3 Which icon an entry gets

12. An entry's icon is the first source in this table that gives one.

| Step | Source | Used when |
|---|---|---|
| 1 | The entry's own choice (rule 45) | The choice is a pack drawable or a picked image |
| 2 | A pack's drawable | The entry's choice is Automatic, and the chosen pack maps its package and activity |
| 3 | The platform's adaptive icon | The app has one |
| 4 | The platform's legacy icon | Otherwise |

13. A mapping matches on package and activity only. The profile plays no part. A mapping that writes the activity in its short form (a leading dot) matches the same activity as the full name.
14. A pack drawable is drawn at the icon size that List density sets ([customisation.md](customisation.md) rule 37). A vector is redrawn at that size. A bitmap is scaled, never cropped.
15. If the drawable a pack names for an entry cannot be loaded, the pack counts as not matching that entry and the next source is used. The user sees no error.
16. **Choice:** an app that no pack covers keeps its platform icon. DastLauncher draws no pack background, mask or recoloring behind it. Reason: most current packs ship none, a mixed list is honest, and the user can pick a drawable for any app by hand.
17. A drawable that is itself an adaptive icon is treated as an app's adaptive icon: Icon shape (rule 31) applies to it. Every other pack drawable follows rule 34.
18. What the chosen pack does not cover keeps the next source of rule 12, never the art of another installed pack. There is one exception: a list of several packs left by an early version or its backup still fills gaps in its old order until another source is chosen.

### 2.4 Calendar icons

19. A pack can map an app to a set of day drawables, one for each day of the month, 1 to 31. The entry then shows the drawable for today's local date instead of the pack's plain drawable.
20. While Home is visible, the day changes at local midnight and when the date, the time or the time zone is changed. Every visible calendar icon follows within 1 s. On each return to Home the day is checked again. Nothing runs while Home is not visible.
21. If the pack does not have today's drawable, its plain drawable for the entry is used, and if that fails, the next source. DastLauncher draws no day numbers of its own, and live clock icons are not in 1.0 (section 9).

### 2.5 Profiles and Private Space

22. The system's work badge is added over the finished icon, after pack, shape and theme, for work and clone entries ([app-index-and-profiles.md](app-index-and-profiles.md) rules 41 and 47). The shape never clips the badge.
23. A choice belongs to one entry, so the personal and the work copy of an app can differ. Choices follow [app-index-and-profiles.md](app-index-and-profiles.md) rules 13–14 and 18: they are kept for 30 days after the entry is gone, and deleted at once with a removed profile.
24. Private entries use the pack, the shape and the theme like any other, in memory only. They have no choice of their own and no picker ([app-index-and-profiles.md](app-index-and-profiles.md) rule 56). They never write a cache row (rule 26), leave memory within 1 s of the lock (rule 53 of that spec), and no log line names them.

### 2.6 Caching and refresh

25. **Pack index, on disk.** For each pack it stores:
    - the version stamp;
    - whether the pack could be read;
    - whether it is themed;
    - the drawable count;
    - the drawable list in the pack's own category order;
    - the mapping from package and activity to drawable;
    - the calendar prefixes.

    It holds the whole pack, so it says nothing about which apps are installed. It is written in one transaction per pack, so a half-read pack is never seen.
26. **Pack bitmaps, on disk.** A pack drawable rasterized at the row icon size, keyed by pack package, version stamp, drawable name and pixel size.
    - The key has no entry and no profile.
    - The bitmap is never shaped, tinted or badged.
    - Only personal and work entries write one. A Private Space entry never does.
    - The cache is capped at 20 MB. The least recently used bitmap is removed first.
27. **Memory**
    - **Finished icons** are kept, keyed by entry, source, shape, accent, effective theme and size. Platform icons are not cached on disk in 1.0 (open question 2). A change of shape, accent, density or order drops the affected keys and redraws in one step.
    - **Prefetch:** icons are fetched ahead through one queue with two lanes.
      - The rows on screen (and the next few) go first and replace any older window that is still waiting.
      - The warmup of every listed app follows in small batches. It pauses whenever rows on screen ask, resumes where it stopped, and starts only once the shape and colors that Home draws with are known, so its icons are the ones Home asks for.
    - **First screen:** the icons of Home's first screen (at most 12 favorites, home-and-rail rule on coming back) are also held outside the size-limited cache, so they survive the image loader's own trim when Home goes to the background. They are dropped when the app is updated or forgotten, and under critical memory pressure (`TRIM_MEMORY_RUNNING_CRITICAL`, `TRIM_MEMORY_COMPLETE`).
    - A private entry's icon is never held (app-index rule 63) (maintainer decision, 2026-12-21).
28. **Invalidation.** A pack whose version stamp (version code with last update time) has changed is read again. The old index and bitmaps are still used until the new index is ready, then both are replaced in one step. A pack that is uninstalled loses both at once. Neither case touches settings or per-app choices.
29. **Guarantee:** a pack that is installed, updated or removed shows up on the Icons page within 1 s of the system event, or at the latest on the next return to Home. For the chosen pack, every visible icon is correct within 2 s of the event, with 300 apps and 5 000 mapped items on the reference emulator. Home never waits for a parse.

### 2.7 Shape, plates and themed icons

30. **Fitting the foreground.** An adaptive icon's foreground is measured against the chosen shape.
    - Its drawing may reach past the shape's inner circle (the teeth of a burst or cookie, or the corners of a square logo on a circle). Then only the foreground is scaled down around the center, by at most a quarter, so the drawing fits inside with a small margin. The background still fills the shape.
    - A foreground that is itself a plate covering the tile is left as it is.

    "Icon shape" applies to icons that DastLauncher draws from layers: platform adaptive icons, legacy icons on a plate, picked images, and the letter tile (rule 58). It does not change a pack's own art (rule 34).
31. Options: System (default), then the classic outlines Circle, Squircle, Rounded square, Square and Teardrop, then the six expressive shapes Cookie 4, Cookie 7, Clover 4, Arch, Soft burst and Pebble ([home-design-brief.md](home-design-brief.md) section 12). Every outline is a token in the design-system module, not a value in feature code. The expressive ones wrap `MaterialShapes` (`graphics-shapes`). The layers are scaled so that the part the mask shows fills the icon box.
32. System uses the device's own mask, so icons match the rest of the phone. If the mask cannot be read, Rounded square is used.
33. None of the shapes clips the 66 dp safe zone of the 108 dp layers. Circle may clip an icon whose art goes outside the safe zone, as on the system launcher.
34. **A pack's own bitmap gets no plate and no mask.** It is drawn as the pack drew it, filling the icon box, with transparent corners left transparent. Reason: a pack draws its own shape and background. Masking it again clips art, and a plate shows through where the pack wanted none.
35. **Legacy icons.** A legacy icon is scaled to fit inside the safe zone, centered on a plate, and masked. Before that it is fitted by its own drawing, not its canvas:
    - The visible bounds are centered and scaled to fill the tile, at most 2.5×, so that a tiny drawing is not enlarged into a blur.
    - A drawing that fills its bounds (a square) is scaled to 88–100 %, so it looks as large as a round one.

    As a result, icons drawn with wide margins or with no margins end up the same size (maintainer request, 2026-12-21). The plate uses `surfaceContainerHigh` ([customisation.md](customisation.md) rule 21), follows the effective theme live, and scales with the icon.
35a. **Web apps and pinned shortcuts**
    - A web app that the browser installs as a package (a WebAPK) is an ordinary app and needs nothing special.
    - A web app that the browser only pins is a shortcut. Its picture is read without the badge of the browser (`LauncherApps.getShortcutIconDrawable`, never the badged variant) and drawn like an app's:
      - A maskable or adaptive picture (an adaptive drawable, or one the browser marks as adaptive) fills the chosen shape full bleed without a plate. Its foreground is not scaled down as rule 30 does for apps.
      - A plain picture stays whole on a plate (rule 35).
      - In the "Material You" look it becomes a glyph in the wallpaper's colors.
      - Contrast and inversion apply as well.
    - A badge that a browser draws into the picture itself is not removed: nothing tells it apart from the picture, and cutting a corner would damage every other icon (maintainer decision, 2026-12-24).
36. An adaptive icon never gets a plate. Its own background layer fills the shape. A picked image is center-cropped to a square and drawn through the shape, with no plate.
37. Notification dots, progress rings and badges sit above the shaped icon and are not clipped by it.
38. Icons are themed on every API level unless "Default" is chosen ([customisation.md](customisation.md) rule 20). There is no switch per pack.
39. **Glyph source.**
    - On Android 13 and later (API 33+), an entry whose adaptive icon has a monochrome layer shows that layer as a glyph on a plate. Its other layers are not drawn.
    - An entry without one, and every entry below API 33, shows a glyph lifted from its icon ([customisation.md](customisation.md) rule 21a).
    - A lifted glyph is computed once, from the icon drawn at one fixed size, and only the finished glyph is scaled.
    - Whether an app's own monochrome layer is usable is also judged at that size. The steps depend on thresholds, so working at the shown size gave the list and the App sheet different glyphs of one icon.
40. A themed glyph is drawn in `onSecondaryContainer` on a `secondaryContainer` plate ([customisation.md](customisation.md) rule 21), and follows the accent and the effective theme live. Every glyph source (a monochrome layer, a themed pack's glyph, a lifted or tonal glyph) is measured, centered by its own drawing and scaled to one size, with no further inset in the UI (maintainer feedback from the phone, 2026-12-20, 2026-12-21 and 2026-12-23):
    - **What counts as the drawing:** pixels with at least a quarter of the strongest alpha, without specks. Faint leftovers of a removed plate and single stray pixels do not move the center or the size.
    - **Size:** the longer side of a thin drawing takes 58 % of the icon, and that of a dense one 53 %, so an outlined and a filled icon look the same size.
    - **Safe circle:** no pixel of the drawing reaches further from the center than 90 % of the radius that fits inside the notches of the chosen shape. A square box is not enough: the tips of an X lie in its corners. Square shapes use their own box instead.
    - The whole 108 dp layer is measured, not only the part a mask shows, so a layer drawn too large is scaled down instead of cut.

    Reason: apps leave very different margins inside their monochrome layer (Google Drive's glyph covers about a third of its canvas), so a fixed inset on top of the layer drew some glyphs tiny (maintainer feedback, 2026-12-20). An entry with no monochrome layer keeps its normal icon, unchanged and unplated. **Choice:** a mixed list, and no glyph drawn by DastLauncher ([customisation.md](customisation.md) rule 20). Reason: a generated silhouette is wrong for many apps. Bundled symbols and monograms use the same plate and tint as a themed glyph. DastLauncher never inks a silhouette from an app's colors: an app without a monochrome layer keeps its own color icon.
41. Withdrawn: the themed look no longer depends on the Android version (rule 39).
42. A themed pack is a pack that declares the themed signature (section 6). Its drawables are glyphs and are drawn as in rule 40, and its row has the tag "Themed".
43. The order is: the entry's choice, the chosen pack (a themed pack's glyph is tinted, an ordinary pack's art is used as it is), the platform's monochrome layer, then a glyph lifted from the icon. So an ordinary pack's art has priority over the monochrome layer.
44. A drawable picked from a themed pack follows rule 42. A drawable picked from an ordinary pack, a picked image and "App icon" ([customisation.md](customisation.md) rule 22) are never tinted. "App icon" still takes the shape and is themed.

### 2.8 Per-app icon and the picker

45. Each entry has one choice:
    - Automatic (default);
    - "App icon" (skip step 2 of rule 12);
    - one drawable of an installed pack;
    - or a picked image.

    It is stored as a reference on the entry ([app-index-and-profiles.md](app-index-and-profiles.md) rule 37). A pinned or listed shortcut also has an icon choice of its own from the same picker, stored by package, shortcut ID and profile kind. For a shortcut, Automatic uses the shortcut's own icon. Automatic keeps a maskable web app icon full bleed and masks it with the chosen shape like an adaptive icon. A legacy shortcut icon keeps its plate.
46. The picker is described in [customisation.md](customisation.md) rules 22–25. It is offered for personal and work entries and never for a private one. A choice is saved at once ([customisation.md](customisation.md) rule 24). "Reset icon" and "Automatic" both delete the reference.
47. A pack drawable is stored as the pack's package and the drawable's name. The pack does not have to be the chosen one. If the pack is removed, the reference is kept ([app-index-and-profiles.md](app-index-and-profiles.md) rule 37) and the entry shows its Automatic icon until the pack returns.
48. A picked image:
    - is read once from the system photo picker ([customisation.md](customisation.md) rule 25);
    - is center-cropped to a square and scaled down to at most 512 px a side;
    - is written as a file in private storage with a random name that says nothing about the app.

    The picker's address is not kept. Resetting or replacing the choice deletes the file, and so does deleting the entry's customizations. The file is in no backup channel (rule 65).
49. Search in the picker covers every installed pack at once and filters while the user types. A drawable matches by:
    - its own name;
    - its pack's name;
    - and the shown name, system label and original name of every installed entry that the pack maps it to.

    Case, accents, underscores and hyphens are ignored. Typing "mail" finds the drawable mapped to Gmail, whatever the file is called. This extends [customisation.md](customisation.md) rule 23 (open question 3).
50. Results are listed under each pack's name, the chosen pack first, the others alphabetically. A query with no match shows "No icons match" and the query.
51. Without a query, each pack's section starts with "Suggested" (the pack's own drawable for this entry, if it has one), then the pack's categories in its own order, then drawables that its list does not group. The section header shows the pack's name, its icon count (rule 4) and its tags.
52. Previews: each cell draws the drawable at 48 dp as it will look in a row. Pack art is shown as it is (rule 34), and a themed pack's glyph is tinted as on home. Cells are decoded when they scroll into view and show an empty plate until then. The grid never decodes a whole pack.
53. A drawable that cannot be decoded shows a crossed placeholder in its cell and cannot be chosen. The rest of the grid is not affected.

### 2.9 Failures and edge cases

54. **Pack uninstalled while chosen.** Within 1 s of the removal event the next source takes over for every entry that used it, with no blank frame. The pack stays chosen (rule 11). Per-app references stay (rule 47).
55. **Pack update breaks the mapping.** If the new mapping cannot be read, the old index is discarded and its entries use the next source. The read is retried after 1, 3 and 10 s, then on each return to Home. If the mapping can be read but an item's drawable is gone, only that entry uses the next source (rule 15).
56. **Picked drawable gone from its pack.** The entry shows its Automatic icon and keeps the reference, so the icon returns if a later update restores the drawable. The picker shows the entry as Automatic.
57. **Picked image missing or unreadable.** The entry shows its Automatic icon, and the picker shows Automatic selected. The reference stays until the user chooses again or resets.
58. **Entry with no icon at all.** If the system gives no usable icon, the entry shows a letter tile: the first letter of its shown name in `onSurface` on a `surfaceContainerHigh` plate, shaped like other icons. It is never blank.
59. **Out of memory or a corrupt drawable.** The failing source is skipped and the chain continues. The same entry does not retry until the next cache change or return to Home.
60. **Cache cannot be written** (disk full, process killed during a write): icons are still drawn from memory, the write is skipped, and no half-written pack index or bitmap is read back.

### 2.10 Reset and backup

61. "Reset this section" on Icons sets the source back to Material You and Icon shape to System, with the Undo of [settings-backup-onboarding.md](settings-backup-onboarding.md) rule 42. It does not change per-app choices, as [customisation.md](customisation.md) section 4 says.
62. "Reset all settings" does the same for these rows and keeps per-app choices ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 41). An action that resets every per-app icon at once is planned and not built. A single app is reset in its icon picker.
63. An export contains the chosen source and the shape by stable names, and each entry's pack choice as pack package and drawable name ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 44).
64. An import skips packs and per-app choices whose pack is not installed and lists them in the report. Importing again after installing the pack picks them up ([settings-backup-onboarding.md](settings-backup-onboarding.md) rules 54 and 57). An unknown shape name falls back to System and is listed.
65. **Picked images are never exported.** The entry of a picked image is exported as Automatic, and the export screen says how many images were left out. Caches are never exported ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 45).
66. Nothing about Private Space is stored, so no backup channel can contain it. Android's own backup and device transfer are off ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 63).

## 3. States

| State | What shows | Way out |
|---|---|---|
| No icon pack installed | The page lists "Material You" and "Default" | Install one from any source; DastLauncher does not link a store |
| Pack installed, not chosen | In the list, not selected | Tap it |
| Pack being read | Home unchanged | It finishes (rule 29) |
| Pack not readable | Its entries use the next source | Retry runs by itself (rule 55) |
| Pack with no usable icons | Every app keeps the icon of the next source | Choose another source |
| Pack with drawables but no mapping | Changes no app by itself | Pick its drawables for one app |
| Chosen pack uninstalled | Icons of the next source | Install it again, or choose another source |
| App without a monochrome layer | A glyph lifted from its icon, on a plate | None needed |
| Picked image or pack drawable missing | The Automatic icon; reference kept | Choose again or "Reset icon" |
| Entry with no icon | Letter tile (rule 58) | None needed |
| Picker with no pack installed | "Automatic", "App icon", "Pick an image" and "No icon packs installed" | Use the first three |
| Picker search finds nothing | "No icons match" and the query | Edit the query |
| Private Space locked | Nothing about its icons exists (rule 24) | Unlock |

## 4. Settings

Both rows are in Settings > Icons, in the group named in [customisation.md](customisation.md) rule 1. The defaults here do not change the defaults that other specs set: "Show icons" On, "Show labels" On, List density Comfortable, Thumb side Right.

| Section | Setting | Control | Default |
|---|---|---|---|
| Icons | Icon pack (rule 7) | One choice from a list | Material You |
| Icons | Icon shape | List picker: the shapes of rule 31 | System |

"Reset this section" on Icons: rule 61. Settings search finds these rows by their titles and these synonyms:

- Icon pack: icon set, theme pack, restyle icons.
- Icon shape: round icons, circle icons, squircle, mask.

"Icon theme" and "monochrome" find Material You ([customisation.md](customisation.md) section 4).

## 5. Accessibility

- **TalkBack.** A pack row reads its name, its second line and whether it is selected. Rows in the app list and on Home read the app's label, as before; their icons are not announced. Picker cells read the drawable name, and "Suggested" when it applies. Section headers are headings.
- **Switch Access.** Each source is one selectable row. Nothing needs dragging.
- **Large text.** Pack rows wrap. Picker cells stay at 48 dp or larger and the grid has fewer columns.
- **Reduced motion.** Icon changes swap with no transition, as in [customisation.md](customisation.md) section 5. Otherwise there is a short crossfade.
- **RTL.** The pack list and the picker follow the layout direction. Icons are never mirrored; a pack's art is drawn as it is.
- **Contrast.** The themed glyph and plate use the scheme's `onSecondaryContainer` and `secondaryContainer`, so the 4.5:1 of [customisation.md](customisation.md) rule 17 applies to them. Tags are text, never color alone.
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

**Signatures.** Packs follow community conventions, not an Android document. DastLauncher declares each as an intent action and as a main-action intent with that category, which is fourteen narrow `<queries>` entries (seven signatures × two forms).

- Actions: `org.adw.launcher.THEMES`, `com.novalauncher.THEME`, `com.gau.go.launcherex.theme`, `com.fede.launcher.THEME_ICONPACK`.
- Categories: `com.anddoes.launcher.THEME`, `com.teslacoilsw.launcher.THEME`.
- Themed packs: `app.lawnchair.icons.THEMED_ICON`.

These strings are the other apps' public interface. They are listed because compatibility needs the exact text.

**Mapping files.** By convention, a pack publishes:

- its mapping as an `appfilter` file in its xml resources, its raw resources or its assets, with one item per app naming a component in `ComponentInfo{package/activity}` form and a drawable;
- its drawable list as `drawable` in xml resources or assets, grouped by category;
- a `calendar` element with a drawable-name prefix and days 1–31;
- and optional `scale`, `iconback`, `iconmask` and `iconupon` elements. Section 11 says that 1.0 ignores them when a named drawable cannot be loaded.

What is confirmed and what is not:

- Confirmed:
  - `<queries>` entries match by action, category and data and make the matching apps visible.
  - `getUserBadgedIcon` badges a managed profile.
  - Adaptive layers are 108 dp with a 66 dp safe zone that is never clipped.
  - `getMonochrome` is API 33 and `createWithAdaptiveBitmap` is API 26.
- **Not confirmed in official documentation:**
  - Every signature above and every convention under "Mapping files", including whether a pack declares a signature as an action or a category (hence both forms).
  - The 72 dp visible window inside the 108 dp layers, which rule 31 assumes only as "the part the mask shows".
  - Whether `getUserBadgedIcon` badges private and clone profiles (open question 5).
  - Whether the platform's own theming of apps without a monochrome layer (Android 16 QPR 2) is available to a third-party launcher.
  - That reading a pack's resources by name works for every pack. It works in practice and is the only way the platform offers.
  - Which API reports a pack-only package change when the pack has no launcher activity. The snapshot on return to Home covers it (rule 29).

## 7. Data

- **DataStore (settings):** the package name of the chosen pack (stored as a list; empty means one of the two built-in styles), whether the apps' own icons are shown, and Icon shape. Unknown values fall back to the defaults.
- **Room:** each entry's choice as a reference: Automatic, "App icon", pack package and drawable name, or the name of a picked-image file. It is keyed by entry identity with the profile serial ([app-index-and-profiles.md](app-index-and-profiles.md) section 7), personal and work only. Room also holds the pack index (rule 25).
- **Files:** picked images, in private storage (rule 48). The pack bitmap cache, in the cache directory (rule 26), which the system may clear.
- **Memory only:** finished icons, parse state and retry timers, and every icon and key of a Private Space entry.
- **Backup export:** the stable names of rule 63. It does not include the picked images, the pack index, the bitmap cache or anything private.

## 8. Acceptance criteria

1. With two fake packs installed, the Icons page lists "Material You", "Default" and both packs in alphabetical order, with "Material You" selected. The manifest has no `QUERY_ALL_PACKAGES`.
2. A tap on a source selects it and redraws Home without a confirmation. The previous source is no longer selected.
3. An app mapped in the chosen pack shows its drawable; choosing the other pack swaps it. An app that the chosen pack does not map shows its themed glyph, even when the other pack maps it.
4. An app mapped by no pack shows the platform icon with no pack background. A pack drawable is drawn with no plate and no mask, in every shape.
5. A pack whose named drawable is missing for one app: that app uses the next source; the other apps keep the pack icons; no message is shown.
6. A work copy of a mapped app shows the same pack drawable with the system's work badge on top, not clipped. Giving only the work copy a custom icon leaves the personal copy unchanged.
7. A calendar-mapped app shows the drawable for today. When the clock is moved past midnight, every visible calendar icon changes within 1 s. With a pack that does not have that day, the plain drawable shows.
8. Shape: every shape of rule 31, System included, redraws the sample pane and Home in one frame. A legacy icon sits on a `surfaceContainerHigh` plate, an adaptive icon has no plate, and a picked image fills the shape with no plate.
9. API 33: an app with a monochrome layer shows it as `onSecondaryContainer` on `secondaryContainer`. An app without one shows a lifted glyph in the same colors. Changing the accent recolors both live.
10. API 29–32 with no themed pack: every app shows a lifted glyph. With a themed pack chosen, its glyphs are tinted.
11. With an ordinary pack chosen, an app that the pack covers shows the pack art untinted, and an app that it does not cover shows its themed glyph.
12. The picker for a work entry offers "Automatic", "App icon", "Pick an image" and a section per installed pack. There is no picker for a private entry. Searching "mail" finds the drawable mapped to a mail app whatever its file name. Accents, case, underscores and hyphens are ignored.
13. The picker opens on "Suggested" when the pack maps the entry. Scrolling a grid of 5 000 drawables decodes no more than the visible cells and one screen of look-ahead.
14. "Pick an image" with the fake picker writes one square file of at most 512 px to private storage with a random name. A canceled picker changes nothing. Resetting deletes the file. The manifest has no storage permission.
15. Uninstalling the chosen pack changes every entry that used it to the next source within 1 s with no blank frame. Reinstalling it restores the icons and every per-app choice.
16. Updating a pack with the same drawables changes nothing visible. Updating it to an unreadable mapping falls back to the next source. A later fixed update restores the icons within 2 s.
17. A pack installed while the Icons page is open is listed within 1 s. The reference run (300 apps, 5 000 mapped items) shows every visible icon of a changed pack correct within 2 s, and Home stays scrollable all the time.
18. The pack index and bitmap cache hold no row for a Private Space app after unlock, launch, lock and process kill. A grep of the database, files and cache directories finds no private package name, and memory holds no private icon 1 s after the lock.
19. An entry whose system icon is null shows the letter tile. No entry is ever blank.
20. "Reset all settings" restores Material You and the System shape and keeps per-app choices. Undo restores both.
21. An export holds the chosen source, shape and each pack choice by name, and no picked image, index or cache. The entry of a picked image is exported as Automatic and the export screen counts it. An import on a phone without one pack skips it, lists it, and picks it up on a second import after the pack is installed.
22. With TalkBack, a pack row reads its name, second line and state. At font scale 2.0 nothing is clipped on the page or in the picker. With reduced motion an icon change has no transition. Screenshot tests pass in light, dark, RTL and Left thumb side.

## 9. Out of scope for 1.0

- Generated icons for apps that no pack covers (background, mask and overlay layers).
- Live clock icons.
- Icons made by DastLauncher's own monochrome silhouettes.
- Per-app or per-pack theming switches and tints.
- Custom shapes and per-app shapes.
- An icon designer.
- Browsing or installing packs from a store.
- Packs from the work profile.
- Disk caching of platform icons.
- Sizes set separately from List density.
- Hiding an app by icon.
- Importing pack-specific settings from another launcher.

## 10. Open questions

1. **Pack author.** Android keeps no author for an installed app, so rule 4 shows the package name. *Recommended:* ship that. Add an author line only if a documented, common metadata entry appears.
2. **Platform icons on disk.** Rule 27 keeps them in memory only, so a cold start reads about 300 icons from the system. *Recommended:* measure in M7 on the maintainer's phone. Add a disk cache of platform icons for personal and work entries only if the cold start is slower than the label cache's.
3. **Picker search and customisation.md rule 23.** That rule names the drawable and pack names only. Rule 49 here adds app names. *Recommended:* amend rule 23 to defer to rule 49, since this spec has priority where they overlap.
4. **Signature set.** Seven strings are declared, each in two forms (rule 1 and section 6). *Recommended:* ship these. Add one only when a real pack fails to appear, and keep a test per string.
5. **Badge for private and clone entries.** It is not confirmed whether `getUserBadgedIcon` badges them. *Recommended:* test on an Android 15 and an Android 16 emulator in M8. If it does not, show those entries' platform icon from `getBadgedIcon` unchanged and skip the pack for them.
6. **Automatic theming of apps with no monochrome layer.** Android 16 QPR 2 does it for the system launcher. *Recommended:* not in 1.0 (rule 40). Look again when documentation says a third-party launcher can use it.

## 11. Pack conventions (implementation)

These clauses extend section 2 for milestone M7 Wave 2. Together with the behavior above, they are the contract in `docs/specs/icon-packs.md`.

1. **Manifest.** `data/icons` declares every signature in section 6, including `com.fede.launcher.THEME_ICONPACK`, each as an action and as a main intent with that category. The merged app manifest is audited with `tools/check-merged-manifest.ps1`.

2. **Night drawables.** Pack drawables are read through `Resources` whose `Configuration.uiMode` matches the launcher's effective night mode (the user theme, plus the system setting when the theme is System). Night `-night` variants follow the system without a separate pack setting.

3. **Finished-icon memory cache.** Keys include shape, accent inputs and effective night mode. A change of night mode, wallpaper colors (when the accent follows the wallpaper), or non-wallpaper accent raises the icon loader revision and clears the in-memory cache in one step (rule 27).

4. **Generic fallback keys.** After an exact `ComponentInfo{package/activity}` match and before the platform icon, each pack is tried for generic keys. Items may use a lone `:KEY` component or `ComponentInfo{…}:KEY`. Keys are tried only in this order: `:FOLDER`, `:PHONE`, `:SMS`, `:CAMERA`, `:BROWSER`, `:CALENDAR`, `:CONTACTS`, `:EMAIL`, `:GALLERY`, `:MAPS`, `:MUSIC`, `:NEWS`, `:NOTES`, `:SETTINGS`, `:TODO`. A key is used only when the launcher classifies the entry as that kind (package, activity name, or Play category).

5. **Legacy composition ignored.** When the drawable that an item names cannot be loaded, `iconback`, `iconmask`, `iconupon` and `scale` are not composed. The pack does not match that entry and lookup continues (rule 15).

6. **Adaptive pack art.** A pack drawable that decodes as an adaptive icon follows rule 17: Icon shape applies. With the System shape the device's mask is used. With any other shape the pack layers are rasterized and clipped to that shape. Ordinary pack bitmaps and vectors still follow rule 34 (no plate, fitted, not cropped).

7. **Preset icon sources (API only).** `IconSourcePreset` in `data/icons` lists the two built-in sources: `material_you` (themed glyphs, the default) and `original` (the apps' own icons). Each has an English and Czech label resource. Category default symbols (`MaterialSymbolCategoryDefaults`) stay unwired. No settings row uses these presets in 1.0.

## Missing icons

When a pack is selected, Missing icons lists visible apps without usable artwork across the configured pack order. A valid per-app choice takes precedence. Selecting an app opens the replacement picker and offers Undo after a successful change. Hidden, archived, paused and Private Space apps stay out of the list.
