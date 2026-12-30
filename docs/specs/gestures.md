# Gestures: the gesture map, bindings and lock-out prevention

Functional spec for milestone M7. It also covers the fixed gestures and the home menu that M3 needs. It follows the template and vocabulary in [README.md](README.md).

Sources:

- plan sections 1–5 and 10
- the notes on Niagara, Kvaesitso, Grace, Victoria and Pixel Launcher in research/
- the specs [home-and-rail.md](home-and-rail.md), [settings-backup-onboarding.md](settings-backup-onboarding.md), [search.md](search.md), [widgets.md](widgets.md), [app-popup.md](app-popup.md) and [glance-header.md](glance-header.md)
- official Android documentation (section 6 says what was confirmed)

The alphabet rail and the touch-ownership arbiter are specified in [home-and-rail.md](home-and-rail.md). This spec relies on them and does not repeat them.

## 1. Purpose

Home responds to a small, fixed set of gestures. The user decides what most of them do. Every gesture has:

- a default
- a way to change it
- a way to do the same thing without the gesture
- a plain explanation when it cannot run

No setting, import or reset can leave the user without a way into search and settings.

## 2. Behavior

Words used in this spec:

- A **binding** is the action assigned to a gesture.
- **Home at rest** is home with no sheet, popup, dialog, search, widget page or settings on top of it, and with the column scrolled to its start.
- **Empty space** is any point of home at rest that no interactive element covers: not a row, a glance header control, a widget or the rail's touch strip. In the one-column home, this is the bare wallpaper of the header zone. The column has no gaps.
- **Toward the thumb side** is a physical direction. With Right it means toward the right edge, with Left toward the left edge ([customisation.md](customisation.md) section 2.8).
- The **home gesture arbiter** is the touch-ownership state machine in [home-and-rail.md](home-and-rail.md). A gesture in this spec is recognized only for a touch that the arbiter has given to home gestures.

### 2.1 The map

| Gesture | Where it counts | Default | Configurable | Non-gesture route |
|---|---|---|---|---|
| Swipe up | Empty space in the header zone of home at rest | Open search | Yes | Search button in the glance header; "Search" accessibility action; typing on a hardware keyboard |
| Swipe down | Home at rest, anywhere the column cannot scroll down | Notification shade | Yes | The system's own swipe from the top edge; "Notifications" accessibility action; home menu entry |
| Double-tap | Empty space on home at rest | Nothing | Yes | Per action (section 2.8) |
| Long-press | Empty space on home at rest | Open home menu | Yes | "Home menu" accessibility action; context-menu key; the "Home menu" row at the end of the app list |
| Row swipe toward the thumb side | An app or pinned-shortcut row on home, a folder member row, an app list row | Open row popup (a pinned shortcut row opens its Shortcut sheet, a folder row its Folder sheet) | Yes | "Notifications and shortcuts" accessibility action; long-press on the row for the App sheet ([app-popup.md](app-popup.md) rule 53) |
| Row swipe toward the other side | The same rows | Open row popup, as above | Yes | As above |
| Home pressed while already home | The Home button or gesture, when home is settled (rule 13) | Open search | Yes | Per action |
| Back | The Back button or gesture | Close the top layer | No | Not needed |
| Swipe toward the non-thumb side on empty space | Home at rest, when the widget page is on | Show the widget page | No, set by the Widget page switch ([widgets.md](widgets.md)) | Home menu "Widgets"; "Widgets" accessibility action |
| Tap a row | Any app row | Launch | No | Not a gesture |
| Long-press a row | Any app, folder or pinned-shortcut row | Open its sheet: the App sheet, Folder sheet or Shortcut sheet | No | "App options", "Open folder" and "Shortcut options" accessibility actions |
| Touch on the rail strip | The rail's strip on the thumb edge | Select a letter and open the list | No | "Open app list" accessibility action ([home-and-rail.md](home-and-rail.md)) |

1. This spec does not cover gestures outside home at rest. The app list, search, the widget page, sheets and settings have their own touch rules. While the column is scrolled away from its start, only the two row swipes apply: a vertical swipe there scrolls.
2. Two bindings may use the same action. A binding may be Nothing. Setting every binding to Nothing is allowed and never hides search or settings (section 2.10).
3. **Choice:** seven bindings, no more. Reasons:
   - The plan names swipe up, swipe down, double-tap and long-press.
   - The two row swipes were already specified in [app-popup.md](app-popup.md).
   - Home-while-home is a gesture that other launchers offer, and it costs one extra row in settings. Its default is Open search, as in Niagara (decided by the maintainer, 2026-12-12). Rule 13 and section 2.12 say how accidents are prevented.

   Sideways swipes on empty space belong to the widget page, so a binding cannot take them away.

### 2.2 Recognizing a gesture

