# App index and profiles

Milestones: M3 (index, sorting, hiding, work profile) and M8 (Private Space). The home, rail and app list, search, app sheet and backup specs read this spec.

## 1. Purpose

The app index is the single list of everything the user can launch, across the personal, work and private profiles. It decides:

- which entries exist;
- what each one is called;
- how it sorts;
- which letter it is filed under;
- and what state it is in.

Every surface (favorites, the app list, the rail, search and the app sheet) reads from it. So an app that is installed, removed, paused or locked looks the same on all of them at the same moment. Czech users get Czech alphabetical order, filed under the basic A to Z letters, and names in other scripts are filed where a reader would look for them.

## 2. Behavior

### What an entry is

1. An entry is one launchable activity in one profile. Its identity is the package, the activity and the profile. An app with two launcher activities gives two entries, and each has its own label, rename, visibility and favorite slot.
2. The index holds exactly what the system's launcher-activity list returns for each profile DastLauncher can access. This includes DastLauncher's own launcher entry in the personal profile.
   - That entry is an ordinary row in the A–Z list, except that tapping it opens DastLauncher settings instead of launching home.
   - It can never be hidden, renamed or uninstalled, so settings can always be reached from the app list.
   - A stale hidden level that names DastLauncher's own package is ignored everywhere.

| Kind | Listed | Looks | Tap |
|---|---|---|---|
| Ordinary app | Yes | Icon and label | Opens the activity in its profile |
| DastLauncher's own entry | Yes, in the personal profile | Icon and label | Opens DastLauncher settings (rule 2) |
| App the system lists as an "app info" entry (it requests permissions, but its launcher activity is turned off) | Yes | Like an ordinary app | The system opens the app's info page |
| Disabled app | No | Not shown | Returns when it is enabled again (rule 14) |
| Suspended app (app timer, focus mode, device policy) | Yes | Desaturated; TalkBack reads "paused" (rule 39) | Asks the system to open it; the system shows its own explanation |
| Archived app (Android 15+) | Yes | Dimmed, with the system's cloud overlay and an "Archived" tag | The system confirms and restores it; the row shows "Restoring n %" until it is installed |
| App still loading after an incremental install (Android 12+) | Yes | A "n %" tag | Opens; the system handles the wait |
| App being installed for the first time | No | Not shown | Appears once it is installed (rule 9) |
| Instant app | No | Not shown | Not applicable |
| Work app | Yes, mixed into A–Z | The system's work badge on the icon | Opens in the work profile |
| Work app while work apps are paused | Yes | Dimmed, with the badge; TalkBack reads "paused" (rule 39) | Rule 45 |
| Private app | Only while the Private Space is unlocked, and only in its own section | The system's private badge | Opens in the private profile |

3. **Choice:** an app that is being installed for the first time gets no placeholder row. Reason: without `QUERY_ALL_PACKAGES`, the system does not give install-session details for a package that the launcher cannot yet see (see Platform notes).
4. If a launch fails because the app was just removed, a snackbar says "{App} is no longer available" and the index checks that package again at once.
5. **Labels.** A label is the system's label in the current language, with leading and trailing white space, line breaks and invisible formatting characters (bidirectional marks, zero-width characters) removed.
   - A readable name is made from the package name if the label is empty, or is only the package name or the app's class name. Android falls back to one of these names when a label cannot be loaded, for example from a notification posted before an update.
   - The readable name is the last part of the package name that is not a generic word such as `com`, `android`, `app` or `debug`, with camel case split and the first letter capitalized (`com.sameerasw.essentials` reads Essentials).
   - The same rule applies everywhere DastLauncher shows another app's name: rows, notifications and their summary, the media card, pinned shortcuts, widgets and icon packs.
   - A package name is never shown as a name (maintainer feedback, 2026-12-21).

### Keeping it fresh

6. The index lives in memory. A full snapshot of every accessible profile rebuilds it:
   - when the process starts;
   - when a profile is added, removed, paused, resumed, locked or unlocked;
   - when the language changes;
   - and each time home returns to the foreground.
