# Importing a layout from another launcher

Status: planned for **1.1**. It is deliberately not in 1.0.

- Niagara cannot be read at all (rule 11). Instead, the setup guide offers a quick way to rebuild its list.
- The 1.0 release ships a clean `main`. Reverse engineering other apps' formats and their edge cases would put the
  release at risk, with no gain before the first phone test.

Sources: the plan, [settings, backup and onboarding](settings-backup-onboarding.md),
[icon packs](icon-packs.md).

## 1. Purpose

The biggest reason people do not try a new launcher is that they must rebuild their home screen from nothing. A
launcher that can read the old layout makes this take seconds:

- the user picks the file they exported,
- sees what was found,
- and gets a home screen that already has their favorites, folders, hidden apps, renames and icon pack.

Nova and Lawnchair are the first targets, then the small open-source launchers. Niagara is the closest to the way
this launcher works, but it encrypts its backup.

## 2. Behavior

The import takes only what the home screen holds: favorites, folders, hidden apps, custom labels and the icon pack.
It never takes how the home screen looks.

### Entry and picking

1. The entry point is where the user is already thinking about a fresh start: the Origin step of the setup guide,
   next to "Restore a DastLauncher backup". Later it is in Settings > Backup. The row reads
   "Import from another launcher".
2. The user picks a file with the system document picker (`ACTION_OPEN_DOCUMENT`). No storage permission is requested,
   and the file never enters the app's own storage.
3. The app detects the source from the file and never asks for it. It checks the extension and content first, and the
   picker's display name second. For an unsupported file, one line names the supported formats.

### Preview and write

4. Before anything is written, the preview states the result: "Found 8 favorites, 3 folders, 14 hidden apps and one
   icon pack — import?" It has the same section toggles that the backup restore uses.
5. Apps that are not installed are listed as skipped, with their label and package. They are never written.
6. An icon pack that is not installed is skipped, with one line about it. An installed one becomes the
   `ICON_PACK_PACKAGES` setting.
7. The import replaces the sections it covers and does not change the rest of the current layout. If the user already
   has favorites, the preview says so and offers to keep the current ones instead.
8. Every failure has its own sentence: unreadable archive, no layout found, a newer format version, and a file over
   the size limit. Nothing crashes, and nothing is left half-applied.
9. After the write, the user lands on home. The snackbar offers undo for as long as the backup restore does.

### Sources

10. **Nova (`.novabackup`) and Lawnchair (`.lawnchairbackup`)**: a ZIP that holds an SQLite database (`nova.db`,
    `launcher.db`) and an XML preferences file.
    - Favorites come from the workspace tables (desktop container `0`, dock container `-100`).
    - Folders come from their titles and members.
    - The icon pack package comes from the preferences.
    - Grid columns, spans and widget rows are ignored.

    Lawnchair 15+ reads Nova's backups the same way. This covers the structure of both files and gives an
    implementation to compare against.
11. **Niagara (`.nlb`) is not readable.** `NiagaraLauncherBackup-*.nlb` files are encrypted:
    - After a short header (`nlb` and a version byte) comes a random 16-byte block, then a body whose length is a
      multiple of 16.
    - Two backups of the same layout share no more bytes than random data does.

    Only Niagara has the key. So there is no reader, and none may be written that needs a key taken from another app.
    DastLauncher recognizes the header and says so in one sentence, both in the backup import and in the setup guide.
    It offers the default and most used apps to tick instead
    ([settings, backup and onboarding](settings-backup-onboarding.md) rule S4). If Niagara ever offers an open export,
    this is the rule to change.
12. **Small open-source launchers (Kvaesitso, KISS, Olauncher)**: their formats can be read in their repositories, so
    each reader is a small module for favorites, hidden apps, and tags or folders. Kvaesitso documents its backup and
    setup files. Use the documented format, not an internal one.

### Shape in the code

13. The backup module already models these five things, and it already validates, previews and applies them. So an
    import is a decoder, not a second storage path.
    - A reader fills `BackupLayout` (`Favourite`, `BackupFolder`, `AppRename`, `HiddenApp`, `IconChoice`) and the
      `ICON_PACK_PACKAGES` setting.
    - It wraps the result in a `BackupDocument` that names the sections it filled.
    - The intermediate type is `ExternalImportPlan` in `data/backup/external`. It is not persisted.
14. `planBackupImport` then does what it already does for a backup file: it drops packages that are missing on this
    phone, resolves profiles, counts what fits and reports each skip with a reason. `BackupPreviewData` and
    `BackupApplier` render the preview and write the layout. So the import shares the backup's confirmation and undo,
    and there is no second, parallel screen.
15. Only one part is really new: a source picker and the readers themselves.

## 3. States