4. All distances are in dp and all times are the platform's, so they scale with screen density and the user's system settings.
5. **Vertical swipe.** After the touch passes the touch slop, the gesture is vertical when the vertical travel is more than twice the horizontal travel. The binding runs on release. A terminal surface never opens in the middle of a gesture. With every binding, one soft haptic fires when the action starts. A swipe that ends without an action is silent from start to end.
   - **Swipe bound to Open search:**
     - Home follows the finger continuously as a live surface.
     - Progress over 190 dp lifts Home while Search enters from below.
     - The swipe commits at 42 % of travel, or on a flick of at least 900 dp/s at 30 % or more.
     - Flinging the finger back cancels at any distance.
     - When released below that, it springs back without flashing or opening the keyboard during the drag.
     - Moving back lowers Home and the Search layer as the finger goes.
   - **Other bindings:**
     - The swipe counts when, on release, the finger has traveled at least 72 dp in the swipe's direction, or at least 40 dp at a release speed of 1000 dp/s or more.
     - Moving back under the mark before release cancels with no action, unless the finger then leaves with such a flick.
     - Flinging the finger back cancels at any distance.
6. **A swipe never starts as a scroll.** A vertical swipe is recognized only when, at touch-down, the content under the finger cannot scroll in that direction.
   - **Up:** The home column ends in the whole app list, so it can always scroll up, and a swipe up on a row or in the column scrolls it. At rest (and with the list closed at its end), a swipe up from the header, a favorite or bare wallpaper drives the live Search transition of rule 5 instead.
   - **Down:** At rest the column cannot scroll down. So a swipe down on a row, in the column, on the glance header or in the header zone moves Home under the finger and is recognized.
   - If the content can scroll, the touch scrolls and no binding runs, even if the list reaches its end during the touch. The user lifts the finger and swipes again.
   - A touch that stops a list that is still gliding from a fling runs no binding either.
7. **A swipe does not count** when it starts in the rail's strip, in a widget that can use the drag ([widgets.md](widgets.md) rule 7), or in a region that the system keeps for its own gestures (section 2.11).
8. **Row swipe.** The numbers and the direction come from [home-and-rail.md](home-and-rail.md) rules 41, 42 and 46:
   - The swipe is horizontal when the horizontal travel is more than 1.5 times the vertical travel.
   - The row follows the finger 1:1 toward the edge that the swipe started for.
   - It counts when armed at 72 dp (at 32 dp, during the drag, for the Row popup), with one tick at the arm and a spring back below it.
   - The numbers and the feedback are the same in both directions, mirrored.

   This spec binds an action to each direction. Each direction runs the binding that this spec's settings screen names for it: "Swipe toward the thumb side" for the swipe toward the thumb edge, "Swipe toward the other side" for the swipe toward the middle of the screen. Both are "Open row popup" by default ([app-popup.md](app-popup.md) rule 53, decided by the maintainer, 2026-12-14), so the popup opens whichever way the row is swiped.

   The row does not claim a swipe toward a side whose binding is Nothing. That swipe goes to the home surface. So toward the middle of the screen, the widget-page swipe applies when the page is on ([home-and-rail.md](home-and-rail.md) decides how the page drag starts from a row), and nothing happens when it is off. Both directions are physical, so a right-to-left language flips neither.
9. **Double-tap.** Two taps on empty space count when:
   - each moves less than the touch slop and ends before the long-press time,
   - the second starts within the system double-tap time after the first ends, and
   - the second lands within the system double-tap slop of the first.

   A single tap on empty space has no action in the launcher, so nothing waits for a second tap and no tap is delayed. The wallpaper is told about the tap (`WallpaperManager.COMMAND_TAP` with the place on the screen), as the platform launcher does, so a live wallpaper that responds to a tap does so here too. A tap in the system gesture region or in the open list is not reported.
10. **Long-press.** A press on empty space that stays within the touch slop for the system long-press time fires with one long-press haptic while the finger is still down. Lifting the finger afterward does nothing more.
11. **Cancel.** If the system cancels the touch (it took over for a system gesture), no binding runs.
12. Haptics follow the system's touch-feedback setting.

### 2.3 Home pressed while already home, and Back

13. When Home is pressed, DastLauncher applies the first rule that matches:
    1. Settings or onboarding is open: close them and return to home at rest ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 14).
    2. A sheet, popup, dialog, search or the widget page is open, or the column is scrolled away from its start: close them and bring the column to its start (home at rest). No binding runs.
    3. Home is at rest, DastLauncher was already in front before the press, and home is **settled**: run the "Home pressed while home" binding. Home is settled when none of these happened in the last 1500 ms:
       - DastLauncher came to the front.
       - A sheet, popup, dialog or search closed, or the column returned to its start.
       - A touch on home ended (a tap, a scroll, a swipe).
       - Home was pressed earlier, whatever that press did.
    4. DastLauncher was not in front (the user comes back from another app or from recents), or home is not settled: show home at rest. No binding runs.
14. After any Home press, the settled test of rule 13 starts again. So a double press, or a Home press right after coming back from an app, never runs the binding, and a binding cannot run twice in a row. A user who presses Home to get home therefore never opens search by accident. Only a deliberate second press on a home screen that has been idle does.
15. **Back** is not configurable.
    - It closes the topmost layer: first a dialog, sheet or popup, then search, then the widget page. Then a column that is scrolled away from its start returns to the start.
    - On home at rest it does nothing.
    - The home root registers one callback of the lowest priority that does nothing. Without it, the system finishes the home activity and starts it again. Every overlay registers its own callback above it.
    - Predictive back shows home behind a closing overlay.