7. Between snapshots, package events (added, removed, changed, suspended, unsuspended, unavailable, available, loading progress) and profile broadcasts update the index. Events and snapshots pass through one ordered queue. An event that arrives during a snapshot is applied after it.
8. Each snapshot is compared with the current index, and only the differences reach the screen. An unchanged snapshot causes no visible change, no scroll jump and no animation.
9. **Guarantee:** when an app is installed, removed, updated, disabled, enabled, suspended or unsuspended, every surface (list, rail, search, favorites, folders, app sheet) shows the change within 1 s of the system event.
10. **Guarantee:** the next snapshot corrects an event that was missed while the process was dead, or a callback that never arrived. The next snapshot happens at the latest when home is next shown. An app uninstalled while DastLauncher was not running never appears on screen after the restart.
11. A snapshot that fails, or returns no entries for the personal profile, counts as a failure.
    - The previous index stays, nothing is tombstoned (rule 13), and the snapshot is retried after 0.5, 1, 2, 4 and 8 s, then every 30 s.
    - On a cold start with no previous index, the list shows the loading state, then the error state after 10 s.
12. Labels for the personal and work profiles are cached on disk, keyed by language and package update, so a cold start does not have to load every app's resources. The cache supplies text only. Which entries exist always comes from the live snapshot.

### Favorites and folders when apps come and go

13. An entry can disappear: it is uninstalled or disabled, its storage is unavailable, or its launcher activity is removed. Its places in favorites and folders then become tombstones. A tombstone is invisible on every surface and is kept for 30 days. The entry's rename, visibility and custom icon are kept for the same 30 days.
14. If an entry with the same identity reappears within 30 days (reinstalled, enabled again, storage back), it returns to its old places with its rename, visibility and custom icon. After 30 days the tombstones and the entry's customizations are deleted.
15. If an update renames the only launcher activity of a package, the entry is matched by package instead, so its favorites and customizations carry over.
16. An update (an event marked as replacing) never creates a tombstone. The entry keeps its place and takes the new label and icon.
17. Paused work apps and archived apps are not tombstoned. They stay where they are, with their state shown.
18. When a profile is removed, its entries, tombstones and customizations are deleted at once. A removed profile never comes back.
19. The home spec decides what a folder shows when fewer than two of its members are visible.

### Labels, sorting and sections

20. **Choice:** sorting and sections follow the system language list, not DastLauncher's own UI language. Reason: app labels arrive in the system language, so the sort rules should match them.
21. Order comes from the platform collator for the first system language. Case and accents only break ties. Digits compare by value, so "Mail 2" comes before "Mail 10".
22. **Choice:** Latin sections are the basic A to Z only. Reason: the maintainer wants a rail with the plain English alphabet.
    - Each entry is filed under the section that the platform's alphabetic index assigns to its first character in that language.
    - A Latin section that the language adds on top of A to Z (Czech Č, Ch, Ř, Š and Ž, Polish Ł, Spanish Ñ) folds into its base letter.
    - Inside a section the language's own order still applies, so in Czech "Čtečka" follows every other C name and "Chat" follows "Čtečka".
    - Sections of other scripts (Cyrillic, Greek) are unchanged.
23. A name whose first letter belongs to the script of any language in the system language list keeps that script's sections. The Latin alphabet is always present. In a Latin-first language, Latin sections come first. In a language whose own script comes first (Russian, for example), that script's sections come first and Latin follows.
24. A name in any other script is transliterated to Latin with the platform transliterator, then sorted and filed by the rules above. Cyrillic is transliterated in ISO 9 style (Ч becomes Č, Я becomes Â), so on a Czech phone "Чат" sorts as "Čat" and is filed under C.
25. **Choice:** names that start with a digit, emoji, symbol or punctuation, and names whose transliteration produces no letter, go to "#", which is the last section. Reason: other lists on Android, such as Contacts, start at A, and such names are rare.
26. When two labels are identical, personal comes before work. Then the system label, the package name and the activity name break the tie, so the order is stable from run to run.
27. A language change rebuilds labels, order and sections, even while the app list is open. The rebuilt list replaces the old one in a single step and is never shown half-built. **Guarantee:** this takes under 2 s with 300 apps on the reference emulator. Custom names, favorite order and visibility do not change.
27a. **Sort by usage** (Settings > Alphabet rail, off by default). When it is on, the apps inside each letter are ordered by how often and how recently the user opened them, from the same launch history as the suggestions. Apps with no history follow in the order of rules 21 and 26. Sections, the rail and the favorites do not change.

Examples. Within each language, the rows are in the expected order. "Key" is the transliteration used for sorting.