1. **No file picked**: the user returns to the row in Settings. Nothing changes.
2. **Unsupported or unreadable file**: one line under the row. The picker can be opened again.
3. **Readable but empty**: "No layout found in this file". The current layout is not changed.
4. **Newer format version**: "This file comes from a newer version". The current layout is not changed.
5. **Partly readable**: the preview shows what was found and how many items were skipped, with the reason for each
   group of items.
6. **Nothing installed**: every app is skipped. The preview says so, and the confirm button is disabled.
7. **Import in progress**: a determinate progress bar while the archive is read, then the write. Back is disabled
   until the write ends.

## 4. Settings

1. No new setting. The entry is a row in Settings > Backup.
2. The preview has the same section toggles as the backup restore: Favorites and folders, Renames, Hidden apps,
   Icon choices.
3. An import never changes a setting that the user did not select with those toggles.

## 5. Accessibility

1. TalkBack can reach and read the row and every preview line. Counts are read as one sentence, not as a list of
   numbers read twice.
2. Skipped items are announced as a group, with their count and the first three labels. The full list is on its own
   page.
3. Imported labels keep their own text direction. A right-to-left name inside a left-to-right row is isolated, and
   the same applies in reverse.
4. At 200 % font scale and in landscape, the preview does not clip the confirm button.
5. With reduced motion, the progress bar is a plain progress state with no animation.

## 6. Platform notes

1. `ACTION_OPEN_DOCUMENT` with `CATEGORY_OPENABLE` (API 19+), so no `READ_EXTERNAL_STORAGE` and no
   `MANAGE_EXTERNAL_STORAGE`.
2. ZIP is read with `java.util.zip`; SQLite with `android.database.sqlite.SQLiteDatabase.openDatabase(…, OPEN_READONLY)`;
   preferences XML with `XmlPullParser` and DTD plus external entities disabled.
3. Every package is checked with `LauncherApps` and `PackageManager` before it is written. So an uninstalled app, or a
   package from an old phone, cannot enter the layout.
4. No new dependency and no network API. The module keeps the no-`INTERNET` rule.
5. The input is a file from an unknown source, so there are hard limits:
   - at most 32 MB compressed, 64 MB uncompressed and 512 entries;
   - an entry name with `..`, an absolute path or a backslash separator makes the reader refuse the archive;
   - only the known database and preferences entries are read, by exact name, while streaming.
6. The database is opened on a copy in the cache directory, never in place. Parsing runs on the IO dispatcher.
7. minSdk 29 covers every API named here. Nothing needs a newer level.

## 7. Data

1. No new persistent store. The result is the layout that the launcher already keeps, so a reset still clears it.
2. Imported labels and folder names are user data. The same rule applies as for a rename made by hand: they are
   written to the layout store and included in the next backup.
3. The other launcher's file is deleted from the cache when the import ends. It is never copied into app storage.
4. Imported names are never logged.

## 8. Acceptance criteria

1. A Nova test fixture gives the expected favorites, folders, hidden apps, renames and icon pack. Grid data is not in
   the plan.
2. A Lawnchair fixture gives the same five outputs.
3. A Kvaesitso fixture gives favorites, hidden apps and folders.
4. A file with Niagara's header, whole or cut short, is refused with the sentence for an encrypted backup of another
   launcher, and the layout is not changed.
5. An entry named `../../escape` makes the reader refuse the archive. The same happens for a 100 MB entry, a
   1 000-entry archive, an SQLite file that is not a database, and XML that declares a DTD.
6. A package that is not installed appears in the skipped list and is not written.
7. A planner test proves that the import produces the same `ImportPlan` as a native backup with the same five sections.
8. Screenshot tests cover the preview with counts, the refusal state and the Settings row.
9. `tools/check-translations.py` stays at 0 problems, and the new strings exist in English and Czech only, as usual.

## 9. Out of scope for 1.0

1. The whole feature; it ships in 1.1 at the earliest.
2. Grid, page and dock geometry, widgets and their placement.
3. Gestures, wallpapers, themes, clock styles and notification settings.
4. Writing any other app's format. Export stays DastLauncher's own backup file.
5. Automatic migration without a file. It would need storage or accessibility access, which conflicts with the
   privacy rules.

## 10. Open questions

1. **Niagara.** Settled: rule 11.
2. **Lawnchair variants.** The database name changed between Lawnchair generations. *Recommended:* accept both
   names and pick the first database that contains a workspace table.
3. **Kvaesitso and KISS versioning.** Their formats are public but can still change. *Recommended:* one reader per
   project, and each reader refuses a version it does not know.
4. **Work profile and Private Space.** Other launchers may include work apps. *Recommended:* import them as skipped
   items, with a line that names the profile, because Private Space data is never carried over.
5. **Where the picker is in the flow.** *Recommended:* the Origin step of the setup guide and Settings > Backup,
   one row, no second step.
