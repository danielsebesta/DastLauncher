# App popup: App sheet, Row popup, folders and pin requests

Functional spec for milestone M3, with the notification part in M5 and the widget part in M6. It follows the template and vocabulary in [README.md](README.md). Sources: the plan sections 1–5, the notes on Niagara, Pixel Launcher, Grace, Kvaesitso, Victoria, openLauncher, Olauncher and ARK in research/, the specs [app-index-and-profiles.md](app-index-and-profiles.md), [search.md](search.md), [notifications-and-media.md](notifications-and-media.md), [widgets.md](widgets.md) and [settings-backup-onboarding.md](settings-backup-onboarding.md), and official Android documentation (section 6 says what was confirmed).

## 1. Purpose

Every app row has two second layers. A long-press opens the **App sheet**: the app's shortcuts and everything the user can do to the app. A swipe toward the thumb edge opens the **Row popup**, which grows out of the row itself and shows that app's notifications, shortcuts and widget. A home row stays one quiet line, and nothing the user needs is more than one gesture or one accessibility action away. Folders open as a centred popup. When another app asks to put a shortcut on the home screen, DastLauncher asks the user and adds it to favourites.

## 2. Behaviour

Words used in this spec: the **App sheet** is the bottom sheet for one app entry that a long-press opens (an entry is one launchable activity in one profile, as [app-index-and-profiles.md](app-index-and-profiles.md) rule 1 defines). The **Row popup** is the popup that grows out of an app row when the row swipe is armed and released (section 2.10). The **Shortcut sheet** is the sheet for one pinned shortcut. The **Folder sheet** is the centred popup a folder opens; it shares the Row popup's card (rule 54). A **pinned shortcut** is an app shortcut that DastLauncher holds as a favourite or folder member. A **listed shortcut** is one another app asked DastLauncher to pin (a PWA from a browser, for example); it belongs to the alphabetical list whether or not it is also a favourite. The **row swipe** is the horizontal swipe on an app row that [gestures.md](gestures.md) binds; the touch-ownership arbiter in [home-and-rail.md](home-and-rail.md) decides when a touch is a row swipe.

### 2.1 Opening and closing the App sheet

1. The App sheet opens from:
   - a long-press on an app row on home (favourites, the app list), in a search result, or in a Folder sheet;
   - a row swipe toward either side, when the user has bound that side to "Open app sheet" in [gestures.md](gestures.md) (the default for both is the Row popup, rule 53);
   - the "App options" accessibility action on any app row;
   - the context-menu key or Shift+F10 on a focused app row.
2. Every route in rule 1 opens the same sheet with the same content in the same order. **Choice:** two surfaces, as in Niagara (decided by the maintainer, 2026-12-12): the long-press opens the App sheet, for managing the app, and the row swipe opens the Row popup (section 2.10), a quick look at what the app has to say, attached to its row. Shortcuts are in both, so neither route is a dead end, and the popup's "More options" button leads to the sheet.
3. A long-press opens the sheet when the system's long-press time passes, with one long-press haptic. The row does not lift and does not start a drag: favourites are reordered in reorder mode ([home-and-rail.md](home-and-rail.md) rule 43a), which the sheet of a favourite opens with "Reorder favorites".
4. The sheet is a Material 3 modal bottom sheet in `surfaceContainer` with a drag handle. It is as tall as its content, at most 85 % of the window height; longer content scrolls inside it. On windows 600 dp and wider it is at most 640 dp wide and sits on the thumb side; it never crosses a hinge.
5. Home behind the sheet is dimmed with the standard scrim and is inert. The sheet uses standard motion, not expressive motion.
6. The sheet closes on: Back (predictive back shows home behind it), a tap on the scrim, a downward drag on the handle or on content already scrolled to its top, the Home button or gesture, and any action that leaves home (launching the app, a shortcut, a notification, App info, Uninstall).
7. If the entry disappears while its sheet is open (uninstalled, disabled, its profile paused, its Private Space locked), the sheet closes within 1 s of the system event and a snackbar says "{App} is no longer available". A paused work profile is the exception: the sheet stays and switches to the paused state (rule 31).

### 2.2 Content and order

8. From top to bottom, each block present only when it has something to show:

| # | Block | Shows | Owner |
|---|---|---|---|
| 1 | Header | Icon (a tap opens "Change icon", except for Private Space; maintainer decision, 2026-12-24), shown name (a tap opens the app), the original name beneath it when the entry is renamed, profile badge and state tags (work, private, paused, suspended, archived, hidden) | This spec |
| 2 | State line | One line explaining a state that limits the sheet, with one button (rule 30) | This spec |
| 3 | Shortcuts | The app's shortcuts (2.3) | This spec |
| 4 | Actions | The action grid (2.4) | This spec |

The app's widget and its notifications are not in the App sheet; the Row popup shows them (rule 55).