16. **Choice:** Back is not bindable. Reason: Back on a home screen has a fixed meaning in every launcher the user has used, and a binding on it would make an accidental Back press run an action.

### 2.4 The home menu

17. This spec owns the home menu. It is a modal bottom sheet of one-line list items. The items appear in this order, and each is shown only when it applies:
    - "Search"
    - "App list"
    - the mode switcher, which names the current mode (when a mode exists)
    - "Widgets" (when the widget page is on)
    - "Add widget" ([widgets.md](widgets.md) rule 9)
    - "Reorder favorites" (starts reorder mode, [home-and-rail.md](home-and-rail.md) rule 43a)
    - "Wallpaper"
    - "Settings"
    - one item for every action that is bound to a gesture and not already listed above (for example "Notifications", "Quick settings", "Lock screen", or the name of a bound app)
18. "Wallpaper" opens the system's wallpaper chooser. If no app handles it, the item is left out.
19. Every action that a gesture can run therefore has a visible entry that needs no gesture. The menu itself can be opened with the "Home menu" accessibility action, with the context-menu key or Shift+F10 on home, and with the "Home menu" row at the end of the app list ([open question 1](#10-open-questions)).
20. The sheet closes on Back, a tap on the scrim, Home, and when any item is chosen.

### 2.5 What a gesture can be bound to

21. These actions can be bound to the four home gestures and to Home-while-home:

| Action | What it does | Needs |
|---|---|---|
| Nothing | Nothing | None |
| Open search | Opens [search.md](search.md)'s surface | None |
| Open app list | Opens the app list at its start, as [home-and-rail.md](home-and-rail.md) defines | None |
| Open widget page | Shows the widget page | The Widget page switch on |
| Open home menu | Opens the sheet of section 2.4 | None |
| Notification shade | Pulls down the system shade | Install-time permission; platform may refuse (section 6) |
| Quick settings | Pulls down the system quick settings | As above |
| Lock screen | Locks the phone | The lock service (section 2.7) |
| Open settings | Opens DastLauncher's settings at their root | None |
| Open an app | Launches a chosen personal or work app | The app installed and not paused |

22. The two row swipes take only these actions: Nothing, Open row popup, Open app sheet and Open app info. The system's app details page opens for the row's profile, as [app-index-and-profiles.md](app-index-and-profiles.md) rule 58 sets.
23. "Open an app" opens the app picker. Private Space apps are not offered, because nothing about them is stored ([app-index-and-profiles.md](app-index-and-profiles.md) rule 56). The binding is stored as package, activity and profile kind.
24. **Choice:** no recents, power menu or screenshot actions in 1.0. Reason: each needs the accessibility service to do more than the single, narrow job that the plan describes for it, and each one makes the disclosure and the Play review harder.
25. **Choice:** the notification shade and quick settings do not use the accessibility service. Reason: the service is optional, off by default and used only for locking (PLAN.md section 10). A new phone must not need it for the default swipe down.

### 2.6 Settings > Gestures

“Try a gesture” and “Try the Dast Button” show the current binding without running it. The practice area supports the actual gestures, their accessibility actions and a separate control for Home while already on Home. Changing a binding updates the next practice result.

26. The section has three groups:
    - **Home:** Swipe up, Swipe down, Double-tap on empty space, Long-press on empty space, Home pressed while home.
    - **App rows:** Swipe row right, Swipe row left.
    - **Other:** the status row of the lock screen service (section 2.7) and "Reset gestures". "Reset gestures" is an error-colored row that asks for confirmation before every binding returns to its default.

    After the groups, one read-only line says that swiping toward the non-thumb side on empty space shows the widget page, with a link to Settings > Widgets.
27. Each binding row shows the gesture in words ("Swipe up on home") as its title and the current action as its value.
    - It opens a list picker of the actions in section 2.5. A choice applies on tap ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 27).
    - "Open an app" then opens the app picker, and the row's value shows the app's name.
    - An action that needs something that is not yet in place has a short tag in the picker ("Needs lock service", "Widget page is off"). It can still be chosen.
28. Choosing Lock screen without the service starts the explanation and disclosure flow of section 2.7 at once. If the user declines, the binding stays, and using it opens the failure sheet (section 2.9). Every other picker that offers Lock screen (the Dast Button's Tap and Swipe up, "Clock tap opens" and "Date tap opens") behaves the same way: it always lists Lock screen, tags it "Needs Lock screen service" while the service is off, binds it on tap and then starts the disclosure.
29. "Reset this section" returns every binding to its default and does not change the service.
30. Changes take effect immediately. There is no sample pane here: a gesture has nothing to draw.

### 2.7 The lock service

31. Locking the screen is the only thing the service does.
    - It is an accessibility service declared with no event types, no right to read window content and no right to perform gestures or filter keys. It reads nothing on the screen.
    - It is not marked as an accessibility tool, because it does not help people with disabilities. The platform says that for such a service, it shows the user a notification after a while about the service's privacy implications. The disclosure tells the user to expect it.
32. The status row shows one of these states. Each state is shown in words and with a glyph.
    - **Off:** never enabled.
    - **On:** enabled and connected.
    - **Needs attention:** enabled in system settings but not connected. Some phone makers cause this by stopping background services.
    - **Blocked:** the system's restricted-settings rule is stopping it.
33. "Turn on" opens the explanation sheet ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 15) as the prominent disclosure: "Allow DastLauncher to lock the screen. Android calls this an accessibility service. DastLauncher uses it for one thing: pressing the lock button when you ask it to. It does not read your screen, your typing or your apps. You can turn it off at any time. Android may show a reminder about this service now and then; that is normal." Buttons: "Continue" (filled) and "Not now". "Continue" opens the system accessibility settings. On Android 13 and later, with a sideloaded install, the three-step guide of settings rules 21–23 appears first.
34. When the user returns from the system page, DastLauncher reads the state again and updates the row in place. It never asks again on its own.
35. The service is the only way DastLauncher's lock action works. With the service on, Lock screen runs at once. Turning the service off in system settings returns the row to Off and keeps the bindings.
56. **No Device Admin fallback.** Locking through `DevicePolicyManager.lockNow()` is deliberately not offered.
    - Its reference says the call "secures the device in response to an urgent situation, such as a lost or stolen device" and that afterward the device "must be unlocked using strong authentication (PIN, pattern, or password)". So a biometric unlock stops working until the user has typed the code.
    - It also needs a device-admin component with the force-lock policy.
    - On a device with no screen lock, it only puts the screen to sleep.

    A launcher gesture that stops the fingerprint unlock every time is worse than the failure sheet of rule 41. (This rule has this number so that the other rules keep their numbers; it belongs with rules 31–35.)

### 2.8 Non-gesture alternatives

36. Nothing in DastLauncher requires a gesture. Each action in section 2.5 has a route that needs only taps:

| Action | Route without the gesture |
|---|---|
| Open search | The search button in the glance header; typing on a hardware keyboard; the "Search" accessibility action |
| Open app list | The rail; the "Open app list" accessibility action |
| Open widget page | "Widgets" in the home menu; the "Widgets" accessibility action |
| Open home menu | The row at the end of the app list; the "Home menu" accessibility action; the context-menu key |
| Notification shade, Quick settings | The system's own swipe from the top edge; the item in the home menu; the matching accessibility action |
| Lock screen | The phone's power button; the item in the home menu; the "Lock screen" accessibility action |
| Open settings | The row at the end of the app list; "Settings" in the home menu; search; the entry in other launchers |
| Open an app | The app's own row, the app list or search; the item in the home menu |
| Open row popup, Open app sheet, Open app info | "Notifications and shortcuts", "App options" and the sheet's "App info" button |

37. The home surface exposes one accessibility action for each action that is currently bound to a gesture, plus the fixed ones (Search, Open app list, Home menu, Settings, and Widgets when the page is on). They use the action's name, not the gesture's name, so they stay correct when a binding changes.
38. **With TalkBack on**, touch exploration changes what a one-finger swipe does, so the swipes in section 2.1 are not the way in. The accessibility actions and the home menu are. DastLauncher does not try to detect TalkBack and turn gestures off.

### 2.9 When an action cannot run

39. When a bound action cannot run, DastLauncher opens the **failure sheet**, a modal bottom sheet. It never fails silently and never opens a system dialog on its own.
40. The sheet has:
    - a title that names what happened in the user's words ("Swipe down couldn't open the notification shade")
    - one line that says which gesture ran and what it is bound to ("Swipe down on home is set to Notification shade")
    - one line that says why
    - at most one filled button that fixes the cause
    - "Change this gesture" (a text button that opens Settings > Gestures with that row highlighted)
    - "Close"
41. The reasons, and the button that fixes the cause where there is one:

| Action | Cause | Reason line | Filled button |
|---|---|---|---|
| Lock screen | Service never enabled | "Locking needs the DastLauncher lock service, and it is off." | "Turn on" (section 2.7) |
| Lock screen | Service enabled but not running, or the platform refused the lock | "The lock service isn't running. Some phones stop it to save battery." | "Open accessibility settings" |
| Lock screen | Blocked by restricted settings | "Android is holding this back for apps installed outside a store." | "Show me how" (the guide) |
| Notification shade, Quick settings | The platform refused or the call is not available | "Android doesn't let DastLauncher open this on your phone. Swipe down from the top edge instead." | None |
| Open widget page | Widget page switch is off | "The widget page is turned off." | "Turn on" |
| Open an app | The app is uninstalled or disabled | "{App} isn't installed." | "Choose another app" |
| Open an app | Work profile is paused | "Work apps are paused." | "Turn on" when DastLauncher is the home app (as [app-index-and-profiles.md](app-index-and-profiles.md) rule 45); otherwise none |
| Open an app | The app is suspended | "This app is paused." | "Open" (the system explains) |
| Open an app | The app is archived | "{App} is archived." | "Restore" |
| Open an app | Anything else the system refuses | "Android didn't open {App}." | None |
| Open app info | The system refuses | "Android didn't open the app's details." | None |

42. Open search, Open app list, Open home menu, Open settings, Open row popup, Open app sheet and Nothing cannot fail for these reasons and have no entry.
43. **Repeats.** The sheet appears the first time a given gesture fails for a given reason during the life of the process. Every repeat shows a snackbar instead, "{Action} didn't work", with the action "Details", which opens the sheet. When the cause is fixed, the memory for that pair is cleared. This stops a modal sheet from covering home on every swipe.
44. Dismissing the sheet changes nothing. Apart from its buttons, the sheet is read-only.

### 2.10 Lock-out prevention

45. No combination of bindings, switches, imports or resets may leave the user unable to reach search, settings or the app list. These routes work regardless of the gestures:
    - **App list:** the column still scrolls with the rail hidden ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 35).
    - **Settings:** the row at the end of the app list, the "DastLauncher settings" search result (found even when the launcher-settings source is off), the DastLauncher entry in other launchers, and the app-preferences gear that the system shows ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 13). The home menu adds "Settings" too.
    - **Search:** at least one of these is on: a binding to Open search, or the glance search button ([settings-backup-onboarding.md](settings-backup-onboarding.md) rule 36).