| # | System languages | App name | Section | Why |
|---|---|---|---|---|
| 1 | Czech | Calendar | C |  |
| 2 | Czech | Cvičení | C | Accents only break ties |
| 3 | Czech | Чат | C | Key "Čat"; Cyrillic is not in the language list |
| 4 | Czech | Čtečka | C | Č folds into C and sorts after every other C |
| 5 | Czech | Chat | C | The digraph folds into C and sorts after Č |
| 6 | Czech | Ďumbier | D | Ď files under D |
| 7 | Czech | Hry | H |  |
| 8 | Czech | Instagram | I |  |
| 9 | Czech | Mail 2 | M | Digits compare by value |
| 10 | Czech | Mail 10 | M |  |
| 11 | Czech | Řidič | R | Ř folds into R |
| 12 | Czech | Spotify | S |  |
| 13 | Czech | Šachy | S | Š folds into S, after every other S |
| 14 | Czech | Úložiště | U | Ú files under U; "uložiš" comes before "uložt" |
| 15 | Czech | Uložto | U |  |
| 16 | Czech | ВКонтакте | V | Key "VKontakte" |
| 17 | Czech | Zprávy | Z |  |
| 18 | Czech | Žabka | Z | Ž folds into Z |
| 19 | Czech | 😀 Emoji | # | Symbols sort before digits |
| 20 | Czech | 1Password | # | |
| 21 | Czech, Russian | Чат | Ч | Cyrillic is in the list: own sections after Z, before # |
| 22 | English | Яндекс | A | Key "Ândeks" (ISO 9; see Open questions) |
| 23 | English | Calendar | C | |
| 24 | English | Chat | C | No digraph in English |
| 25 | English | Čtečka | C | Accent folded; "ct" comes after "ch" |
| 26 | English | eBay | E | Case ignored |
| 27 | English | メルカリ | M | Key "merukari" |
| 28 | English | Šachy | S | Š folds to S |
| 29 | English | 微信 | W | Key "wēi xìn" |
| 30 | Russian | ВКонтакте | В | Cyrillic sections come first |
| 31 | Russian | Госуслуги | Г | |
| 32 | Russian | Ёлка | Е | Ё files under Е |
| 33 | Russian | Яндекс | Я | |
| 34 | Russian | Čtečka | C | Latin follows Cyrillic |
| 35 | Russian | Ελληνικά | E | Greek is not in the list: key "Ellēniká" |
| 36 | Russian | 2ГИС | # | |

### Renaming, hiding and custom icons

28. Rename: from the app sheet, the user sets a custom label of up to 50 characters. White space is trimmed, and an empty custom label resets the entry to the system label. "Reset name" is offered whenever a custom label exists.
29. A renamed entry sorts and is filed by its custom label, with the same rules, including transliteration. Search matches the custom label, the current system label and its transliteration, so the original name still finds the app.
30. A custom label does not change when the app is updated or the system language changes.
31. Visibility has three levels, set per entry from the app sheet or the hidden-apps page: everywhere (the default), search only, and never.
32. Search only: the entry is not in the app list or on the rail, and appears in search like any other entry.
33. Never: the entry is not in the app list, on the rail or in search. It appears only on the hidden-apps page, and in search while the "Hidden" filter chip is on.
34. **Choice:** hiding never removes an entry from favorites or folders. Reason: hiding is about the list, and removing a favorite is a separate, visible action.
35. After an entry is hidden, a snackbar offers Undo.
36. A section with no visible entries disappears from both the list and the rail.
37. Custom icon: stored as a reference, either to an icon pack and one of its drawables, or to an image the user picked, which is copied into DastLauncher's private storage. If the pack is uninstalled, the default icon shows and the reference is kept, so the custom icon comes back with the pack. The customization spec covers picking and drawing icons.

### State tags on rows

38. **Choice:** rows have no "New" tag. Reason: the person who installed the app already knows it is new, and search's "Recently installed" section ([search.md](search.md) rule 8) finds it again. Maintainer decision, 2026-12-21.
39. A row shows a text tag only for a state that changes what a tap does and that the icon does not already show: "Archived" and the loading "n %". A suspended app is desaturated and an app in a paused profile is dimmed, with no tag. TalkBack still reads "paused" after the label. Search rows follow the same rule.
40. The app sheet keeps its state tags and state line ([app-popup.md](app-popup.md) rows 1 and 2), because that is where the user goes for an app's details.

