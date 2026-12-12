# App popup: App sheet, folders and pin requests

Functional spec for milestone M3, with the notification part in M5 and the widget part in M6. It follows the template and vocabulary in [README.md](README.md). Sources: [the plan](../PLAN.md) sections 1–5, the notes on Niagara, Pixel Launcher, Grace, Kvaesitso, Victoria, openLauncher, Olauncher and ARK in [research/](../research/), the specs [app-index-and-profiles.md](app-index-and-profiles.md), [search.md](search.md), [notifications-and-media.md](notifications-and-media.md), [widgets.md](widgets.md) and [settings-backup-onboarding.md](settings-backup-onboarding.md), and official Android documentation (section 6 says what was confirmed).

## 1. Purpose

Every app row has a second layer: one sheet that holds the app's widget, its notifications, its shortcuts and everything the user can do to the app. A home row stays one quiet line, and nothing the user needs is more than one gesture or one accessibility action away. Folders open as the same kind of sheet. When another app asks to put a shortcut on the home screen, DastLauncher asks the user and adds it to favourites.

## 2. Behaviour

Words used in this spec: the **App sheet** is the sheet for one app entry (an entry is one launchable activity in one profile, as [app-index-and-profiles.md](app-index-and-profiles.md) rule 1 defines). The **Shortcut sheet** is the sheet for one pinned shortcut. The **Folder sheet** is the sheet a folder opens. A **pinned shortcut** is an app shortcut that DastLauncher holds as a favourite or folder member. The **row swipe** is the horizontal swipe on an app row that [gestures.md](gestures.md) binds; the touch-ownership arbiter in [home-and-rail.md](home-and-rail.md) decides when a touch is a row swipe.

### 2.1 Opening and closing the App sheet

1. The App sheet opens from:
   - a long-press on an app row on home (favourites, the app list), in a search result, or in a Folder sheet;
   - the row swipe toward the thumb side, which [gestures.md](gestures.md) binds to "Open app sheet" by default;
   - the "App options" accessibility action on any app row;
   - the context-menu key or Shift+F10 on a focused app row.
2. Every route opens the same sheet with the same content in the same order. **Choice:** one sheet for long-press and swipe. Reason: one surface to build, test and learn; Niagara's split between a swipe pop-up and a long-press sheet hides rename and shortcuts in different places.
3. A long-press opens the sheet when the system's long-press time passes, with one long-press haptic. The row does not lift and does not start a drag: favourites are reordered in the favourites editor ([home-and-rail.md](home-and-rail.md)).
4. The sheet is a Material 3 modal bottom sheet in `surfaceContainer` with a drag handle. It is as tall as its content, at most 85 % of the window height; longer content scrolls inside it. On windows 600 dp and wider it is at most 640 dp wide and sits on the thumb side; it never crosses a hinge.
5. Home behind the sheet is dimmed with the standard scrim and is inert. The sheet uses standard motion, not expressive motion.
6. The sheet closes on: Back (predictive back shows home behind it), a tap on the scrim, a downward drag on the handle or on content already scrolled to its top, the Home button or gesture, and any action that leaves home (launching the app, a shortcut, a notification, App info, Uninstall).
7. If the entry disappears while its sheet is open (uninstalled, disabled, its profile paused, its Private Space locked), the sheet closes within 1 s of the system event and a snackbar says "{App} is no longer available". A paused work profile is the exception: the sheet stays and switches to the paused state (rule 31).

### 2.2 Content and order

8. From top to bottom, each block present only when it has something to show:

| # | Block | Shows | Owner |
|---|---|---|---|
| 1 | Header | Icon, shown name, the original name beneath it when the entry is renamed, profile badge and state tags (work, private, paused, suspended, archived, hidden, new) | This spec |
| 2 | State line | One line explaining a state that limits the sheet, with one button (rule 30) | This spec |
| 3 | Widget | The one widget the user added to this app's sheet, at most 40 % of the window height | [widgets.md](widgets.md) section 2.1 |
| 4 | Notifications | The app's notification cards, newest first, with actions, reply, dismiss and "Clear all"; or the "Turn on notification access" card | [notifications-and-media.md](notifications-and-media.md) section 2.5 |
| 5 | Shortcuts | The app's shortcuts (2.3) | This spec |
| 6 | Actions | The action grid (2.4) | This spec |