46. Settings have four routes that no switch controls. So no gesture binding can lock the user out of settings, and all seven bindings may be Nothing.
47. The one invariant that this spec enforces in Settings > Gestures is the search rule.
    - Changing the last Open search binding to anything else is refused. The row keeps its value and a dialog says "Search would have no way in. Turn on the search button in the home header first", with a button that opens Settings > Home.
    - The reverse case, turning off the glance search button when no binding is Open search, is refused from that side, with a button to Settings > Gestures.
48. [settings-backup-onboarding.md](settings-backup-onboarding.md) rule 38 repairs import, reset and a damaged file: the glance search button is turned on and a "Needs attention" entry says so. An imported "Open an app" binding is skipped and listed in the report if its app is not installed, or if its profile kind has no profile here. The binding then returns to its default (rule 57 there).
49. DastLauncher never removes or changes a binding that cannot run. The failure sheet is how the user finds out.

### 2.11 System gestures and exclusion

50. DastLauncher adds no system-gesture exclusion of its own. The only region that it excludes from the back gesture is the rail's touch strip while home is at rest. [home-and-rail.md](home-and-rail.md) owns that strip and sets its size.
51. The bottom edge belongs to the system. The home and quick-switch gestures cannot be opted out of, so a swipe that starts inside the bottom system gesture region belongs to the system and no binding runs. The same applies to the top status-bar region, which pulls down the system's own shade, and to the side regions in which the system recognizes Back. The regions are read at run time from the window insets, so they change with the user's navigation mode, back-gesture sensitivity and screen shape.
52. With three-button navigation there are no back or home swipes, and the regions shrink to what the insets report. Nothing here is switched off for it.
53. A swipe toward the thumb side that starts inside the back region of the opposite edge is the system's Back gesture. On home at rest that does nothing, and no row swipe runs. This is platform behavior, not a defect.
54. The platform limits how much of a screen edge an app may exclude, but its reference says the limit "does not apply to the input method and home activity".
    - The system decides this when the activity is created, from the intent that created it (home and rail spec, section 6), not from holding the role.
    - At rest the rail excludes its whole strip. It excludes nothing while Back has something to close.
    - Before DastLauncher holds the home role, the system keeps only the lowest 200 dp of the strip, and a touch lost to Back is a cancel.