### Work profile

41. **Choice:** work apps are mixed into the same A–Z list, each with the system's work badge on its icon. Reason: the plan rules out tabs, and the badge plus the spoken word "work" identify these apps.
42. Search marks work results the same way. Work apps can be favorites, and can be renamed, hidden and given custom icons, just like personal apps.
43. Whenever a work profile exists, a "Work apps" row follows the "#" section. It holds a switch for on or paused.
44. Pausing and resuming take effect when the system confirms them. The system may ask for the work credential first. All work entries change state within 1 s of the system broadcast.
45. While paused, work entries stay in place, dimmed (rule 39). Tapping one opens a dialog, "Work apps are paused", with "Turn on" and "Cancel". "Turn on" resumes the profile and then opens the tapped app once the profile is available. If that takes more than 10 s, nothing opens.
46. Without the home role, the switch is disabled. The row explains that pausing needs DastLauncher as the home app and offers a "Set as home app" button. Tapping a paused work app then asks the system to open it, and the system responds (not confirmed; see Platform notes).
47. Any other non-private profile that the system exposes, such as a clone profile, is treated like the work profile, with the system's own badge and label.

### Private Space (Android 15+)

48. The Private Space appears only on Android 15+ and only while DastLauncher holds the home role. Otherwise nothing about it is shown. A settings row explains that it needs DastLauncher as the home app. The row shows on every Android 15+ device, so it reveals nothing.
49. Private apps are in a separate section at the very end of the list, after the work row. The section starts with a header row: "Private space", a lock glyph, and a Lock or Unlock button.
50. While locked, only the header row shows. No private app's name, icon, count, rail letter or search result exists anywhere.
51. Unlock asks the system to turn the profile on, and the system shows its own authentication. Once the profile is available, its apps appear under the header, sorted by the same rules, and the list scrolls to the section.
52. While unlocked, the header also offers "Install apps" (the system's app-store chooser for the private profile) and, on Android 16+, "Settings" (the system's private space settings). The section can be collapsed to its header and expanded again, and it opens expanded after each unlock.
53. Locking happens through the Lock button, or when the system locks the space (for example on screen-off, if the user set that). **Guarantee:** within 1 s of the system broadcast, every private entry, label, icon, shortcut, search result, open app sheet and open row popup is gone from the screen and from memory.
54. Hide when locked: on Android 16+, DastLauncher follows the system setting. On Android 15 it offers its own setting, off by default. While the space is hidden and locked, even the header is absent.
55. On Android 15+, searching "private space" (or the Czech "soukromý prostor") always returns a "Private space" result, whether or not a space exists. Tapping it unlocks the space if one exists. Otherwise it opens system settings, where the user can set one up.
56. Nothing about private apps is written to disk, cached on disk, logged, exported or backed up. That rules out label cache rows, the icon disk cache, usage counts, favorites, folders, renames, visibility and custom icons. So a private app's app sheet offers only shortcuts, App info and Uninstall, and its row popup offers only notifications and shortcuts.
57. Private apps appear in search only while the space is unlocked, marked with the private badge.

### Uninstall and app info

58. The app sheet offers "App info" for every entry. It opens the system's app details page for that app in its profile.
59. The app sheet offers "Uninstall" for every app that is not part of the system image. It opens the system's uninstall confirmation for that app in its profile. DastLauncher never uninstalls without that confirmation.
60. Canceling leaves everything as it was. After confirmation, the entry is gone from every surface within 1 s of the removal event (rule 9). When a package has several entries, they are all removed.
61. When device policy or a work-profile restriction forbids uninstalling, the system's dialog explains why.

### DastLauncher's own entry

62. DastLauncher's own settings entry is an ordinary entry in the index. It appears in the A–Z list under its name, as the escape hatch to settings that rule 13 of the settings spec lists first. Its app sheet offers no "Hide", no "Rename" and no "Uninstall" (settings spec rule 71). A hidden-level import of its own entry is ignored. It opens the settings activity, not home.

### Private Space in memory