9. Tapping the header launches the app and closes the sheet. The header is a button with the app's name as its label.
10. The action grid sits at the bottom, nearest the thumb. Shortcuts sit between header and actions, so the sheet reads top-down and the most-used controls are in the lower half.
11. The sheet opens with all content already laid out. Shortcuts come from an in-memory cache (rule 15), so nothing pops in after opening. If the shortcut cache misses, the sheet waits for the read for at most 150 ms; after that it opens without the shortcut block and adds it, without animation, when the read completes.

### 2.3 Shortcuts

12. The block lists the entry's manifest and dynamic shortcuts for that activity and profile: manifest shortcuts first, then dynamic ones, each group in the app's own rank order. It shows at most 5. **Choice:** 5. Reason: most apps publish 4 or fewer, and more rows push the actions out of thumb reach. The Row popup shows the same block with the same rows (rule 55).
13. A row shows the shortcut's own icon, without a profile badge and drawn as a circle (a conversation shortcut's contact photo fills it), or a letter when the app gave none, and its short label; the long label is used instead when it fits on one line. Tapping it starts the shortcut and closes the sheet.
14. Each row has a trailing icon button, "Add to favourites". For a shortcut that is already a favourite or folder member the button is filled and labelled "Remove from favourites"; tapping it unpins and removes it everywhere, with a snackbar offering Undo. A listed shortcut is the exception: the button removes only its favourite row, and it stays in the alphabetical list, its folders and its custom name (rule 28); taking it out completely is "Remove from list" in its Shortcut sheet (rule 27), so a stray tap in the owning app's sheet cannot delete a PWA from the list.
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
| Edit | Opens the edit sheet: name field and icon (rules 22–23) | Personal and work entries except DastLauncher's own entry |
| Hide | Opens the visibility menu (rule 24) | Personal and work entries except DastLauncher's own entry, which is never hidden |
| Add widget | Opens the widget picker filtered to this app ([widgets.md](widgets.md) rule 9) | Apps that publish widgets |
| App info | Opens the system's app details page for the entry's profile | Every entry |
| Uninstall | Opens the system's uninstall confirmation for the entry's profile | Every app that is not part of the system image, and every system app with an update installed over it (the system then removes the updates), except DastLauncher's own entry |

21. The grid shows up to four buttons per row on compact windows and up to six on wider ones, each at least 64 dp wide with a one-line label under its icon. At large font scales the grid becomes a vertical list of list items with the same order, so no label is cut. Uninstall uses the `error` colour role for icon and label, and is always last.
22. **Rename.** The edit sheet's name field holds the shown name, selected, with the system label as placeholder. Up to 50 characters; white space is trimmed; saving an empty field or choosing "Reset name" returns the entry to the system label. Done applies, Back cancels. Sorting, search and the rail follow [app-index-and-profiles.md](app-index-and-profiles.md) rules 28–30.
23. **Icon.** The edit sheet shows the current icon; tapping it opens the icon picker ([customisation.md](customisation.md) section 2.4). "Reset icon" appears when a custom icon is set.
24. **Hide.** The menu offers the two levels the entry is not at, using the words of [search.md](search.md) section 2.9:
   - "Hide from app list" sets **Search only**: gone from the app list and the rail, still found by search.
   - "Hide everywhere" sets **Never**: gone from the app list, the rail and search; reachable only from Settings > Home screen > Hidden apps.
   - "Show in app list" returns a hidden entry to **Shown everywhere**.

   After a change a snackbar names the new level and offers Undo; after "Hide everywhere" it also says where the entry can be found again (Settings > Home screen > Hidden apps). A hidden favourite stays in favourites and folders ([app-index-and-profiles.md](app-index-and-profiles.md) rule 34), and its sheet still opens there.
25. **App info and Uninstall** follow [app-index-and-profiles.md](app-index-and-profiles.md) rules 58–61. The system's own dialogs confirm; DastLauncher never uninstalls without them. After uninstalling, every row of the entry disappears within 1 s of the removal event.
26. When an action fails to start (the system screen is missing, or the profile refuses), the sheet stays open and a snackbar says why.

### 2.5 Shortcut sheet