55. **Dependencies on other systems.** The system launcher owns recents and the home animation; DastLauncher cannot change them (PLAN.md section 10). The system may cancel a touch when its own gesture starts (rule 11).

### 2.12 Choices made

| Choice | Instead of | Why |
|---|---|---|
| Swipes act on release, with one haptic when the action starts | Acting as soon as the distance is met, a haptic at the mark, search following the finger | A small pull or a wiggle of the thumb never causes a vibration or a flash of search (decided by the maintainer, 2026-12-23) |
| A swipe never starts as a scroll | Reaching the end of a list fires the binding | No accidental search while scrolling favorites |
| One home menu that lists every bound action | A menu with fixed items only | Every gesture has a visible route |
| Shade through a permission, lock through the service | One service for everything | The service stays optional and narrow |
| Failure sheet first, snackbar on repeat | A toast, or a silent failure | The user learns why; no modal sheet on every swipe |
| Search is the only invariant on bindings | A guard screen when "everything is hidden" | Settings have four routes that bindings cannot affect; one invariant is simple to test |
| Home pressed while home opens search, but only on a settled home | Doing nothing (the earlier default), or opening search on every second press | Follows Niagara (decided 2026-12-12). The risk is an accidental search when the user presses Home out of habit, for example twice to go home. The settle rule of rule 13 blocks the binding for 1500 ms after resuming, closing anything, touching home or pressing Home, and the binding can be set to Nothing. Search opened this way closes with Back or Home and leaves home as it was |
| Back not bindable | Back as an action | An accidental press must not run an action |
| No sensitivity setting | A distance slider | Thresholds follow system settings; revisit after real use |