63. **Private entries never reach a disk cache or the image loader's memory cache.** A private entry's icon is requested with the loader's memory cache policy disabled and the disk cache policy disabled. So the icon exists only in the index's own private state and in the composable that draws it. (The app-icon loader already has no disk cache; the memory policy is the new part.) As a second guard, when the space locks, the loader's memory cache entries for the private profile are removed by key, not by clearing the whole cache.
64. **Eviction on lock.** The platform sends `ACTION_PROFILE_UNAVAILABLE` for the private profile when quiet mode is turned on for it, and only to registered receivers. On this broadcast, the index drops every private entry, the icon state, the shortcut cache and any open private app sheet within the 1 s of rule 53. The receiver is registered while the process is alive. A process that starts while the space is locked starts without private entries.
65. **No content in text form.** The private-space model and every private entry override `toString()` to print only a type name and a count. The same applies to the entry's shortcut and badge types. The reason and the test are the same as in notifications spec rule 36. Private apps cannot be favorited, put in folders, hidden, renamed, given a custom icon or counted in usage (rule 56). There is no override to store, so nothing can reach the database, the settings store or an export.

## 3. States

| State | What shows | Way out |
|---|---|---|
| Loading (first snapshot not done) | A loading indicator in place of list rows; favorites with cached labels; rail letters inactive | The snapshot completes |
| Error (cold-start snapshot still failing after 10 s) | "Can't read your apps right now" with Retry; favorites still open apps | Retry, or an automatic retry succeeds |
| Empty (every entry hidden) | "All apps are hidden" with "Show hidden apps" | Opens the hidden-apps page |
| No home role | Work switch disabled with an explanation; no Private section | "Set as home app" |
| Work paused; Private Space locked or hidden | Rules 45, 50 and 54 | Switch or "Turn on"; Unlock, or the search result in rule 55 |
| Suspended, archived, restoring, loading | The table under "What an entry is" | Handled by the system |
| App gone at launch | Rule 4 | Snackbar dismisses itself |

## 4. Settings

| Setting | Where | Default |
|---|---|---|
| Hidden apps: every hidden entry and its level, which can be changed or unhidden | Settings > Home screen | None hidden |
| Mark new apps (rules 38–40) | Settings > Apps | On |
| Work apps paused | The work row in the list; Settings > Apps | Follows the system |
| Hide private space when locked (Android 15 only; on 16+ the row opens the system setting) | Settings > Apps | Off |
| Sort by usage (rule 27a) | Settings > Alphabet rail | Off |

## 5. Accessibility

- TalkBack reads each row as its label followed by its states: "Gmail, work, paused", "Maps, archived", "Bank, restoring 45 percent". State is never shown by color alone: a state is shown by a text tag, a badge, or a dimmed or desaturated icon (rule 39), and is always spoken.
- Section headers are headings, so heading navigation moves letter by letter without the rail. "#" is read as "Numbers and symbols".
- Every row exposes custom actions: Open, App options and, for a paused work app, "Turn on work apps". These cover Switch Access as well.
- When the focused row disappears, focus moves to the next row. Adding or removing entries makes no announcement.
- At 200 % font scale, tags wrap below the label and no text is cut off.
- With reduced motion, entries appear and disappear without animation.
- RTL: rows mirror, and section labels of RTL scripts are shown in their own direction.
- Keyboard: arrow keys move between rows, Enter opens, and the context-menu key or Shift+F10 opens the app sheet (Shift+Enter opens the row popup).

## 6. Platform notes