27. Long-pressing a pinned or listed shortcut, its row swipe toward either side, or its "Shortcut options" accessibility action opens the Shortcut sheet in the App sheet's layout and components: header (shortcut icon, shown name, the owning app's name and badge; tapping it starts the shortcut), then an Actions group with Edit (the edit sheet of rules 22–23: name field and icon picker, resetting the name to the shortcut's label and the icon to the shortcut's own icon), Folder (the folder picker, with membership switches and a new-folder field), "Open {app} menu" (opens the owning app's App sheet in place; left out when the owning package has no entry), "Add to favourites" or "Remove from favourites" (whichever applies; removing a listed shortcut takes out only the favourite row), then option rows for Change icon (the same icon picker) and "Remove from folder" (only when the sheet was opened from that folder), and, for a listed shortcut only, "Remove from list" last and destructive, which removes it completely. Both removals and leaving a folder offer Undo, which restores the listed record, the favourite and folder positions, the custom name and the custom icon. An action that does not apply is left out, never shown disabled.
28. A pinned shortcut can be a favourite or a folder member, and can be renamed. It is never hidden. A listed shortcut also appears in the alphabetical list under its shown name, beside the apps, and starts as a favourite when the pin is accepted; removing it from favourites leaves it in the list, its folders and its custom name, and only "Remove from list" in its Shortcut sheet takes it out completely. A shortcut pinned from the App sheet is not listed and stays out of the app list, so hiding has no meaning for it.

### 2.6 States inside the App sheet

29. The header tags and the state line never rely on colour alone: every state has a glyph and a word.
30. The state line shows for these states, one at a time, in this priority order:

| State | State line | Button | Effect on the other blocks |
|---|---|---|---|
| Work apps paused | "Work apps are paused" | "Turn on" | Shortcuts are hidden; Favourite, Folder, Edit, Hide and App info stay |
| App suspended (app timer, focus mode, device policy) | "Paused by {reason the system gives}" or "This app is paused" | "Open" (the system shows its explanation) | Shortcuts are hidden; other blocks stay |
| App archived (Android 15+) | "Archived. Open it to restore." | "Restore" | Shortcuts are hidden; other blocks stay |
| Not the home app | None (only the shortcut block line of rule 18) | n/a | n/a |

31. "Turn on" follows [app-index-and-profiles.md](app-index-and-profiles.md) rule 45; once the profile is available the sheet (or the popup) fills in its blocks without closing. The Row popup shows the same state line and applies the same effects, and also hides its widget and notifications where the table says (rule 58).
32. A Private Space entry's sheet has: header, shortcuts, App info and Uninstall. Its Row popup has notifications and shortcuts (rule 58). When the space locks, the sheet and the popup close within 1 s and nothing of them stays in memory ([app-index-and-profiles.md](app-index-and-profiles.md) rule 53).

### 2.7 Folders

33. A folder holds apps and pinned shortcuts from the personal and work profiles, at least one member and no fixed maximum. Folders never contain folders or widgets. Private Space entries cannot be members. **Choice:** no nesting. Reason: Niagara's stated one: with depth, users lose track of where an app lives.
34. **Adding to a folder.** The App sheet's Folder button opens the folder picker: a sheet listing every folder with a checkbox (checked where the entry is already a member) and a "New folder" row. Checking or unchecking applies at once. "New folder" asks for a name (prefilled "Folder", up to 30 characters, not empty), creates the folder with this entry as its first member, and places it where [home-and-rail.md](home-and-rail.md) places new folders. An entry may be in favourites and in any number of folders.
35. **Opening.** Tapping a folder row, long-pressing it, swiping it toward the thumb side, or its "Open folder" accessibility action opens the Folder sheet. **Choice:** the Row popup's card, centred in the window and not anchored to the row (decided by the maintainer, 2026-12-15, after the Row popup's edge-flush card looked unfinished beside it). Reason: the row can sit high on a tall screen, and a card in the middle of the window keeps every member within reach without a second layout; Rename and Add apps still open as bottom sheets over it.
36. **Folder sheet content,** top to bottom: header (folder name and member count); the member rows in the user's order, each like a favourite row with icon, name, badges and the newest Preview as [notifications-and-media.md](notifications-and-media.md) rule 12 shows on favourites; then an action row: "Rename", "Edit members" and "Delete folder" (error colour).
37. Tapping a member launches it and closes the Folder sheet. Long-pressing a member opens that member's App sheet or Shortcut sheet on top; its row swipe opens its Row popup (an app, while the finger moves as rule 53 says) or its Shortcut sheet (a pinned shortcut, on release) on top; Back, or anything else that closes the popup, returns to the Folder sheet unchanged and at its scroll position. Launching from the popup closes both. In Edit members the swipe does nothing. An app member row has the "Notifications and shortcuts" accessibility action. [folders.md](folders.md) rule 7 has the details.
38. **Edit members** turns the member rows into a list like the reorder mode of the favourites: icon and name stay where they were, and each row ends with a cross that removes the member and a drag handle. A dragged row lifts and follows the finger, the others make room on the spatial spring, there is one tick on pick-up and one per place, and the new order is saved once, when the finger lifts. TalkBack offers "Move up" and "Move down" on the handle, and the arrow keys do the same. An "Add apps" row at the end opens the app picker of the favourites (personal and work apps, no private ones) with current members checked. Done leaves edit mode. Changes apply at once.
39. Removing the last member deletes the folder and shows a snackbar with Undo. "Delete folder" asks for confirmation in a dialog that says the apps stay installed and stay in the app list; it removes the folder, and pinned shortcuts that were only in that folder are unpinned.
40. Hidden members stay in the folder and show as usual. A member that is uninstalled becomes a tombstone ([app-index-and-profiles.md](app-index-and-profiles.md) rule 13). What a folder row shows when fewer than two members are visible is decided by [home-and-rail.md](home-and-rail.md).