## 3. States

| State | What shows | Way out |
|---|---|---|
| Binding is Nothing | The gesture is not claimed; a row swipe toward that side goes to the home surface (the widget page, toward the middle when it is on) | Choose an action |
| Lock service Off | Row reads Off; Lock screen binding stays; using it opens the failure sheet | Turn on, or choose another action |
| Lock service Needs attention | Row reads Needs attention with "Open accessibility settings" | Restart the service in system settings |
| Lock service Blocked | Row reads Blocked with "Show me how" | The restricted-settings guide |
| Binding cannot run | Failure sheet the first time, then a snackbar with "Details" | The sheet's buttons |
| Widget page off with a binding to it | Picker tag; failure sheet on use | "Turn on" |
| Bound app removed | Row value reads "Not installed"; failure sheet on use | Choose another app |
| Search lock-out refused | Dialog that names what to turn on | Go there, or cancel |
| Touch canceled by the system | Nothing | Swipe again |
| Not the home app | Gestures work in "Look around first"; shortcuts and profile controls do not | "Set as home" |

## 4. Settings

All rows are in Settings > Gestures. The defaults here take priority over [settings-backup-onboarding.md](settings-backup-onboarding.md) section 4, which gives four of them.

| Setting | Control | Default |
|---|---|---|
| Swipe up on home | List picker (section 2.5) | Open search |
| Swipe down on home | List picker | Notification shade |
| Double-tap on empty space | List picker | Nothing |
| Long-press on empty space | List picker | Open home menu |
| Home pressed while home (new) | List picker | Open search |
| Row swipe toward the thumb side | List picker: Nothing, Open row popup, Open app sheet, Open app info | Open row popup |
| Row swipe toward the other side | List picker: same | Open row popup |
| Lock screen service | Status row with a button | Off |

Settings search finds these by their titles and these hidden synonyms: swipe, flick, gesture, double tap, tap twice, press and hold, long press, home button, lock, screen off, notifications, shade, quick settings, accessibility service.

## 5. Accessibility

- **TalkBack.**
  - The home surface is one element named "Home", with the custom actions of rule 37. Each action's label is the action's name.
  - The failure sheet is announced when it opens, and focus moves to its title. It reads title, gesture line, reason line, then the buttons.
  - A binding row reads "{gesture}, {action}". The lock service row reads its state.
  - A refusal dialog is announced politely.
- **Switch Access.** Every binding, picker option, the home menu and the failure sheet's buttons are focus stops of at least 48 dp. The accessibility actions of rule 37 are the way to run an action.
- **Large text.** The failure sheet and home menu scroll and wrap. Binding rows wrap their value under the title. The disclosure text is never cut.
- **Reduced motion.** The row's follow-the-finger resistance stays, because it is direct manipulation. Home's overscroll and the Search drag still follow the finger. Their release, the Search settle and the A–Z drop are instant, with no spring and no extreme offset. The spring-back and the sheet's entrance are instant or a fade. Haptics do not change.
- **RTL.** "Toward the thumb side" is physical and does not flip with the language. The order of rows and text in settings follows the layout direction. Up and down never flip.
- **Keyboard.** The context-menu key or Shift+F10 on home opens the home menu. Esc closes any sheet. Tab and arrows move in the home menu and the failure sheet; Enter chooses.
- **Haptics.** Every haptic in this spec has no spoken equivalent and carries no information that is not on the screen. One rule applies to the whole app: a tap is silent and responds with a visible press; a gesture gives one haptic per beat and never two.
  - A long-press gives the platform's long-press haptic.
  - Crossing the distance at which something will happen gives the gesture-threshold haptic, also when a swipe closes Search, the Row popup or the player card.
  - A step gives a tick: a letter of the rail, a step of a slider, a widget stack changing pages, a swapped row, a new widget height, the next page of a widget stack reached by a swipe.
  - A failure without Undo gives the reject haptic. A finished reply or action gives the confirm haptic.
  - Folding back, canceling and Undo are silent.

## 6. Platform notes

Checked against developer.android.com on 2026-12-12 unless a row says otherwise.

| Need | Public API | API level |
|---|---|---|
| Back-gesture exclusion | `View.setSystemGestureExclusionRects`; in Compose `Modifier.systemGestureExclusion` | 29 |
| Home and quick-switch gestures | Cannot be opted out of; `WindowInsets` mandatory system gesture insets tell the app their size | 29 |
| Touch constants | `ViewConfiguration.getScaledTouchSlop`, `getDoubleTapTimeout`, `getScaledDoubleTapSlop`, `getLongPressTimeout`, `getScaledMinimumFlingVelocity` | 3 and later |
| Lock the screen | `AccessibilityService.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)`; not `DevicePolicyManager.lockNow()` (rule 56) | 28 |
| Notification shade, quick settings (service routes, not used) | `GLOBAL_ACTION_NOTIFICATIONS` and `GLOBAL_ACTION_QUICK_SETTINGS` | 16 and 17 |
| Shade and quick settings permission | `EXPAND_STATUS_BAR`, protection level normal | Install-time |
| Accessibility tool flag | `android:isAccessibilityTool` and `AccessibilityServiceInfo.isAccessibilityTool()` | 31 |
| Home press while home | `Activity.onNewIntent` through a `singleTask` or `singleTop` launch mode | The launch-mode text is confirmed; see below |
| Wallpaper chooser | `Intent.ACTION_SET_WALLPAPER` | 1 |
| Predictive back | `OnBackInvokedCallback` | 33 |