| Need | Public API | API level |
|---|---|---|
| Entries per profile; launch and info | `LauncherApps.getActivityList` (21), `getProfiles` (26), `startMainActivity` and `startAppDetailsActivity` (21) | 21, 26 |
| Package events | `LauncherApps.Callback`: added, removed, changed, (un)available (21); suspended and unsuspended (24); loading progress (31); user config changed (36) | 21–36 |
| Profile type | `LauncherApps.getLauncherUserInfo`, `getUserType` with `UserManager.USER_TYPE_PROFILE_MANAGED`, `_PRIVATE`, `_CLONE`; below 35, every non-personal profile is treated as work | 35 |
| Profile broadcasts | `Intent.ACTION_MANAGED_PROFILE_ADDED` and `_REMOVED` (21); `_AVAILABLE`, `_UNAVAILABLE` and `_UNLOCKED` (24); `ACTION_PROFILE_ADDED` and `_REMOVED` (34); `ACTION_PROFILE_AVAILABLE` and `_UNAVAILABLE` (35) | 21–35 |
| Pause and lock | `UserManager.requestQuietModeEnabled` (28), `isQuietModeEnabled` (24). The caller must be the foreground default launcher; the alternative permissions are not available to us | 28 |
| Private Space | `ACCESS_HIDDEN_PROFILES` (normal) plus `ROLE_HOME`, required for the private profile in `getProfiles`, `getActivityList`, `startMainActivity` and `startAppDetailsActivity`; `getAppMarketActivityIntent` (35); `getPrivateSpaceSettingsIntent`, `LauncherUserInfo.getUserConfig` and `PRIVATE_SPACE_ENTRYPOINT_HIDDEN` (36) | 35–36 |
| Home role | `RoleManager.isRoleHeld(ROLE_HOME)` | 29 |
| States | `ApplicationInfo.FLAG_SUSPENDED` (24), `isArchived` (35), `FLAG_SYSTEM`; `LauncherActivityInfo.getFirstInstallTime` (21), `getLoadingProgress` (31) | 21–35 |
| Archived apps | The system's cloud overlay and unarchive confirmation are on by default (`LauncherApps.ArchiveCompatibilityParams`); we keep both | 35 |
| Restore progress | `registerPackageInstallerSessionCallback`, `getAllPackageInstallerSessions` (29); `SessionInfo.isUnarchival` (35) | 29 |
| Uninstall | `Intent.ACTION_DELETE` with the package URI; `REQUEST_DELETE_PACKAGES` (normal, 26). `ACTION_UNINSTALL_PACKAGE` has been deprecated since 29 | 26 |
| Badge and spoken profile | `LauncherActivityInfo.getBadgedIcon`, `PackageManager.getUserBadgedLabel` | 21 |
| Sorting | `android.icu.text.Collator` and `RuleBasedCollator.setNumericCollation`; `AlphabeticIndex` with `addLabels`, `getBucketIndex` and `buildImmutableIndex`; `android.icu.lang.UScript` (all 24); `Transliterator` with `getAvailableIDs` (29) | 24–29 |

Android 15's launcher requirements are confirmed on the behavior changes page: a separate container, the ability to hide and show it, lock and unlock, and nothing visible or searchable while locked.

**Package visibility.** Recommendation: no `QUERY_ALL_PACKAGES`, which matches the locked plan decision.

- App list: the platform source shows that `LauncherApps` results and callbacks are filtered by package visibility; the documentation does not say so. A `<queries>` intent for `MAIN` with `LAUNCHER` makes every app that has a launcher activity visible, which is what the index needs.
- Icon packs: `<queries>` intents for the actions that icon packs declare, listed in the customization spec.
- Weather: a `<queries>` package or provider entry for each supported weather app, listed in the glance spec.
- Install sessions: the documentation says session details need the package named in `<queries>`, `QUERY_ALL_PACKAGES`, or ownership of the session. This is why rule 3 exists.
- Play policy limits `QUERY_ALL_PACKAGES` to uses such as device search, antivirus apps, file managers and browsers, and rejects it "when the required task can be done with a less broad app-visibility method". Here it can.

**Not confirmed in official documentation** (to be verified on the emulator in M3 or M8):

- That `LauncherApps` is visibility-filtered, and that the launcher-intent query also reveals archived apps.
- That `ACTION_DELETE` requires `REQUEST_DELETE_PACKAGES` (the documentation names only the deprecated action and `PackageInstaller.uninstall`), and that it honors a profile extra for work and private apps.
- What the system shows when a paused work app is launched (rule 46).
- What `getPrivateSpaceSettingsIntent` does when no space exists, and which settings page rule 55 should open on Android 15.
- That every device ships the Han, Kana, Hangul, Greek and Arabic transliterators. They are checked at runtime, and if one is missing, the names go to "#".

## 7. Data

- **Memory only:** the index itself, install progress, and everything about the private profile.
- **Database:** customizations per entry, personal and work only:
  - identity (package, activity, and the profile serial from `UserManager.getSerialNumberForUser`, API 17, which is never reused);
  - custom label;
  - visibility;
  - custom icon reference;
  - and the tombstone date.

  Also a label cache: identity, language, package update stamp and label.
- **Files:** icon images the user picked, in private app storage.
- **Settings:** "Mark new apps" and, on Android 15, "Hide private space when locked".
- **Backup export:** customizations, with the profile written as "personal" or "work". On restore, work entries map to the current work profile, or are dropped if there is none. The export never includes the label cache, tombstones, anything private, or the hide-private setting, because exporting that setting would reveal that a space exists.

## 8. Acceptance criteria

