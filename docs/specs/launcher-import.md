# Importing a layout from another launcher

Status: planned for **1.1**, deliberately not in 1.0. The 1.0 release ships a clean `main`; reverse engineering
foreign formats and their edge cases would put the release at risk for no gain before the first phone test.
Sources: [the plan](../PLAN.md), [settings, backup and onboarding](settings-backup-onboarding.md),
[icon packs](icon-packs.md).

## 1. Purpose

The largest barrier to trying a new launcher is rebuilding a home screen from nothing. A launcher that reads the
old one's layout cuts that to seconds: the user picks the file they exported, sees what was found, and lands on a
home screen that already holds their favourites, folders, hidden apps, renames and icon pack.

Niagara is the first target because it shares this launcher's mental model — a list of favourites, folders, hidden
apps, custom names and an icon pack — so most of its layout maps one to one. Nova and Lawnchair follow, then the
open-source minimalists.

## 2. Behaviour

Only "what the home screen holds" is imported, never "how it looks": favourites, folders, hidden apps, custom
labels and the icon pack.

### Entry and picking

1. The entry point sits where the user is already thinking about a fresh start: the "Ready" screen next to
   "Restore from a backup file", and Settings > Backup afterwards. The row reads "Import from another launcher".
2. Picking a file uses the system document picker (`ACTION_OPEN_DOCUMENT`). No storage permission is requested and
   the file never enters the app's own storage.
3. The source is detected from the file, never asked for: extension and content first, the picker's display name
   second. An unsupported file ends in one line naming the formats that are supported.

### Preview and write

4. Before anything is written the preview states the result: "Found 8 favourites, 3 folders, 14 hidden apps and one
   icon pack — import?" with the same section toggles the backup restore uses.
5. Applications that are not installed are listed as skipped with their label and package, and are never written.
6. An icon pack that is not installed is skipped with one line; an installed one becomes the `ICON_PACK_PACKAGES`
   setting.
7. The import replaces the sections it covers and leaves the rest of the current layout alone. When the user
   already has favourites, the preview says so and offers to keep the current ones instead.
8. Every failure has its own sentence: unreadable archive, no layout found, a newer format version, and a file over
   the size limit. Nothing crashes and nothing is left half-applied.
9. After the write the user lands on home, and the snackbar offers undo for as long as the backup restore does.

### Sources

10. **Nova (`.novabackup`) and Lawnchair (`.lawnchairbackup`)** — a ZIP holding an SQLite database (`nova.db`,
    `launcher.db`) and an XML preferences file. Favourites come from the workspace tables (desktop container `0`,
    dock container `-100`), folders from their titles and members, the icon pack package from the preferences.
    Grid columns, spans and widget rows are ignored. Lawnchair 15+ reads Nova's backups the same way, which covers
    the shape of both files with an implementation to compare against.
11. **Niagara (`.nlb`)** — `NiagaraLauncherBackup-*.nlb` files carry favourites, folders, renames, the icon pack
    and settings in a closed, undocumented format that its author keeps changing. The reader is written against a
    set of real exports and is strictly defensive: it takes packages, folder names and renames, skips every part it
    does not recognise, and refuses cleanly instead of guessing when nothing parses (rule 8).
12. **Open-source minimalists (Kvaesitso, KISS, Olauncher)** — their formats are in their repositories, so each
    reader is a small module for favourites, hidden apps and tags or folders. Kvaesitso documents its backup and
    setup files; the documented format is used, not an internal one.

### Shape in the code

13. The backup module already models these five things and already validates, previews and applies them, so an
    import is a decoder, not a second storage path. A reader fills `BackupLayout` — `Favourite`, `BackupFolder`,
    `AppRename`, `HiddenApp`, `IconChoice` — plus the `ICON_PACK_PACKAGES` setting and wraps it in a
    `BackupDocument` naming the sections it filled. The intermediate type is `ExternalImportPlan` in
    `data/backup/external`; it is not persisted.
14. `planBackupImport` then does what it already does for a backup file: drops packages missing on this phone,
    resolves profiles, counts what fits and reports each skip with a reason. `BackupPreviewData` and
    `BackupApplier` render the preview and write the layout, so the import shares the backup's confirmation and
    undo instead of growing a parallel screen.
15. One surface is genuinely new: a source picker and the readers themselves.

## 3. States

1. **No file picked** — the row returns to Settings; nothing changes.
2. **Unsupported or unreadable file** — one line under the row, the picker can be opened again.
3. **Readable but empty** — "No layout found in this file"; the current layout is untouched.
4. **Newer format version** — "This file comes from a newer version"; the current layout is untouched.
5. **Partly readable** — the preview shows what was found and how many items were skipped, with the reason per
   item group.