- **Exclusion limit.** The `View.setSystemGestureExclusionRects` reference says the system limits the vertical extent of exclusions that it takes into account to 200 dp, and that the limit "does not apply while the navigation bar is stickily hidden, nor to the input method and home activity". Confirmed from the reference and, on 2026-12-22, on a phone with Android 14.
- **Home and quick-switch gestures.** The gesture-navigation guide says apps cannot opt out of them and tells apps to use the mandatory-system-gesture insets. Confirmed.
- **Notification shade and quick settings without the service.**
  - `EXPAND_STATUS_BAR` is documented ("Allows an application to expand or collapse the status bar"), protection level normal.
  - The public `StatusBarManager` reference lists no method that uses it.
  - The platform source marks `StatusBarManager.expandNotificationsPanel()` and `expandSettingsPanel()` as hidden and as unsupported app usage with no target-SDK limit.
  - The non-SDK-interface guide says that list is currently usable but "subject to change without notice" and may be blocked in a future version.

  So the swipe-down default depends on a non-public call. If the call is missing or throws, the failure sheet of rule 41 appears. Not confirmed on a device.
- **Accessibility service.** `GLOBAL_ACTION_LOCK_SCREEN` is documented as "Action to lock the screen" (API 28). The `isAccessibilityTool` reference says that when the flag is false "system will show a notification after a duration to inform the user about the privacy implications of the service" (rule 31). Confirmed. Whether a service can load with no accessibility event types declared is to be checked when the service is built.
- **Restricted settings.** See [settings-backup-onboarding.md](settings-backup-onboarding.md) section 6.
- **Home press.** The activity-element reference confirms that a `singleTask` activity already at the root of its task, and a `singleTop` activity at the top, receive a new intent through `onNewIntent`. It does not say that the system sends the home intent when Home is pressed with the home app already in front, or how that behaves from recents or in three-button navigation. Rule 13 depends on both. Try them in M3, with gesture and three-button navigation.
- **Back at rest on home.** The references that were read do not confirm that the system ignores Back on the home activity and shows no back-to-home animation. Tried in M3.
- **Haptic constants.** Pick the system's gesture-threshold and long-press haptic constants from the current `HapticFeedbackConstants` reference when building. This spec asks only for a light tick and a long-press tick.

## 7. Data

- **DataStore (settings):** the seven bindings as stable action names. "Open an app" adds package, activity and profile kind (personal or work, never a user serial). The lock service's enabled state is not stored; it is read from the system on every resume.
- **Memory only:** which (gesture, reason) pairs have already shown the failure sheet in this process; the service's connection state; the time of the last event that unsettles home (rule 13).
- **Backup export:** the seven bindings by stable names, with an app target as package, activity and profile kind. Not exported: the service state, any permission state, any sheet memory. An unknown action name falls back to the gesture's default and is listed in the report.
- Nothing about a Private Space app is stored or exported.

## 8. Acceptance criteria

1. On a fresh install:
   - swipe up on empty space in the header zone opens search
   - Home pressed on a settled home opens search
   - swipe down asks the system for the notification shade
   - double-tap does nothing
   - long-press opens the home menu
   - a row swipe toward either side opens the Row popup
2. A gesture test with Left selected makes "toward the thumb side" mean leftward; with a right-to-left locale and Right selected it still means rightward.
3. A swipe of 71 dp does nothing; 73 dp runs the binding on release; a 50 dp swipe released at 1100 dp/s runs it and a 30 dp one does not; a swipe that crosses the mark and returns before release does nothing, unless the finger leaves with a flick in the swipe's direction.
4. With a favorites list longer than the screen, a touch that begins scrolling and reaches the end does not run swipe up; a new touch at the end runs it.
5. A swipe that starts in the bottom system region, in the status-bar region or in the rail's strip runs no binding (fake insets).
6. A row swipe of 70 dp springs back; 74 dp runs the binding; the same holds toward the other side, mirrored. The row does not claim a swipe toward a side bound to Nothing, so toward the middle it pages the widget page when on and does nothing when off.
7. Double-tap on empty space runs its binding. A double-tap does not run it if the second tap is late, far away or on a row. A single tap on empty space has no effect in the launcher and no delay (the touch is not held for a second tap), and a live wallpaper receives the tap command once with the place of the touch.
8. Long-press on empty space fires once while the finger is down; movement past the touch slop cancels it.
9. Home pressed:
   - with settings open, returns to home at rest
   - with a sheet, popup, search or the widget page open, or the column scrolled away from its start, closes them or scrolls back and runs no binding
   - with home at rest, DastLauncher in front and no event of rule 13 in the last 1500 ms, runs the binding (opens search by default)
   - from another app, shows home and runs nothing
   - a second time within 1500 ms of any earlier press, of resuming, of closing a sheet or of lifting a finger on home, runs nothing