1. On a cold start, the index for the personal and work profiles equals the system's launcher-activity list for each profile, including DastLauncher's own entry in the personal profile (scripted comparison).
2. An app installed while home is visible shows within 1 s in the right section, with no tag (rule 38).
3. Uninstalling a favorite that is also in a folder removes it from the list, rail, search, favorites and folder within 1 s.
4. Process death: kill the process, uninstall a favorite with adb, then press Home; the app never appears. If it is reinstalled within 30 days, it returns to its favorite slot with its custom name. An app installed while the process was dead is listed after Home.
5. A fake that drops one removal callback leaves the entry until the next resume, then removes it.
6. Installing and uninstalling the same app within 200 ms leaves no entry.
7. A fake that returns an empty personal snapshot changes no favorites, creates no tombstones and shows the loading state, then the error state.
8. Runtime language change from English to Czech with the list open: within 2 s, "Chat" moves after "Čtečka" inside C (Czech order), and no Č or Ch section appears; labels are in Czech; custom names, favorite order and visibility are unchanged. Switching back restores the English sections.
9. The 36 examples above pass as table-driven tests on API 29 and API 37.
10. Renaming "Spotify" to "Hudba" files it under H; searching "spot" still finds it; "Reset name" returns it to S.
11. Search only: absent from the list and the rail, present in search. Never: absent from all three, shown with the "Hidden" chip; a hidden favorite stays on home.
12. `pm disable-user` tombstones an app's favorite and `pm enable` restores it to the same slot. `pm suspend` shows the paused look within 1 s and a tap shows the system dialog; `pm unsuspend` restores it.
13. An update that renames a single-activity app's launcher activity keeps its favorite and custom name. A package with two launcher activities gives two entries, and hiding one leaves the other visible.
14. Work profile: pausing from the row dims work apps within 1 s; tapping one, then "Turn on", opens it after the profile resumes. Without the home role, the switch is disabled and the app does not crash.
15. Private Space (Android 15+ emulator): when locked, only the header shows, and searching a private app's name returns nothing. When the system locks the space on screen-off, no private name remains on screen or in search within 1 s.
16. Unlock the space, launch a private app, lock the space, kill the process and export a backup. After these steps, no private package name or label appears anywhere in the database, settings, files, cache directories, logs or the export (grep).
17. On Android 16+ with the system's hide setting on, the locked space shows no header, and searching "soukromý prostor" offers unlock.
18. An archived app shows the archived look; a tap leads to the system confirmation and "Restoring n %", then the normal look.
19. Uninstall opens the system dialog: Cancel changes nothing, and confirming removes the entry. A system app offers no Uninstall.
20. TalkBack reads "Gmail, work, paused" for a paused work app.
21. The merged manifest contains no `QUERY_ALL_PACKAGES` and no `INTERNET` (build check).
22. A scripted private-space session (unlock, scroll, launch, lock) leaves the following:
    - the loader's memory cache without a private key within 1 s of the lock broadcast (rules 63–64);
    - the image cache directories empty;
    - and no private label, package name or icon in `toString()` of the private model or of an entry, nor in a failed assertion message that prints them (rule 65).
23. The own entry (rule 62) is in the list on a fresh install and opens settings. Its app sheet has no Hide, no Rename (Edit) and no Uninstall. It stays in the list even when a stored hidden level names its package.

## 9. Out of scope for 1.0

- Placeholder rows for first-time installs.
- Filing CJK names by the app's English label.
- Japanese kana-row sections and readings for kanji (kanji in a non-Japanese language take Mandarin readings).
- A recently-installed section.
- "Uninstall updates" for system apps.
- The platform app lock.
- Special handling of clone profiles beyond the badge.
- A user-defined letter mapping.

## 10. Open questions

1. **Czech letters on the rail.** Decided 2026-12-18: the rail shows the basic A to Z; Č, Ch, Ř, Š and Ž fold into C, C, R, S and Z (rule 22).
2. **Readable Cyrillic romanization.** ICU's ISO 9 style files "Яндекс" under A (Â). A readable scheme (Я becomes Ya) would need our own tables. Recommended: ship ICU's output in 1.0.
3. **`QUERY_ALL_PACKAGES` in the F-Droid build**, only to show first-time installs. Recommended: no; one manifest for every channel.
4. **Retention.** 30 days for tombstones. Recommended: as written.