6. **Nothing installed** — every app is skipped; the preview says so and the confirm button is disabled.
7. **Import in progress** — a determinate bar while the archive is read, then the write; back is disabled until the
   write ends.

## 4. Settings

1. No new setting. The entry is a row in Settings > Backup.
2. The preview carries the same section toggles as the backup restore: Favourites and folders, Renames, Hidden
   apps, Icon choices.
3. An import never changes a setting the user did not pick through those toggles.

## 5. Accessibility

1. The row and every preview line are reachable and readable by TalkBack; counts are one sentence, not a list of
   numbers read twice.
2. Skipped items are announced as a group with their count and the first three labels; the full list is a page.
3. Imported labels keep their own direction; a right-to-left name inside a left-to-right row is isolated, and the
   same in reverse.
4. The preview survives 200 % font scale and landscape without clipping the confirm button.
5. Reduced motion turns the progress bar into a plain progress state with no animation.

## 6. Platform notes

1. `ACTION_OPEN_DOCUMENT` with `CATEGORY_OPENABLE` (API 19+), so no `READ_EXTERNAL_STORAGE` and no
   `MANAGE_EXTERNAL_STORAGE`.
2. ZIP is read with `java.util.zip`; SQLite with `android.database.sqlite.SQLiteDatabase.openDatabase(…, OPEN_READONLY)`;
   preferences XML with `XmlPullParser` and DTD plus external entities disabled.
3. Every package is checked through `LauncherApps` and `PackageManager` before it is written, so an uninstalled app
   or a package from an old phone cannot enter the layout.
4. No new dependency and no network API; the module keeps the no-`INTERNET` rule.
5. Hard limits, because the input is a stranger's file: at most 32 MB compressed, 64 MB uncompressed and 512
   entries; entry names with `..`, an absolute path or a backslash separator refuse the archive; only the known
   database and preferences entries are read, by exact name, while streaming.
6. The database is opened on a copy in the cache directory, never in place, and parsing runs on the IO dispatcher.
7. minSdk 29 covers every API named here; nothing needs a newer level.

## 7. Data

1. No new persistent store. The result is the layout the launcher already keeps, so a reset still clears it.
2. Imported labels and folder names are user data with the same rule as a rename made by hand: they are written to
   the layout store and included in the next backup.
3. The foreign file is deleted from the cache when the import ends and is never copied into app storage.
4. Imported names are never logged.

## 8. Acceptance criteria

1. A Nova fixture yields the expected favourites, folders, hidden apps, renames and icon pack; grid data is absent
   from the plan.
2. A Lawnchair fixture yields the same five outputs.
3. A Kvaesitso fixture yields favourites, hidden apps and folders.
4. Two Niagara fixtures: the real shape yields the five outputs, the truncated one ends in state 3 or 4 and leaves
   the layout untouched.
5. An entry named `../../escape` refuses the archive; so does a 100 MB entry, a 1 000-entry archive, a non-database
   SQLite file and XML that declares a DTD.
6. A package that is not installed appears in the skipped list and is not written.
7. A planner test proves the import produces the same `ImportPlan` a native backup with the same five sections
   would.
8. Screenshot tests cover the preview with counts, the refusal state and the Settings row.
9. `tools/check-translations.py` stays at 0 problems and the new strings exist in English and Czech only, as usual.

## 9. Out of scope for 1.0

1. The whole feature; it ships in 1.1 at the earliest.
2. Grid, page and dock geometry, widgets and their placement.
3. Gestures, wallpapers, themes, clock styles and notification settings.
4. Writing any foreign format — export stays DastLauncher's own backup file.
5. Automatic migration without a file, which would need storage or accessibility access and conflicts with the
   privacy rules.

## 10. Open questions

1. **Niagara's format drift.** The `.nlb` reader can break with any Niagara release. *Recommended:* keep it behind
   one clearly named reader, cover it with the real and truncated fixtures, and treat "no layout found" as a
   supported outcome rather than a bug.
2. **Niagara settings inside the file.** Some parts look like settings we do not want. *Recommended:* ignore
   everything that is not one of the five outputs, even if a later analysis names more.
3. **Lawnchair variants.** The database name changed across Lawnchair generations. *Recommended:* accept both
   names and pick the first database that contains a workspace table.
4. **Kvaesitso and KISS versioning.** Their formats are public but not frozen. *Recommended:* one reader per
   project, each refusing a version it does not know.
5. **Work profile and Private Space.** Other launchers may hold work apps. *Recommended:* import them as skipped
   with a line naming the profile, since Private Space data is never carried across.
6. **Where the picker lives in the flow.** *Recommended:* Ready screen and Settings > Backup, one row, no second
   onboarding step; measure whether users find it before adding a card to the welcome screen.