10. Back closes a sheet or popup, then search, then the widget page, then returns a scrolled column to its start; on home at rest it does nothing; it never runs a binding.
11. The home menu lists, in order, Search, App list, the mode switcher (when a mode exists), Widgets (when on), Add widget, Reorder favorites, Wallpaper, Settings, then each bound action not already listed; binding swipe down to Quick settings and double-tap to Lock screen adds "Quick settings" and "Lock screen".
12. Every action in section 2.5 has the route named in rule 36, and a test with all gestures disabled in the test harness reaches search, the app list, settings and the home menu with taps only.
13. Binding Lock screen without the service opens the disclosure sheet; "Not now" keeps the binding; the next use opens the failure sheet with "Turn on". After the service is enabled in the test environment, the binding locks the screen with no sheet.
14. With the service enabled but disconnected, using Lock screen opens the failure sheet "The lock service isn't running" with "Open accessibility settings", and the status row reads Needs attention.
15. With the shade call made to throw, swipe down opens the failure sheet with no filled button; a second swipe shows a snackbar with "Details", and "Details" opens the sheet.
16. If an app is bound to double-tap and then uninstalled, a double-tap opens the failure sheet "{App} isn't installed" with "Choose another app", and Settings shows "Not installed" in the row. With the work profile paused it says "Work apps are paused".
17. The app picker for "Open an app" offers no Private Space app, and an export has no private package name.
18. With the glance search button off, changing the only Open search binding is refused with the dialog; with one binding left on Open search, turning off the glance button is refused. Setting every other binding to Nothing is allowed, and search and settings stay reachable.
19. Importing a file with the search button off and no Open search binding turns the button on and adds a "Needs attention" entry; an imported "Open an app" binding for a missing app returns to its default and is listed.
20. The status row shows Off, On, Needs attention and Blocked in the corresponding test states, each with a word and a glyph; "Turn on" shows the disclosure text of rule 33 before opening system settings.
21. With TalkBack on, the home element exposes an action for each bound action and for the fixed ones, named by the action; running each works without any swipe.
22. Settings > Gestures at 200 % font scale wraps every row; screenshot tests of the home menu, the failure sheet and the gestures section pass in light, dark, 200 % font, RTL and Left thumb side.
23. The manifest requests `EXPAND_STATUS_BAR` and no other new permission for this spec, and declares the service with no event types and no content-reading capability.
24. "Reset this section" on Gestures restores all seven defaults and leaves the service as it was.

## 9. Out of scope for 1.0

- gestures with more than one finger, pinch, and edge swipes of DastLauncher's own
- binding left and right swipes on empty space
- a swipe-sensitivity or distance setting
- actions for recents, the power menu, screenshots, the flashlight or a pinned shortcut
- a guided gesture tutorial
- per-app or per-profile gestures
- a double-tap on the rail
- gestures on the lock screen
- binding Back
- a lock-out guard screen

## 10. Open questions

1. **A visible route to the home menu.** The menu is opened by long-press by default, and every route without a gesture, other than accessibility actions and a key, needs a visible control. *Recommended:* [home-and-rail.md](home-and-rail.md) puts a "Home menu" row beside "Settings" at the end of the app list. If its owner declines, add a "Home menu" item to the settings search results instead.
2. **The shade call.** The default swipe down depends on a hidden platform method (section 6). *Recommended:* keep the default, try it on the maintainer's phone (Android 14) and on an Android 17 emulator in M3, and change the default to Nothing, with a line in the welcome screen, only if it is blocked on either.
3. **The exclusion cap.** Resolved on 2026-12-22: the home activity is exempt on a phone with Android 14, so the rail excludes its whole strip.
4. **Home pressed while home.** Rule 13 depends on how the system delivers the press, and the 1500 ms settle time is a guess. *Recommended:* keep the rule, try recents, gesture and three-button navigation in M3, and tune the settle time after the maintainer has used it for a week. If the system gives no reliable signal, remove the binding row from 1.0; Open search stays reachable by the swipe in the header zone, the glance button and the keyboard.
5. **Swipe sensitivity.** Grace offers a sensitivity setting. *Recommended:* no setting in 1.0, since the thresholds follow the system; add one only if the maintainer's week of use shows that swipes are missed or fire by mistake.
6. **Swipe up in a one-column home.** The column holds the whole app list, so it can always scroll up, and rule 6 lets a swipe up that starts on a row or in the column scroll it. The swipe up that opens search therefore starts on empty space in the header zone, which is far from the thumb on a tall phone. *Recommended:* ship it this way, since Home pressed while home, the glance search button and the hardware keyboard are the routes within thumb reach, and decide after the maintainer's week whether a long swipe from the column at rest should also count. *Decided (design brief section 4):* at rest the list is closed, so a swipe up anywhere on home opens search; favorites that overflow the screen still scroll, and an open list always scrolls.