9. Tapping the header launches the app and closes the sheet. The header is a button with the app's name as its label.
10. The action grid sits at the bottom, nearest the thumb. Blocks 3 to 5 sit between header and actions, so the sheet reads top-down and the most-used controls are in the lower half.
11. The sheet opens with all content already laid out. Shortcuts come from an in-memory cache (rule 15), notifications from the in-memory store and the widget from the host, so nothing pops in after opening. If the shortcut cache misses, the sheet waits for the read for at most 150 ms; after that it opens without the shortcut block and adds it, without animation, when the read completes.

### 2.3 Shortcuts

12. The block lists the entry's manifest and dynamic shortcuts for that activity and profile: manifest shortcuts first, then dynamic ones, each group in the app's own rank order. It shows at most 5. **Choice:** 5. Reason: most apps publish 4 or fewer, and more rows push the actions out of thumb reach.
13. A row shows the shortcut's icon and its short label; the long label is used instead when it fits on one line. Tapping it starts the shortcut and closes the sheet.
14. Each row has a trailing icon button, "Add to favourites". For a shortcut that is already a favourite or folder member the button is filled and labelled "Remove from favourites"; tapping it unpins and removes it everywhere, with a snackbar offering Undo.
15. Shortcuts are read per app when an app sheet first needs them, kept in memory, and refreshed when the system reports that the app's shortcuts changed. Nothing about them is written to disk except pinned shortcuts (section 7).
16. A disabled shortcut (the app turned it off) is not listed in the block. A disabled pinned shortcut stays on home dimmed; tapping it shows the app's disabled message in a snackbar, or "This shortcut is no longer available" when the app gave none.
17. When the app declares shortcut-creation screens (for example a contacts app's "direct dial"), the block ends with one row, "Create shortcut". With one creation screen it opens that screen; with several, a list picker names them first. A shortcut created there is added to the end of favourites without a second confirmation, because the user just made it.
18. Shortcuts need the home role. Without it the block is one line, "Shortcuts appear when DastLauncher is your home screen", with a "Set as home" text button ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 10).
19. A Private Space app's shortcuts are listed and can be started, but have no "Add to favourites" button and no "Create shortcut" row, because nothing about private apps is stored ([app-index-and-profiles.md](app-index-and-profiles.md) rule 56).

### 2.4 Actions

20. The action grid holds labelled icon buttons in this fixed order. A button that does not apply is left out, never shown disabled:

| Button | Does | Shown for |
|---|---|---|
| Favourite | "Add to favourites" appends the entry to the end of favourites; "Remove from favourites" removes it from favourites (not from folders), with Undo | Personal and work entries |
| Folder | Opens the folder picker (rule 34) | Personal and work entries |
| Edit | Opens the edit sheet: name field and icon (rules 22–23) | Personal and work entries |
| Hide | Opens the visibility menu (rule 24) | Personal and work entries |
| Add widget | Opens the widget picker filtered to this app ([widgets.md](widgets.md) rule 9) | Apps that publish widgets, from M6 |
| App info | Opens the system's app details page for the entry's profile | Every entry |
| Uninstall | Opens the system's uninstall confirmation for the entry's profile | Every app that is not part of the system image |

21. The grid shows up to four buttons per row on compact windows and up to six on wider ones, each at least 64 dp wide with a one-line label under its icon. At large font scales the grid becomes a vertical list of list items with the same order, so no label is cut. Uninstall uses the `error` colour role for icon and label, and is always last.
22. **Rename.** The edit sheet's name field holds the shown name, selected, with the system label as placeholder. Up to 50 characters; white space is trimmed; saving an empty field or choosing "Reset name" returns the entry to the system label. Done applies, Back cancels. Sorting, search and the rail follow [app-index-and-profiles.md](app-index-and-profiles.md) rules 28–30.
23. **Icon.** The edit sheet shows the current icon; tapping it opens the icon picker ([customisation.md](customisation.md) section 2.4). "Reset icon" appears when a custom icon is set.
24. **Hide.** The menu offers the two levels the entry is not at, using the words of [search.md](search.md) section 2.9:
   - "Hide from app list" sets **Search only**: gone from the app list and the rail, still found by search.
   - "Hide everywhere" sets **Never**: gone from the app list, the rail and search; reachable only from Settings > App list and rail > Hidden apps.
   - "Show in app list" returns a hidden entry to **Shown everywhere**.

   After a change a snackbar names the new level and offers Undo. A hidden favourite stays in favourites and folders ([app-index-and-profiles.md](app-index-and-profiles.md) rule 34), and its sheet still opens there.