### 2.8 Pin-shortcut requests

41. While DastLauncher holds the home role, the system sends it every request another app makes to pin a shortcut (for example a browser's "Add to home screen"). DastLauncher receives it in a dedicated, translucent confirmation activity, so the request is answered over the requesting app without bringing home to the front.
42. A shortcut the user already confirmed in the requesting app (a browser's "Install app" or "Add to home screen") is accepted at once and appended to favourites, with no second confirmation in the launcher: the prompt stays in the browser (maintainer, 2026-12-17). Removing it from favourites later leaves the pinned shortcut itself to the system shortcut options. Only a duplicate, a lapsed request, a Private Space refusal and pin-widget requests show the modal bottom sheet: the item's icon and label, the requesting app's name and profile badge, and the line "Add to your favourites?" where a choice remains. Buttons: "Add" (filled) and "Cancel" (text). Back, a scrim tap and Home cancel.
43. Accepting first checks that the request is still valid, then accepts it. If the system confirms, the shortcut is appended to the end of favourites and the user stays in the requesting app. The next time home shows, the new row is highlighted once (a static tint under reduced motion).
44. If the request is no longer valid, or the system refuses it, the sheet shows "This shortcut can't be added anymore" with "Close", and nothing is stored.
45. If the same shortcut (package, shortcut ID, profile) is already pinned, the sheet says "Already in your favourites" and offers "Close". No duplicate is created.
46. If a new request arrives while a confirmation is open, the newer request replaces the older one, which is treated as cancelled. The platform leaves the choice to the launcher.
47. A request from a work app is added with the work badge. A request from a Private Space app is answered with "Shortcuts from Private Space can't be added" and "Close", and is never accepted, because nothing about private apps may be stored.
48. Cancel stores nothing and tells the requesting app nothing; the platform sends no answer for a refusal.
49. Pin-widget requests use the same entry point and are specified in [widgets.md](widgets.md) section 2.5.
50. **Without the home role** the system does not send requests to DastLauncher, and apps that ask whether pinning is supported are told by the system whether the current home app supports it. Nothing shows and nothing is stored. Shortcuts the user pinned while DastLauncher was home stay in favourites; whether they still start is checked on the device (section 6). If one cannot start, tapping it shows a snackbar "Set DastLauncher as your home screen to open shortcuts" with "Set as home".
51. DastLauncher tells the system the complete set of its pinned shortcuts for a package and profile every time that set changes, because the platform call replaces the whole set. The set is the union of pinned shortcuts in favourites, folders and the alphabetical list; leaving a listed shortcut out would unpin it on the platform while it stays in the list.
52. Shortcuts pinned in another launcher are not imported: no public API exposes them to a different launcher.

### 2.9 Choices made

| Choice | Instead of | Why |
|---|---|---|
| App sheet for long-press, Row popup for the swipe | One sheet for both | Follows Niagara (decided 2026-12-12). The swipe is a quick look at the app's notifications and shortcuts beside its row; the long-press manages the app. Shortcuts are in both, and the popup leads to the sheet, so neither is a dead end |
| App sheet anchored to the screen bottom; Row popup anchored to its row | A bottom sheet for both | The sheet is reachable with the thumb wherever the row is. The popup stays attached to the app it describes, so a notification is read next to its app; it moves to stay in the window, and holds a widget and a reply field |
| Actions as a fixed grid at the bottom | Niagara's long list with an "Advanced" group | Rename and icon are one tap away, not hidden in a header tap or a collapsed group |
| Long-press opens the sheet; reordering lives in reorder mode | Long-press-and-drag to reorder | No conflict between a long-press and a drag, and no accidental moves |
| Hiding offers both levels by name | A single "hide" | The user chooses between still searchable and invisible, in words from search |
| Folders as one-level popups | Inline expansion; nested folders | Thumb reach and a bounded mental model |
| Pinned shortcuts become favourites | A separate shortcut area | A list launcher has one place for things the user chose |

### 2.10 The Row popup

53. **Opening.** The Row popup opens **while the finger moves**: a row swipe toward either side (1.5:1 horizontal bias) opens it at 32 dp from the touch, with one light tick, on an app row on home, in the app list and in a Folder sheet (maintainer decision, 2026-12-24; before, 72 dp and on release). The row springs back to its place at that moment. Lifting the finger beyond the threshold leaves the popup open. Moving it back to 70 % of the distance folds the popup into the row, without a tick, and lifting then leaves nothing open; the same touch can open it again. A gesture the system takes over folds it as well. It also opens from the "Notifications and shortcuts" accessibility action and from Shift+Enter on a focused app row. Both row swipes' default binding is "Open row popup"; a side bound to something else keeps the 72 dp swipe that is decided on release, and a side bound to Nothing is not a row swipe at all ([gestures.md](gestures.md) rule 8). The popup's content and its fallback are the same whichever side opened it. Search results have no row swipe and so no popup. A pinned shortcut row and a folder row do not open a popup: their swipe opens the Shortcut sheet and the Folder sheet on release (rules 27 and 35), and a suggested app's swipe dismisses the suggestion.
54. **It grows out of the row.** The popup grows out of the row's own bounds: it starts with the row's size and position and is uncovered as a card on the expressive fast effects spec, in 100 to 130 ms and without overshoot, and folds back into the row on the default effects spec, in about 200 ms. The card fades in over the first fifth of that way, while its icon and name lie exactly on those of the row, also where the finger has pulled it; only then do they move to their place in the header. Folding back runs the same way in reverse, so nothing jumps between the row and the card (maintainer request, 2026-12-24). The card's top edge is the row's top edge and it extends downward; when it would not fit below the row, its bottom edge is the row's bottom edge and it extends upward; either way it is moved only as far as needed to stay inside the window insets. It is centred in the window with the same margin of 24 dp on both sides, so nothing of the home column peeks out beside it, and at most 360 dp wide; it keeps 16 dp clear of the system bars and the keyboard and never crosses a hinge (beside a fold it is centred on the thumb side). Its corners are 28 dp (`extraLarge`). It is as tall as its content, at most 60 % of the window height (or 280 dp where that is more and fits, so a landscape phone still has room); longer content scrolls inside it while "More options" stays in view. The Folder sheet is the same card, centred vertically in the window and at most 85 % of its height; it grows from its own centre with the expressive fast spatial spring over the standard scrim. Its surface is `surfaceContainerHigh`. Home behind the Row popup keeps its brightness and nothing on it moves; a soft shadow (6 dp) lifts the card off it. Home is inert meanwhile, except that the row itself is drawn at the top of the card, as its header.
55. **Content,** from the top, each block present only when it has something to show:
    1. Header: the row (icon, shown name, badges). Tapping it launches the app and closes the popup.
    2. State line (rule 58).
    3. Widget: the one widget the user added to this app ([widgets.md](widgets.md) section 2.1), at most 30 % of the window height.
    4. Notifications: the app's cards, newest first, with actions, inline reply, dismiss and "Clear all", or the "Turn on notification access" card ([notifications-and-media.md](notifications-and-media.md) section 2.5). With no notification there is no Notifications heading and no "No notifications" line: the block is left out (decided by the maintainer, 2026-12-15).
    5. Shortcuts: the block of rules 12 to 19, with the same rows and buttons.
    6. One tonal button across the card's foot, "More options", which replaces the popup with the App sheet of the same entry. It is pinned under the scrolling content. Section headings in the popup are `labelMedium` in `onSurfaceVariant`, and the header has no close button (maintainer decision, 2026-12-23): a tap outside, Back, Escape, Home and the dismiss action of screen readers close the popup. Content that scrolls fades at the edge it continues past, instead of ending in a cut line. The arrow beside "Notifications" that hides the rest shows only when a widget or shortcuts are there to hide.

    When the app has no shortcut to list and no notification, and no state line or home-role line explains it, the popup does not open: the App sheet of the same entry opens instead, once the finger lifts beyond the threshold, so the swipe always answers with something to do (decided by the maintainer, 2026-12-14). Only when that cannot be known within the 150 ms of rule 56 (a cold shortcut read) does the card open and, if the blocks stay empty, show one line, "Nothing to show for this app", above the button.
56. The popup opens with its content already laid out: the widget from the host, notifications from the in-memory store, shortcuts from the cache under the 150 ms wait of rule 11. When an inline reply field takes focus the card is lifted above the keyboard and may grow to 85 % of the window height.
57. **Closing.** Back (predictive back shrinks the card into its row), a tap or a drag outside the card (it reaches nothing under it), a sideways swipe of 32 dp on the card where no notification card takes it, the Home button or gesture, any action that leaves home (launching the app, a shortcut or a notification), and "More options". The entry disappearing follows rule 7. One popup or sheet is on screen at a time: opening another replaces it.
58. **States.** The state line and its effects follow rule 30, and the popup hides what the state makes unavailable: with work apps paused it hides widget, notifications and shortcuts and keeps the state line and "More options"; with a suspended app it hides shortcuts; with an archived app it hides shortcuts and widget; without the home role the shortcut block is the home-role line of rule 18. A Private Space entry's popup shows notifications and shortcuts only (rule 19), has no widget ([widgets.md](widgets.md) rule 29), closes within 1 s of the space locking and leaves nothing in memory.
59. Notification text shown in the popup lives in memory only and is never written to disk ([notifications-and-media.md](notifications-and-media.md) rules 33 and 34).

## 3. States

| State | What shows | Way out |
|---|---|---|
| Shortcut cache cold | Sheet or popup waits at most 150 ms, then opens without shortcuts and adds them | The read completes |
| Row popup, nothing to show | One light tick, and the App sheet opens instead; after a cold shortcut read the card shows "Nothing to show for this app" and "More options" | The App sheet, or "More options" |
| App has no shortcuts | No shortcut block | Normal |
| Not the home app | Shortcut block line with "Set as home"; pin requests never arrive | "Set as home" |
| Notification access missing | The notifications card of [notifications-and-media.md](notifications-and-media.md) rule 5, in the Row popup only; the App sheet never shows it | "Allow" or "Not now" |
| Work apps paused | State line, reduced blocks in the sheet and the popup (rules 30 and 58) | "Turn on" |
| App suspended or archived | State line (rule 30) | "Open" or "Restore" |
| Private Space entry | Sheet: header, shortcuts, App info, Uninstall. Popup: notifications and shortcuts | Normal |
| Entry removed while open | Sheet or popup closes, snackbar | Normal |
| Pinned shortcut disabled or removed by its app | Dimmed row; tap shows the app's message | Shortcut sheet "Remove from favourites" |
| Pin request no longer valid | "This shortcut can't be added anymore" | "Close" |
| Pin request from Private Space | Refusal message | "Close" |
| Empty folder after last removal | Folder deleted, snackbar with Undo | Undo |

## 4. Settings

The App sheet itself has no settings. Related options live elsewhere:

| Setting | Where | Default | Owner |
|---|---|---|---|
| Row swipe toward the thumb side | Settings > Gestures | Open row popup | [gestures.md](gestures.md) |
| Row swipe toward the other side | Settings > Gestures | Open row popup | [gestures.md](gestures.md) |
| Hidden apps | Settings > Home screen | None hidden | [app-index-and-profiles.md](app-index-and-profiles.md) |
| Notification access and filters | Settings > Notifications and media | See owner | [notifications-and-media.md](notifications-and-media.md) |

## 5. Accessibility

- **Without gestures.** Every app row exposes the custom action "App options", which opens the App sheet, and "Notifications and shortcuts", which opens the Row popup; a folder row exposes "Open folder"; a pinned shortcut exposes "Shortcut options". Every action inside the sheets is a standard button, so nothing in this spec needs a long-press or a swipe. Rows also expose the actions that [gestures.md](gestures.md) and [notifications-and-media.md](notifications-and-media.md) add.
- **TalkBack.** Opening a sheet or the popup moves focus to its header, which reads name, profile and states ("Gmail, work, paused"). Reading order follows the visual order of section 2.2 for the sheet and of rule 55 for the popup; each block has a heading ("Notifications", "Shortcuts", "Actions"). The state line is read before the blocks. Closing returns focus to the row that opened the sheet or popup. Hiding, removing and adding announce the snackbar text politely.
- **Switch Access.** Every shortcut row, its pin button, every action, every folder member and every edit control is a focus stop of at least 48 dp. Reordering folder members uses "Move up" and "Move down". The sheet closes with Back or a drag; the pages and popups with a header button keep it, and the Row popup closes as described in its layout.
- **Large text.** At 200 % font scale the header name wraps to two lines, shortcut labels wrap to two lines and then truncate, and the action grid becomes a list (rule 21). The sheet scrolls; no row has a fixed height.
- **Reduced motion.** The sheet appears and disappears with a fade; the Row popup does not grow from the row but fades in at its final place, the row still follows the finger during the swipe (direct manipulation) and returns without a spring; the pinned-row highlight is a static tint for 2 s.
- **RTL.** Sheets mirror with the layout direction. Placement on wide windows follows the thumb side, which is physical ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 39).
- **Keyboard.** The context-menu key or Shift+F10 opens the App sheet for the focused row, and Shift+Enter opens its Row popup; Tab moves between blocks, arrow keys inside a block, Enter activates, Esc closes.

## 6. Platform notes

Checked against developer.android.com on 2026-12-12.

- **Shortcut access.** `LauncherApps.getShortcuts` with a `ShortcutQuery` (API 25) whose flags combine `FLAG_MATCH_MANIFEST`, `FLAG_MATCH_DYNAMIC` and `FLAG_MATCH_PINNED`, restricted with `setPackage` and `setActivity`. `FLAG_MATCH_CACHED` (API 30) is not used; `FLAG_MATCH_PINNED_BY_ANY_LAUNCHER` is ignored for a launcher that is not the assistant, so other launchers' pins cannot be read. Every shortcut call needs `hasShortcutHostPermission()`, which is true for the current default launcher, and throws `IllegalStateException` while the profile is locked or not running. Confirmed.
- **Shortcut fields and icons.** `ShortcutInfo` gives short and long label, rank, whether it is dynamic, declared in the manifest or pinned, whether it is enabled and its disabled message. `LauncherApps.getShortcutIconDrawable` and `getShortcutBadgedIconDrawable` draw the icon. `LauncherApps.Callback.onShortcutsChanged` reports changes. Confirmed for the methods named on the `LauncherApps` page; the `ShortcutInfo` field names are to be rechecked when building.
- **Starting.** `LauncherApps.startShortcut` (API 25) throws `ActivityNotFoundException` when the shortcut is gone or disabled and `IllegalStateException` when the profile is locked. Confirmed.
- **Pinning.** `LauncherApps.pinShortcuts(package, ids, user)` is not cumulative: it replaces all of this launcher's pinned shortcuts for the package (rule 51). Confirmed. The reference also says a launcher that loses the shortcut host permission keeps its pinned shortcuts and they "still work"; whether `startShortcut` still succeeds without the home role is not confirmed (rule 50). Test on the emulator in M3.
- **Pin requests.** The system sends `LauncherApps.ACTION_CONFIRM_PIN_SHORTCUT` (API 26) to the default launcher only. `getPinItemRequest(intent)` returns a `PinItemRequest`; `isValid()` says whether it can still be accepted, `accept()` returns false when the request was cancelled meanwhile, and `getShortcutInfo()` gives the shortcut. A refusal needs no call and sends nothing to the requester. `ShortcutManager.requestPinShortcut` and `isRequestPinShortcutSupported` (API 26) report support of the current default launcher; the reference leaves the handling of repeated requests to the launcher (rule 46). Confirmed. The reference adds that `isRequestPinShortcutSupported` also returns false for an app the user has put behind the platform's App Lock; nothing to do on our side.
- **Shortcut-creation screens.** `LauncherApps.getShortcutConfigActivityList(package, user)` lists them; `getShortcutConfigActivityIntent(info)` returns an `IntentSender` to start one (needed for other profiles), throws `SecurityException` without the shortcut host permission, and the result in `onActivityResult` carries a `PinItemRequest`. Confirmed.
- **Uninstall and app info.** See [app-index-and-profiles.md](app-index-and-profiles.md) section 6: `Intent.ACTION_DELETE` with `REQUEST_DELETE_PACKAGES` (normal), and `LauncherApps.startAppDetailsActivity`. Its open items (whether `ACTION_DELETE` honours a profile extra) apply here too.
- **Notification cards in the Row popup.** Sending a card's `PendingIntent` from the launcher opts in to lending its foreground start privilege through `ActivityOptions.setPendingIntentBackgroundActivityStartMode` (API 33); the mode `MODE_BACKGROUND_ACTIVITY_START_ALLOWED` is API 34 and `MODE_BACKGROUND_ACTIVITY_START_ALLOW_ALWAYS` is API 36. Confirmed. [notifications-and-media.md](notifications-and-media.md) owns the rest.
- **Photo picker for a custom icon.** See [customisation.md](customisation.md) section 6.
- **Legacy install-shortcut broadcast.** Apps on Android 8 and later pin through `requestPinShortcut`; the old broadcast is not supported. Confirmed in the `ShortcutManager` reference, which names the broadcast only for versions below Android 8.

## 7. Data

- **Database:** pinned shortcuts as favourites or folder members and listed shortcuts from external pin requests, keyed by package, shortcut ID and profile kind, with an optional custom name; folders (ID, name, order of members, place on home); folder membership. Personal and work only; Private Space shortcuts are never stored. Entry customisations (rename, visibility, custom icon) are stored as [app-index-and-profiles.md](app-index-and-profiles.md) section 7 says; a shortcut's custom icon uses the same per-entry icon choice store, keyed by package, shortcut ID and profile kind.
- **Memory only:** the shortcut cache, the open sheet's state, pending pin requests, and everything about Private Space entries and their shortcuts.
- **Backup export:** folders with names and members, and pinned shortcuts by package, shortcut ID and profile kind, as [settings-backup-onboarding.md](settings-backup-onboarding.md) rule 50 requires. On import a pinned shortcut is re-pinned only if its app is installed, DastLauncher holds the home role, and the app still publishes that shortcut ID; otherwise it is skipped and listed in the report. Shortcuts created through a creation screen cannot be restored on another phone when the app does not republish them; the report says so.

## 8. Acceptance criteria

1. Long-press, the "App options" accessibility action and Shift+F10 each open the same App sheet for the same entry, and a screenshot comparison of the three shows identical content. The row swipe toward either side (default bindings), the "Notifications and shortcuts" action and Shift+Enter each open the same Row popup for the same entry.
2. The App sheet of an app with three shortcuts shows header, shortcuts and actions in that order, with the action grid at the bottom, and no widget or notifications. The Row popup of an app with a widget, two notifications and three shortcuts shows header, widget, notifications, shortcuts and "More options" in that order.
3. With 500 apps and a warm shortcut cache, the sheet's first frame appears within 100 ms of the long-press being recognised, and the popup's first frame within 100 ms of the release of an armed row swipe, on the reference emulator, with no block added afterwards.
4. A test app with 3 manifest and 4 dynamic shortcuts shows its 3 manifest shortcuts first, then 2 dynamic ones, each group in rank order; a disabled shortcut is not listed.
5. "Add to favourites" on a shortcut adds it to the end of favourites and calls the pinning API with the complete set for that package; removing it calls the API with the reduced set; killing the process and restarting keeps the favourite.
6. Without the home role, the shortcut block shows the home-role line with "Set as home", and no shortcut API is called (fake verifies).
7. "Create shortcut" on a contacts app with a direct-dial creation screen starts that screen, and the created shortcut appears at the end of favourites.
8. Rename to "Pošta", search "posta" finds it, "Reset name" restores the system label; a 60-character input is cut to 50.
9. "Hide from app list" removes the entry from the list and rail, search still finds it with the hidden badge; "Hide everywhere" removes it from search too; Undo restores the previous level each time; a hidden favourite stays on home.
10. A system app's sheet has no Uninstall button unless an update is installed over it; a downloaded app's Uninstall opens the system confirmation, Cancel changes nothing, and confirming removes every row of it within 1 s.
11. A paused work app's sheet and popup show "Work apps are paused" with "Turn on"; the sheet hides shortcuts, the popup hides shortcuts, widget and notifications; both fill in after the profile resumes without closing.
12. A Private Space app's sheet (Android 15+ emulator) offers only header, shortcuts, App info and Uninstall, and its popup only notifications and shortcuts; locking the space while either is open closes it within 1 s; a grep of storage afterwards finds nothing about the app.
13. Folder: create from the App sheet with "New folder", add a second app and a pinned shortcut, reorder with "Move up", remove members down to zero and see the folder deleted with Undo; a folder never offers a folder as a member.
14. Tapping a folder member launches it; long-pressing it opens its App sheet over the Folder sheet, swiping it opens its Row popup, and Back returns to the Folder sheet.
15. Pin request (test app calls `requestPinShortcut` while DastLauncher is home): the confirmation shows over the test app; "Add" adds the shortcut to the end of favourites and the test app receives its result intent; "Cancel" adds nothing and the test app receives nothing.
16. A request cancelled before "Add" (fake `isValid` false, or `accept` false) shows "This shortcut can't be added anymore" and stores nothing; a duplicate request shows "Already in your favourites" and creates no second row; two requests in a row leave only the second on screen.
17. A pin request from a Private Space app is refused with its message and leaves no record on disk.
18. With another launcher as home, a pin request from a test app never reaches DastLauncher: no confirmation shows and no record is created.
19. Every control named in sections 2.1 to 2.8 is reachable with Switch Access and TalkBack without a long-press or swipe; screenshot tests of the App sheet, Row popup, Shortcut sheet and Folder sheet pass in light, dark, 200 % font scale, RTL, and with the thumb side on the left.
20. After a scripted session with notifications open in a Row popup, no notification text is found on disk (shared check with [notifications-and-media.md](notifications-and-media.md) criterion 15).
21. Row swipe past 32 dp: the row springs back and, with the finger still down, the popup grows from the row's bounds, with the row as its header; with the row near the bottom of the window the popup opens upward; both stay inside the window insets and on the thumb side, and under reduced motion it fades in with no growth.
22. The popup closes on Back, a scrim tap and Home; a swipe of 70 dp opens nothing; "More options" replaces the popup with the same entry's App sheet; opening a second popup or sheet leaves one on screen.
23. An app with no notifications and no shortcuts, with a warm shortcut cache, opens its App sheet with one light tick instead of a popup; after a cold read that finds nothing, the popup shows "Nothing to show for this app" and "More options".
24. DastLauncher's own entry opens settings on tap, and its sheet offers no Edit (rename), Hide or Uninstall, whatever hidden level a stale record names for its package.

## 9. Out of scope for 1.0

Editing which shortcuts or blocks a sheet or popup shows, or adding other apps to an app's sheet (Grace's custom popup); widgets in folders; nested folders; folder colours and icon styles beyond what [home-and-rail.md](home-and-rail.md) defines; screen-time figures (needs usage access); sharing an app or its store link; copying the package name; the platform App Lock action (Android 17); pinning shortcuts from Private Space; importing shortcuts pinned in another launcher; app shortcuts from the legacy install-shortcut broadcast.

## 10. Open questions

1. **Row swipe direction (settled).** A swipe away from the thumb side is the more natural flick for some thumbs, so both directions open the Row popup by default (decided by the maintainer, 2026-12-14). A user who wants the widget page from a row sets "Swipe toward the other side" to Nothing ([gestures.md](gestures.md) rule 8).
2. **Shortcut count.** *Recommended:* 5, as written; raise to 6 only if testing shows common apps with 6 useful shortcuts.
3. **Pinned shortcuts after losing the home role.** The platform text suggests they keep working. *Recommended:* keep them on home and rely on the snackbar of rule 50 if a start fails; confirm on the emulator in M3.