25. **App info and Uninstall** follow [app-index-and-profiles.md](app-index-and-profiles.md) rules 58–61. The system's own dialogs confirm; DastLauncher never uninstalls without them. After uninstalling, every row of the entry disappears within 1 s of the removal event.
26. When an action fails to start (the system screen is missing, or the profile refuses), the sheet stays open and a snackbar says why.

### 2.5 Shortcut sheet

27. Long-pressing a pinned shortcut, its row swipe toward the thumb side, or its "Shortcut options" accessibility action opens the Shortcut sheet: header (shortcut icon, shown name, the owning app's name and badge; tapping it starts the shortcut), then actions: Rename (same rules as 22, reset returns to the shortcut's label), Folder, "Open {app} sheet" (opens the owning app's App sheet in place), and "Remove from favourites" (unpins it, with Undo).
28. A pinned shortcut can be a favourite or a folder member, and can be renamed. It is never hidden: it is not in the app list, so hiding has no meaning.

### 2.6 States inside the App sheet

29. The header tags and the state line never rely on colour alone: every state has a glyph and a word.
30. The state line shows for these states, one at a time, in this priority order:

| State | State line | Button | Effect on the other blocks |
|---|---|---|---|
| Work apps paused | "Work apps are paused" | "Turn on" | Shortcuts, widget and notifications are hidden; Favourite, Folder, Edit, Hide and App info stay |
| App suspended (app timer, focus mode, device policy) | "Paused by {reason the system gives}" or "This app is paused" | "Open" (the system shows its explanation) | Shortcuts are hidden; other blocks stay |
| App archived (Android 15+) | "Archived. Open it to restore." | "Restore" | Shortcuts and widget are hidden; other blocks stay |
| Not the home app | None (only the shortcut block line of rule 18) | n/a | n/a |

31. "Turn on" follows [app-index-and-profiles.md](app-index-and-profiles.md) rule 45; once the profile is available the sheet fills in its blocks without closing.
32. A Private Space entry's sheet has: header, shortcuts, App info and Uninstall. When the space locks, the sheet closes within 1 s and nothing of it stays in memory ([app-index-and-profiles.md](app-index-and-profiles.md) rule 53).

### 2.7 Folders

33. A folder holds apps and pinned shortcuts from the personal and work profiles, at least one member and no fixed maximum. Folders never contain folders or widgets. Private Space entries cannot be members. **Choice:** no nesting. Reason: Niagara's stated one: with depth, users lose track of where an app lives.
34. **Adding to a folder.** The App sheet's Folder button opens the folder picker: a sheet listing every folder with a checkbox (checked where the entry is already a member) and a "New folder" row. Checking or unchecking applies at once. "New folder" asks for a name (prefilled "Folder", up to 30 characters, not empty), creates the folder with this entry as its first member, and places it where [home-and-rail.md](home-and-rail.md) places new folders. An entry may be in favourites and in any number of folders.
35. **Opening.** Tapping a folder row, long-pressing it, swiping it toward the thumb side, or its "Open folder" accessibility action opens the Folder sheet. **Choice:** a bottom sheet, not a card anchored to the row. Reason: the row can sit high on a tall screen, and a sheet keeps every member within thumb reach; it is also the component the plan sets for this layer.
36. **Folder sheet content,** top to bottom: header (folder name and member count); the member rows in the user's order, each like a favourite row with icon, name, badges and the newest Preview as [notifications-and-media.md](notifications-and-media.md) rule 12 shows on favourites; then an action row: "Rename", "Edit members" and "Delete folder" (error colour).
37. Tapping a member launches it and closes the Folder sheet. Long-pressing a member, or its row swipe toward the thumb side, opens that member's App sheet or Shortcut sheet on top; Back returns to the Folder sheet.
38. **Edit members** turns the member rows into a reorderable list: each row gets a drag handle, "Move up" and "Move down" actions and a remove button, and an "Add apps" row at the end opens a multi-select app list (personal and work apps, no private ones) with current members checked. Done leaves edit mode. Changes apply at once.
39. Removing the last member deletes the folder and shows a snackbar with Undo. "Delete folder" asks for confirmation in a dialog that says the apps stay installed and stay in the app list; it removes the folder, and pinned shortcuts that were only in that folder are unpinned.
40. Hidden members stay in the folder and show as usual. A member that is uninstalled becomes a tombstone ([app-index-and-profiles.md](app-index-and-profiles.md) rule 13). What a folder row shows when fewer than two members are visible is decided by [home-and-rail.md](home-and-rail.md).

### 2.8 Pin-shortcut requests

41. While DastLauncher holds the home role, the system sends it every request another app makes to pin a shortcut (for example a browser's "Add to home screen"). DastLauncher receives it in a dedicated, translucent confirmation activity, so the request is answered over the requesting app without bringing home to the front.
42. The confirmation is a modal bottom sheet: the shortcut's icon and label, the requesting app's name and profile badge, and the line "Add to your favourites?". Buttons: "Add" (filled) and "Cancel" (text). Back, a scrim tap and Home cancel.
43. "Add" first checks that the request is still valid, then accepts it. If the system confirms, the shortcut is appended to the end of favourites, the sheet closes and the user stays in the requesting app. The next time home shows, the new row is highlighted once (a static tint under reduced motion).
44. If the request is no longer valid, or the system refuses it, the sheet shows "This shortcut can't be added anymore" with "Close", and nothing is stored.
45. If the same shortcut (package, shortcut ID, profile) is already pinned, the sheet says "Already in your favourites" and offers "Close". No duplicate is created.
46. If a new request arrives while a confirmation is open, the newer request replaces the older one, which is treated as cancelled. The platform leaves the choice to the launcher.
47. A request from a work app is added with the work badge. A request from a Private Space app is answered with "Shortcuts from Private Space can't be added" and "Close", and is never accepted, because nothing about private apps may be stored.
48. Cancel stores nothing and tells the requesting app nothing; the platform sends no answer for a refusal.
49. Pin-widget requests use the same entry point and are specified in [widgets.md](widgets.md) section 2.5.
50. **Without the home role** the system does not send requests to DastLauncher, and apps that ask whether pinning is supported are told by the system whether the current home app supports it. Nothing shows and nothing is stored. Shortcuts the user pinned while DastLauncher was home stay in favourites; whether they still start is checked on the device (section 6). If one cannot start, tapping it shows a snackbar "Set DastLauncher as your home screen to open shortcuts" with "Set as home".
51. DastLauncher tells the system the complete set of its pinned shortcuts for a package and profile every time that set changes, because the platform call replaces the whole set. The set is the union of pinned shortcuts in favourites and folders.
52. Shortcuts pinned in another launcher are not imported: no public API exposes them to a different launcher.

### 2.9 Choices made

| Choice | Instead of | Why |
|---|---|---|
| One App sheet for long-press, swipe and accessibility | Niagara's swipe pop-up plus long-press sheet; Grace's popup plus details sheet | One place to learn, build and test (Niagara pitfall: a pop-up per app multiplies surface) |
| Bottom sheet anchored to the screen bottom | Pixel's popup anchored to the icon | Reachable with the thumb wherever the row is; holds a widget and a reply field |
| Actions as a fixed grid at the bottom | Niagara's long list with an "Advanced" group | Rename and icon are one tap away, not hidden in a header tap or a collapsed group |
| Long-press opens the sheet; reordering lives in the editor | Long-press-and-drag to reorder | No conflict between a long-press and a drag, and no accidental moves |
| Hiding offers both levels by name | A single "hide" | The user chooses between still searchable and invisible, in words from search |
| Folders as bottom sheets, one level deep | Inline expansion; nested folders | Thumb reach and a bounded mental model |
| Pinned shortcuts become favourites | A separate shortcut area | A list launcher has one place for things the user chose |

## 3. States

| State | What shows | Way out |
|---|---|---|
| Shortcut cache cold | Sheet waits at most 150 ms, then opens without shortcuts and adds them | The read completes |
| App has no shortcuts | No shortcut block | Normal |
| Not the home app | Shortcut block line with "Set as home"; pin requests never arrive | "Set as home" |
| Notification access missing | The notifications card of [notifications-and-media.md](notifications-and-media.md) rule 5 | "Allow" or "Not now" |
| Work apps paused | State line, reduced blocks (rule 30) | "Turn on" |
| App suspended or archived | State line (rule 30) | "Open" or "Restore" |
| Private Space entry | Header, shortcuts, App info, Uninstall | Normal |
| Entry removed while open | Sheet closes, snackbar | Normal |
| Pinned shortcut disabled or removed by its app | Dimmed row; tap shows the app's message | Shortcut sheet "Remove from favourites" |
| Pin request no longer valid | "This shortcut can't be added anymore" | "Close" |
| Pin request from Private Space | Refusal message | "Close" |
| Empty folder after last removal | Folder deleted, snackbar with Undo | Undo |

## 4. Settings

The App sheet itself has no settings. Related options live elsewhere:

| Setting | Where | Default | Owner |
|---|---|---|---|
| Row swipe toward the thumb side | Settings > Gestures | Open app sheet | [gestures.md](gestures.md) |
| Row swipe toward the other side | Settings > Gestures | Nothing | [gestures.md](gestures.md) |
| Hidden apps | Settings > App list and rail | None hidden | [app-index-and-profiles.md](app-index-and-profiles.md) |
| Notification access and filters | Settings > Notifications and media | See owner | [notifications-and-media.md](notifications-and-media.md) |

## 5. Accessibility

- **Without gestures.** Every app row exposes the custom action "App options", which opens the App sheet; a folder row exposes "Open folder"; a pinned shortcut exposes "Shortcut options". Every action inside the sheets is a standard button, so nothing in this spec needs a long-press or a swipe. Rows also expose the actions that [gestures.md](gestures.md) and [notifications-and-media.md](notifications-and-media.md) add.
- **TalkBack.** Opening a sheet moves focus to its header, which reads name, profile and states ("Gmail, work, paused"). Reading order follows the visual order of section 2.2; each block has a heading ("Notifications", "Shortcuts", "Actions"). The state line is read before the blocks. Closing returns focus to the row that opened the sheet. Hiding, removing and adding announce the snackbar text politely.
- **Switch Access.** Every shortcut row, its pin button, every action, every folder member and every edit control is a focus stop of at least 48 dp. Reordering folder members uses "Move up" and "Move down". The sheet closes with a visible close button in the header as well as Back.
- **Large text.** At 200 % font scale the header name wraps to two lines, shortcut labels wrap to two lines and then truncate, and the action grid becomes a list (rule 21). The sheet scrolls; no row has a fixed height.
- **Reduced motion.** The sheet appears and disappears with a fade; the pinned-row highlight is a static tint for 2 s.
- **RTL.** Sheets mirror with the layout direction. Placement on wide windows follows the thumb side, which is physical ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 39).
- **Keyboard.** The context-menu key or Shift+F10 opens the sheet for the focused row; Tab moves between blocks, arrow keys inside a block, Enter activates, Esc closes.

## 6. Platform notes

Checked against developer.android.com on 2026-12-12.

- **Shortcut access.** `LauncherApps.getShortcuts` with a `ShortcutQuery` (API 25) whose flags combine `FLAG_MATCH_MANIFEST`, `FLAG_MATCH_DYNAMIC` and `FLAG_MATCH_PINNED`, restricted with `setPackage` and `setActivity`. `FLAG_MATCH_CACHED` (API 30) is not used; `FLAG_MATCH_PINNED_BY_ANY_LAUNCHER` is ignored for a launcher that is not the assistant, so other launchers' pins cannot be read. Every shortcut call needs `hasShortcutHostPermission()`, which is true for the current default launcher, and throws `IllegalStateException` while the profile is locked or not running. Confirmed.
- **Shortcut fields and icons.** `ShortcutInfo` gives short and long label, rank, whether it is dynamic, declared in the manifest or pinned, whether it is enabled and its disabled message. `LauncherApps.getShortcutIconDrawable` and `getShortcutBadgedIconDrawable` draw the icon. `LauncherApps.Callback.onShortcutsChanged` reports changes. Confirmed for the methods named on the `LauncherApps` page; the `ShortcutInfo` field names are to be rechecked when building.
- **Starting.** `LauncherApps.startShortcut` (API 25) throws `ActivityNotFoundException` when the shortcut is gone or disabled and `IllegalStateException` when the profile is locked. Confirmed.
- **Pinning.** `LauncherApps.pinShortcuts(package, ids, user)` is not cumulative: it replaces all of this launcher's pinned shortcuts for the package (rule 51). Confirmed. The reference also says a launcher that loses the shortcut host permission keeps its pinned shortcuts and they "still work"; whether `startShortcut` still succeeds without the home role is not confirmed (rule 50). Test on the emulator in M3.
- **Pin requests.** The system sends `LauncherApps.ACTION_CONFIRM_PIN_SHORTCUT` (API 26) to the default launcher only. `getPinItemRequest(intent)` returns a `PinItemRequest`; `isValid()` says whether it can still be accepted, `accept()` returns false when the request was cancelled meanwhile, and `getShortcutInfo()` gives the shortcut. A refusal needs no call and sends nothing to the requester. `ShortcutManager.requestPinShortcut` and `isRequestPinShortcutSupported` (API 26) report support of the current default launcher; the reference leaves the handling of repeated requests to the launcher (rule 46). Confirmed. The reference adds that `isRequestPinShortcutSupported` also returns false for an app the user has put behind the platform's App Lock; nothing to do on our side.
- **Shortcut-creation screens.** `LauncherApps.getShortcutConfigActivityList(package, user)` lists them; `getShortcutConfigActivityIntent(info)` returns an `IntentSender` to start one (needed for other profiles), throws `SecurityException` without the shortcut host permission, and the result in `onActivityResult` carries a `PinItemRequest`. Confirmed.
- **Uninstall and app info.** See [app-index-and-profiles.md](app-index-and-profiles.md) section 6: `Intent.ACTION_DELETE` with `REQUEST_DELETE_PACKAGES` (normal), and `LauncherApps.startAppDetailsActivity`. Its open items (whether `ACTION_DELETE` honours a profile extra) apply here too.
- **Notification cards in the sheet.** Sending a card's `PendingIntent` from the launcher opts in to lending its foreground start privilege through `ActivityOptions.setPendingIntentBackgroundActivityStartMode` (API 33); the mode `MODE_BACKGROUND_ACTIVITY_START_ALLOWED` is API 34 and `MODE_BACKGROUND_ACTIVITY_START_ALLOW_ALWAYS` is API 36. Confirmed. [notifications-and-media.md](notifications-and-media.md) owns the rest.
- **Photo picker for a custom icon.** See [customisation.md](customisation.md) section 6.
- **Legacy install-shortcut broadcast.** Apps on Android 8 and later pin through `requestPinShortcut`; the old broadcast is not supported. Confirmed in the `ShortcutManager` reference, which names the broadcast only for versions below Android 8.

## 7. Data

- **Database:** pinned shortcuts as favourites or folder members, keyed by package, shortcut ID and profile serial, with an optional custom name and custom icon reference; folders (ID, name, order of members, place on home); folder membership. Personal and work only. Entry customisations (rename, visibility, custom icon) are stored as [app-index-and-profiles.md](app-index-and-profiles.md) section 7 says.
- **Memory only:** the shortcut cache, the open sheet's state, pending pin requests, and everything about Private Space entries and their shortcuts.
- **Backup export:** folders with names and members, and pinned shortcuts by package, shortcut ID and profile kind, as [settings-backup-onboarding.md](settings-backup-onboarding.md) rule 50 requires. On import a pinned shortcut is re-pinned only if its app is installed, DastLauncher holds the home role, and the app still publishes that shortcut ID; otherwise it is skipped and listed in the report. Shortcuts created through a creation screen cannot be restored on another phone when the app does not republish them; the report says so.

## 8. Acceptance criteria

1. Long-press, the row swipe toward the thumb side, the "App options" accessibility action and Shift+F10 each open the same App sheet for the same entry; a screenshot comparison of the four shows identical content.
2. The App sheet of an app with a widget, two notifications and three shortcuts shows header, widget, notifications, shortcuts and actions in that order, with the action grid at the bottom.
3. With 500 apps and a warm shortcut cache, the sheet's first frame appears within 100 ms of the long-press being recognised on the reference emulator, with no block added afterwards.
4. A test app with 3 manifest and 4 dynamic shortcuts shows its 3 manifest shortcuts first, then 2 dynamic ones, each group in rank order; a disabled shortcut is not listed.
5. "Add to favourites" on a shortcut adds it to the end of favourites and calls the pinning API with the complete set for that package; removing it calls the API with the reduced set; killing the process and restarting keeps the favourite.
6. Without the home role, the shortcut block shows the home-role line with "Set as home", and no shortcut API is called (fake verifies).
7. "Create shortcut" on a contacts app with a direct-dial creation screen starts that screen, and the created shortcut appears at the end of favourites.
8. Rename to "Pošta", search "posta" finds it, "Reset name" restores the system label; a 60-character input is cut to 50.
9. "Hide from app list" removes the entry from the list and rail, search still finds it with the hidden badge; "Hide everywhere" removes it from search too; Undo restores the previous level each time; a hidden favourite stays on home.
10. A system app's sheet has no Uninstall button; a downloaded app's Uninstall opens the system confirmation, Cancel changes nothing, and confirming removes every row of it within 1 s.
11. A paused work app's sheet shows "Work apps are paused" with "Turn on", hides shortcuts, widget and notifications, and fills them in after the profile resumes without closing.
12. A Private Space app's sheet (Android 15+ emulator) offers only header, shortcuts, App info and Uninstall; locking the space while it is open closes it within 1 s; a grep of storage afterwards finds nothing about the app.
13. Folder: create from the App sheet with "New folder", add a second app and a pinned shortcut, reorder with "Move up", remove members down to zero and see the folder deleted with Undo; a folder never offers a folder as a member.
14. Tapping a folder member launches it; long-pressing it opens its App sheet over the Folder sheet, and Back returns to the Folder sheet.
15. Pin request (test app calls `requestPinShortcut` while DastLauncher is home): the confirmation shows over the test app; "Add" adds the shortcut to the end of favourites and the test app receives its result intent; "Cancel" adds nothing and the test app receives nothing.
16. A request cancelled before "Add" (fake `isValid` false, or `accept` false) shows "This shortcut can't be added anymore" and stores nothing; a duplicate request shows "Already in your favourites" and creates no second row; two requests in a row leave only the second on screen.
17. A pin request from a Private Space app is refused with its message and leaves no record on disk.
18. With another launcher as home, a pin request from a test app never reaches DastLauncher: no confirmation shows and no record is created.
19. Every control named in sections 2.1 to 2.8 is reachable with Switch Access and TalkBack without a long-press or swipe; screenshot tests of the App sheet, Shortcut sheet and Folder sheet pass in light, dark, 200 % font scale, RTL, and with the thumb side on the left.
20. After a scripted session with notifications open in an App sheet, no notification text is found on disk (shared check with [notifications-and-media.md](notifications-and-media.md) criterion 15).

## 9. Out of scope for 1.0

Editing which shortcuts a sheet shows or adding other apps to an app's sheet (Grace's custom popup); widgets in folders; nested folders; folder colours and icon styles beyond what [home-and-rail.md](home-and-rail.md) defines; screen-time figures (needs usage access); sharing an app or its store link; copying the package name; the platform App Lock action (Android 17); pinning shortcuts from Private Space; importing shortcuts pinned in another launcher; app shortcuts from the legacy install-shortcut broadcast.

## 10. Open questions

1. **Row swipe direction.** The default opens the App sheet on a swipe toward the thumb side, as Niagara does toward its rail. A swipe away from the thumb side is the more natural flick for some thumbs. *Recommended:* keep toward the thumb side as the default, since the other direction falls through to the widget page ([gestures.md](gestures.md)), and revisit after the maintainer has used it for a week on the test phone.
2. **Shortcut count.** *Recommended:* 5, as written; raise to 6 only if testing shows common apps with 6 useful shortcuts.
3. **Pinned shortcuts after losing the home role.** The platform text suggests they keep working. *Recommended:* keep them on home and rely on the snackbar of rule 50 if a start fails; confirm on the emulator in M3.
