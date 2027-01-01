# Widgets

This spec follows the template and vocabulary in [README.md](README.md). Sources: [settings-backup-onboarding.md](settings-backup-onboarding.md) and official Android documentation (section 6 and Platform references).

## 1. Purpose

The user can host real Android app widgets on a list-first, one-handed launcher that has no 2D desktop grid. Widgets:

- live inline on Home, stacked horizontally, in place of the clock, on the whole screen, or inside a Row popup or a Folder sheet;
- can be resized in height;
- use the system rounded corners on Android 12+;
- survive process death and backup restores, because DastLauncher saves the provider, not only the widget ID that is local to the device;
- keep a provider crash or removal isolated from the rest of the launcher.

## 2. Behavior

### 2.1 Where widgets live (no grid)

1. DastLauncher uses **one widget host** with one fixed ID across every surface. There is no 2D cell grid and no multi-page home desktop.
2. Widgets live in these places:
   - **Home:** in the home column, under the Glance header and above the Media card (when present) and the Favorites.
     - Home can hold several widgets and widget stacks ("Add another widget").
     - A widget can also replace the clock ("Replace clock") or fill the screen ("Fill screen").
     - It leaves a horizontal margin that keeps the Rail's touch strip clear.
     - **Post-1.0:** on expanded windows (`>= 840 dp`), it is inside the supporting pane instead. In 1.0, it stays in the home column at every width.
   - **Row popup** (at most **one** widget per app): added from the box in an empty Row popup or with the App sheet's `"Add widget"` action. The picker offers the widgets of every app, that app's own first. The widget is shown in that app's Row popup (the popup that grows out of the row on a row swipe, [app-popup.md](app-popup.md) rule 55), above notifications and shortcuts. It is as wide as the "More options" button, without the padding that Android puts inside every widget, and exactly as high as its saved height. A long-press opens its options, where "Resize" works as on Home (rule 17). Its height is at most 40 % of the window height. Closing the popup saves the height.
   - **Folder sheet** (at most **one** widget per folder): added with the sheet's `"Add widget"` action, from the widgets of every app. It is shown above the members ([app-popup.md](app-popup.md) rule 36), also at most 40 % of the window height.
3. Every hosted widget fills the column width.
   - On Home, it has the same side margins as the rows and the player card, so it ends before the Rail with either thumb side. A stack does the same, page by page.
   - "Full width" in the widget's options removes both margins. It also moves the padding that Android puts inside every widget out past the edges, so the widget itself touches both sides of the screen. Only then may the widget reach under the Rail.
   - The switch is not shown for a widget that replaces the clock, because the header already gives it its whole width.
   - Height is set explicitly in dp, and the user can resize it.

### 2.2 Widget stacks

4. Widget stacks are supported on Home. A stack holds **2 to 6** widgets. Widgets in a Row popup or a Folder sheet do not stack.
5. A stack is paged sideways.
   - The page that leaves shrinks to 92 % and fades, while the next page grows in. With reduced motion, pages only slide.
   - Under the stack, outside the height of the widgets, a 24 dp row shows one dot per page. The current page's dot is a pill that stretches from dot to dot as the page moves.
   - Tapping a dot opens its page. TalkBack also has "Next widget" and "Previous widget".
6. **Uniform height:** a stack's height is the height of its tallest member (or the stack height that the user set), limited to the viewport bounds. So paging between widgets never moves the Favorites or widgets below the stack.
7. **Touch arbitration:**
   - A horizontal drag inside a stack pages the stack. A drag that starts inside the Rail's touch strip is the exception: it belongs to the Rail.
   - A vertical drag inside a scrollable widget (a list, a grid or another collection) goes to the widget if the widget can scroll in that direction. Otherwise it triggers Home's vertical gestures.
8. **Stack management:** "Add to stack" (for a single widget) and "Edit stack" (for a stacked one) in the widget's options open the stack editor.
   - The editor is a sheet that lists the pages in their order, each with a picture, its name and its position.
   - A page's buttons move it up or down, or remove it from the stack.
   - Below the pages are the other widgets on Home. A tap adds one to the stack.
   - "Add a new widget" opens the picker and puts the chosen widget straight into the stack.
   - Nothing joins a stack by itself.
   - When only 1 item is left, the stack becomes a single widget again.

### 2.3 Adding, binding and configuration

9. **Widget picker:**
   - It opens from `"Widgets"` in the Home menu, `"Add custom widget"` in the header's menu, `"Add another widget"` in the widget's options, or `"Add widget"` in an App sheet, an empty Row popup or a Folder sheet (rule 2 says which widgets it offers).
   - It lists the installed widgets of the personal profile and of any active work or clone profile. Work widgets have the work badge.
   - Widgets are grouped by app. The user can search by app label or widget label.
9a. **Picker rail:** the picker's alphabet is Home's rail ([home-and-rail.md](home-and-rail.md) section 2.3), drawn on the sheet's surface.
    - It has the same letters at the same height on the screen, with the same size, spacing, bow, letter bubble and haptics, on the thumb side set for Home.
    - So the sheet always takes the whole height, and the rail runs beside its title and search field.
    - A Home letter that has no widgets is drawn at 32 %. It opens the next section that has widgets, or the last one. Keys and TalkBack skip it.
    - A widget whose letter is not on Home's rail belongs to the letter before it. Accented Latin letters are filed under their base letter, as in the app list.
    - The gear does not belong here, so its slot stays empty.
    - While the finger is down, the chosen section stays at full opacity and the rest is dimmed to 32 %.
    - The highlighted letter follows the list.
    - The star stands for the suggestions.
    - As in the open app list, the screen edge is left for Back.
10. **Picker previews:** the picker uses the first of these that applies:
    - On Android 15 and later: the preview that the provider generated for the home screen.
    - Otherwise, on Android 12 and later: the provider's preview layout, drawn the way the system launcher draws it.
    - Otherwise: the provider's preview image.

    The first two are real widgets. They are laid out at the size they would get and scaled down as a whole into a box 144 dp high. They take no touches, and TalkBack ignores them. A provider that has none of these previews, or whose preview layout fails, shows the app icon. Under the preview, every row shows the name and the size of the widget, in cells where the provider gives them, otherwise its minimum width and height.
11. **Binding per profile:**
    - DastLauncher takes a new widget ID, prepares the size (section 2.4) and asks Android to bind the widget in its profile.
    - If Android allows it, configuration follows (rule 12).
    - If not, the system's consent dialog opens for that widget and profile. Consent is per profile, unless the user checks `"Always allow"` in the dialog for that profile.
    - If the user cancels the dialog, the ID is deleted at once, nothing is added and a snackbar says `"Widget wasn't added"` (`settings-backup-onboarding.md` rule 19).
12. **Configuration:**
    - If the widget has a configuration screen, it opens before the widget is placed. On Android 12 and later, a provider can mark the configuration as optional. Then the widget is placed at once and can be configured later.
    - The screen is opened through the widget host, because that also works for a provider in another profile. On Android 14 and later, DastLauncher passes on its right to start activities. Without it, the system blocks the start of a screen in another app.
    - When the user finishes, the placement is saved and the widget shows.
    - When the user cancels, the widget ID and the pending record (rule 13) are deleted, and nothing is placed.
13. **Process death during configuration:**
    - Before the configuration screen opens, DastLauncher saves a **pending record** with the widget ID, the target place or stack, the provider, the profile kind and the height. It also remembers which request belongs to it.
    - Android may kill DastLauncher while the user is on the provider's configuration screen, and start it again when configuration ends. DastLauncher then matches the result with the pending record: finishing places the widget, and canceling deletes the ID and the record.
    - The user may also leave configuration without a result (for example, by a force-stop or a reboot). On a cold start, DastLauncher first confirms that no result is pending. It then deletes leftover pending records with their IDs.
14. **Reconfiguration:** when a widget has a configuration screen and the provider allows changing it later (Android 9 and later), the widget's options show `"Configure"`, which opens that screen again.

### 2.4 Sizing, resize and rounded corners

15. **Initial height:**
    - It comes from the provider's target height in cells (Android 12 and later, at 72 dp per cell) when there is one, otherwise from its minimum height.
    - The lowest height is 64 dp, or the provider's minimum resize height if that is more.
    - The greatest height is 70 % of the safe window height, or the provider's maximum resize height (Android 12 and later) if that is less.
16. **Reporting the size:** the provider is told the size of its widget when it is created, when it is resized, and when the orientation or the window size changes.
    - On Android 12 and later, it gets the exact size in dp (the width of the column and the chosen height) together with the minimum and maximum.
    - On older versions, it gets only the minimum and maximum width and height.
17. **Resizing:**
    - Resizing starts when the user taps `"Resize"` in the widget's options.
    - **Outline:** an outline with top and bottom drag handles is drawn around the widget. It lies over the widget and takes no space, so nothing on Home moves when resizing starts or ends. It fades in and out.
    - **Dragging:**
      - The edges follow the finger to the pixel, with no touch slop and no snapping.
      - The edge that is not held stays where it is. Pulling the top handle moves only the top edge, over whatever is above, and the rows below do not move.
    - **Release:**
      - When the finger lifts, the height glides to the `16 dp` grid on the expressive spatial spring, with one haptic tick if the height changed.
      - After a drag on the top handle, the widget also slides back under the item above it, because the column keeps no free space above it, and the rows below make room.
      - If the user catches an edge again while it is still moving, the drag continues from where the edge is.
    - There are no stepper buttons, no height number and no Done button.
    - **End:** the height is saved, and resizing ends by itself after 1 s without a touch (8 s if the user never touches an edge), or with Back. Touching an edge again keeps resizing open. The widget keeps the chosen height while it is being saved.
    - The outline and its handles take every touch on them. So a drag on a handle is never read as a scroll, a swipe or a long-press on Home or on the widget.
    - **Size reports:** the provider is told its new size at most every 100 ms, and once more when the edge stops, so its content follows. A report on every frame made the widget redraw all the time and made the edge stutter.
    - At 100 % font scale, the widget is drawn at exactly the saved height. Only with enlarged text may wrapping content grow past it.
    - **Stacks:** the outline goes around the whole stack, whose pages all have one height. The new height is saved for every page that can be resized. The lower limit is set by the tallest page that cannot shrink. Paging is off during resizing.
    - A widget that replaces the clock is resized the same way, in the header. A widget that fills the screen cannot be resized.
    - If the provider does not allow vertical resizing, resizing is off and `"Fixed height"` is shown. There is no horizontal resizing in 1.0, because DastLauncher uses a single-column layout.
    - The height stays in the range of rule 15. It is saved when resizing is idle, or at once for an accessibility action.
18. **Rounded corners:** on Android 12 and later, each widget is clipped to the system's corner radius for widgets. So widgets that use the system's radii line up, and old rectangular widgets get rounded corners too.

### 2.5 Pin-widget requests

19. Another app can ask the home app to add its widget. The system sends these requests only while DastLauncher holds the home role. A request that is empty or not about a widget is ignored.
20. A modal bottom sheet asks for confirmation. It shows the provider's name, its app icon with the work badge where it applies, and the preview (rule 10), with the title `"Add widget to home screen?"`, `"Add widget"` (filled) and `"Cancel"` (text).
21. On `"Add widget"`, DastLauncher takes a widget ID, accepts the request with it, runs configuration if the widget needs it (rule 12) and saves the placement. If the system refuses or the user taps `"Cancel"`, the ID is deleted and the sheet closes.

### 2.6 Recovery cases and lifecycle

22. DastLauncher listens for widget updates from the moment Home starts until it stops, and not while Settings is in front.
23. **Orphan IDs:** on startup, after the placements and the app index are loaded, DastLauncher deletes every widget ID of its host that belongs to no placement and no pending record.
24. **Provider uninstalled or updating.** Android no longer knows the widget, or reports it as removed:
    - If the provider's package is in the middle of an update, `"Updating widget…"` shows for a short time, and the widget is created again when the update finishes.
    - If the package is uninstalled, or no longer offers that widget, the slot stays as a **"Widget unavailable"** card. The card shows the saved app or widget name, `"Replace"` (opens the picker) and `"Remove"`. If the app is later reinstalled with the same widget, the card changes to `"Set up"` (rule 27). Otherwise it stays until the user removes it, so a widget never disappears without notice.
25. **Stale ID.** Android does not know the saved widget ID, but exactly that widget is installed in its profile:
    - DastLauncher takes a new ID and tries to bind the widget again.
    - If Android allows it and the widget has no configuration, or only an optional one, the new ID is saved without telling the user, and the widget shows.
    - Otherwise, the stale ID is cleared and the `"Set up"` card shows (rule 27).
26. **Provider crash:**
    - Creating, updating and laying out a widget run inside an error boundary, so a widget that fails never crashes DastLauncher.
    - The slot shows `"Widget couldn't load"` with `"Reload"` (creates the widget again) and `"Remove"`.
27. **After a backup import:**
    - A backup holds the provider, the profile kind, the place, the stack and the height, never the widget ID (`settings-backup-onboarding.md` rules 44–45, 60).
    - An imported widget therefore starts without an ID, as a card with the saved widget label, `"Set up"` and `"Remove"`. If the provider app is not installed yet, the card reads `"App not installed"` with `"Remove"`, and changes to `"Set up"` when the app is installed.
    - `"Set up"` binds the saved widget in the saved profile (rules 11 and 12), for that slot only, so the system dialogs open one at a time. It does this silently when Android allows it, otherwise through the consent and configuration screens.
    - The new widget takes the card's place, with the same position, page in its stack, height, full width setting, and clock or full-screen role. If the user cancels consent or configuration, the card stays exactly as it was.
    - A stale ID found while the provider is installed is handled by rule 25 when the placements load, when Home starts and whenever the providers change.

27a. **The recovery card.** When a widget cannot show itself, every place a widget can live shows the same card: the Home column, a stack page, the clock's place, the full-screen widget and a widget in a popup.
    - The card sits on the wallpaper card surface.
    - It is at least as tall as the saved height, so Home does not move.
    - It shows the saved widget label (with `", work"` for work widgets), a status line, and the buttons of its state in reading order. With large text, the buttons wrap under each other.

| State | Status line | Buttons |
|---|---|---|
| Restored or stale, provider installed | `"Widget not set up"` | `"Set up"`, `"Remove"` |
| Restored, provider not installed | `"App not installed"` | `"Remove"` |
| Bound, provider gone | `"Widget unavailable"` | `"Replace"`, `"Remove"` |
| View could not be created | `"Widget couldn't load"` | `"Reload"`, `"Remove"` |
| Provider updating | `"Updating widget…"` | none |

TalkBack reads the label and status line as one stop and each button as its own stop.

### 2.7 Work profile and Private Space

28. **Work profile (and clone profiles):** work widgets are listed in the picker with the system work badge, and bound and configured in the work profile. While the work profile is **paused**, work widgets stay in place. When the profile is resumed, the views refresh automatically.
29. **Private Space (Android 15+):** Android does not allow home-screen widgets from Private Space apps, and DastLauncher stores nothing about Private Space. Private Space profiles are excluded from the widget picker, Home, Row popups, and pin requests.

### 2.8 The host view and touches

30. **Own host view.** Hosted widgets are shown in DastLauncher's own subclass of the platform's `AppWidgetHostView`. The platform class does not intercept touches, so every child of the widget gets them first. The subclass is responsible for three things:
    - (a) It overrides touch interception, so that the gesture arbiter ([home-and-rail.md](home-and-rail.md) section 2.5) can claim a touch. This is used for the long-press that opens the widget's edit menu and for the horizontal drag that pages a stack. A vertical drag on a scrollable child stays with the widget (rule 7).
    - (b) It passes the arbiter's cancel on to the children.
    - (c) It clips itself to the system corner radius (rule 18).
31. **Touch hand-off.**
    - A touch that starts on a widget is undecided until it passes the touch slop or the long-press time, as on a row (home-and-rail rule 41). Until then, the widget's children get the touch.
    - When the arbiter claims the touch, the subclass takes it from the children, who receive a cancel.
    - A widget can ask its parent not to intercept (a child calls the platform's disallow-intercept request). It then keeps the touch for as long as it asks. The long-press is the exception: the user can always use it to reach "Resize", "Configure" and "Remove" (rule 8).
    - That long-press is also offered as the custom accessibility action "Widget options".
32. **Sizing.** The size is reported as in rule 16. The app does not subtract the host's own padding again. The platform already subtracts the host view's default padding, so the app passes the view's full size.

## 3. States

| State | What shows | Way out |
|---|---|---|
| No widget on Home | Zero height; Favorites start at the column's top line | Add a widget to Home or accept a pin request |
| Binding permission denied | Snackbar `"Widget wasn't added"`; ID deleted | Try adding again and allow |
| Configuration pending or interrupted | The pending record waits for the result; an abandoned one is deleted on the next cold start | Finish or cancel the configuration |
| Restored or not set up | `"Widget not set up"` card with `"Set up"` and `"Remove"` | Tap `"Set up"` to bind & configure, or `"Remove"` |
| Restored, provider not installed | `"App not installed"` placeholder card with `"Remove"` | Install the app (turns into `"Set up"`), or `"Remove"` |
| Provider uninstalled | `"Widget unavailable"` card with `"Replace"` and `"Remove"` | Tap `"Replace"` or `"Remove"` |
| Provider crashed | `"Widget couldn't load"` card with `"Reload"` and `"Remove"` | Tap `"Reload"` or `"Remove"` |
| Not Home role | Pin-widget requests never arrive; existing hosted widgets continue working | Set as home screen for pin requests |

## 4. Settings

Widgets have no page in Settings. Everything is in the widget's options (long-press on a widget): Resize, Configure, Move, Full width, Replace clock, Fill screen, Add another widget, the stack actions and Remove.

## 5. Accessibility

- **TalkBack:** each widget container announces its widget label and profile (`"Weather, work"`). It also has these custom accessibility actions, each only where it applies:
  - `"Widget options"` (the options sheet with `"Resize"`, `"Configure"` and the rest)
  - `"Move up"` / `"Move down"`
  - `"Replace clock"`
  - `"Fill screen"`
  - `"Add another widget"`
  - `"Add to stack"` / `"Remove from stack"`
  - `"Next widget"` / `"Previous widget"` (in stacks)
  - `"Remove"`

  In the stack editor, every button names its widget (`"Move up, Weather"`), and the page line reads its position (`"Page 1 of 3"`). Placeholder cards announce their state and offer the `"Set up"`, `"Reload"`, `"Replace"`, and `"Remove"` buttons in reading order.
- **Switch Access:** resizing uses the custom accessibility actions "Increase height" and "Decrease height" on the resize outline (`16 dp` per action, saved at once); reordering uses `"Move up"` / `"Move down"`; stack paging uses the focusable page dots. No widget operation needs a drag or a swipe.
- **Large text (200 %):** picker rows, stack indicators, edit toolbars, and placeholder cards grow and wrap without clipping. Users can increase widget height by dragging an edge, or with the "Increase height" action, if the provider's `RemoteViews` wrap onto more lines.
- **Reduced motion:** stack paging, edit outlines, and resize adjustments snap or crossfade without spring bounce.
- **RTL:** picker, edit toolbars, and stack paging mirror for RTL. The horizontal margin of widgets on Home follows `Thumb side`, so the Rail always stays clear.
- **Keyboard:** Tab/arrow keys navigate between widgets and controls; Shift+F10 or context-menu key opens the widget's edit menu.

## 6. Platform notes

Checked against `developer.android.com` for API 29–37 on 2026-12-12.

- **Host & manager:** `AppWidgetHost` (`startListening`, `stopListening`, `allocateAppWidgetId`, `deleteAppWidgetId`, `getAppWidgetIds`, `onProviderChanged`, `onAppWidgetRemoved`) and `AppWidgetManager` (`getInstalledProvidersForProfile`, `bindAppWidgetIdIfAllowed`, `ACTION_APPWIDGET_BIND`, `getAppWidgetInfo`). DastLauncher does not declare `BIND_APPWIDGET` (it is `signature|privileged`, for the system only). Confirmed.
- **Configuration & BAL (API 34+):** `AppWidgetHost.startAppWidgetConfigureActivityForResult` (API 21+) handles launches into another profile safely. Apps targeting API 34+ must pass `ActivityOptions.setPendingIntentBackgroundActivityStartMode(MODE_BACKGROUND_ACTIVITY_START_ALLOWED)` so the system does not block launching the provider's configure activity. Confirmed.
- **Sizing & features (API 28–31+):** `AppWidgetProviderInfo.targetCellWidth`, `targetCellHeight`, `maxResizeWidth`, `maxResizeHeight`, `WIDGET_FEATURE_CONFIGURATION_OPTIONAL` (all API 31+), `WIDGET_FEATURE_RECONFIGURABLE` (API 28+), and `AppWidgetHostView.updateAppWidgetSize(Bundle, List<SizeF>)` / `AppWidgetManager.OPTION_APPWIDGET_SIZES` (API 31+, replacing the deprecated 4-int overload). Confirmed.
- **Generated previews (API 35+):** `AppWidgetProviderInfo.generatedPreviewCategories` and `AppWidgetManager.getWidgetPreview()` allow live `RemoteViews` previews in the picker. Confirmed.
- **Rounded corners (API 31+):** `@android:dimen/system_app_widget_background_radius` and `system_app_widget_inner_radius`, enforced with host outline clipping on `AppWidgetHostView`. Confirmed.
- **Pin requests:** `LauncherApps.ACTION_CONFIRM_PIN_APPWIDGET`, `getPinItemRequest`, `PinItemRequest.REQUEST_TYPE_APPWIDGET`, `getAppWidgetProviderInfo`, `accept(Bundle)` (API 26+). Requires `ROLE_HOME`. Confirmed.
- **Host view (API 21+, checked 2026-12-12):** "Build a widget host" says the system creates an `AppWidgetHostView` by default and that "the host can create its own subclass". The AOSP class extends `FrameLayout` and has no touch interception of its own and no corner clipping, so both are the host's job. In Compose, the guide on gestures says a parent can see and consume an event in the Initial pass before its child; it does not say whether an `AndroidView` still gets a touch that a Compose parent consumed in that pass. For this reason, rule 30 does the hand-off inside the View hierarchy and does not rely on `pointerInput`. `RequestDisallowInterceptTouchEvent` is the Compose equivalent of the View call. Confirmed except that last point.
- **Corner radius (API 31+):** `android.R.dimen.system_app_widget_background_radius` and `system_app_widget_inner_radius` are public (`R.dimen`, API 31); the Android 12 widgets page says the launcher crops the widget's background to the rounded corner and that the radius varies by device and launcher.
- **Force-stopped widgets (Android 15+):** Android 15 disables and grays out widgets whose provider package is force-stopped until the user opens the app again; DastLauncher lets the system render that disabled state without treating the widget as uninstalled. Confirmed.

## 7. Data

- **Database:** one record per widget, with:
  - its own stable ID, and Android's widget ID when there is one;
  - the provider, the profile kind (personal or work) and the serial number of the profile;
  - the place (Home, or a popup), and for a popup the app or the folder it belongs to;
  - the order, the stack and the page in it, the height, full width, and whether it replaces the clock or fills the screen;
  - the saved label, and whether its configuration is pending.
- **Memory only:** the widget views, the preview pictures of the picker, and the crash or update status of each slot.
- **Settings (DataStore):** nothing.
- **Backup:** the record without Android's widget ID, the serial number of the profile and the pending state, and nothing from Private Space. A file without full width or order reads as not full width, in file order. On restore, work widgets go to the current work profile, or are skipped if there is none (`settings-backup-onboarding.md` rule 57).

## 8. Acceptance criteria

1. Adding a widget without earlier consent opens the system's consent dialog. Canceling it deletes the new widget ID (the list of the host's IDs shrinks back) and shows `"Widget wasn't added"`.
2. Adding a widget that needs configuration opens its configuration screen, also on API 34–37, where the system restricts starts from the background. Canceling deletes the widget ID and adds no slot.
3. Adding a widget with optional configuration on API 31+ places it at once, while `"Configure"` stays available in its options.
4. Process death simulation: start configuration, kill the DastLauncher process (`am kill`), finish the configuration: the widget is bound and appears. Repeat and cancel: no slot appears and the ID is deleted. Force-stop without finishing: the cold start removes the orphan ID.
5. Resizing changes the saved height, snapped to the 16 dp grid on release and kept between the provider's limits. The provider is told the new size (the exact sizes on API 31+), and the height survives a configuration change and a process restart.
6. A stack holds up to 6 widgets, keeps the same height on all pages without moving the Favorites below it, lets a scrollable widget scroll vertically, and becomes a single widget when reduced to 1 item.
7. On API 31+, a widget without its own rounded background is clipped to the system's corner radius.
8. A pin-widget request while DastLauncher holds the home role shows the confirmation sheet with the preview. Accepting binds and places the widget, and declining deletes the ID.
9. Uninstalling a placed widget's provider turns the slot into `"Widget unavailable"` (no crash, and it does not disappear without notice); updating the provider keeps the slot and refreshes the view.
10. Simulating a stale widget ID while the provider stays installed binds the widget again silently when allowed, or shows `"Set up"` when consent or configuration is needed.
11. A widget whose content throws while it is drawn shows `"Widget couldn't load"` with `"Reload"` and `"Remove"` without crashing Home.
12. A backup contains no widget ID and no profile serial number. Importing it on a fresh emulator creates `"Set up"` cards (or `"App not installed"` when the app is absent), and tapping `"Set up"` binds and configures one widget at a time.
13. Private Space exposes zero providers in the picker and accepts zero widgets.
14. Switch Access can add, page a stack, resize height via the "Increase height" / "Decrease height" actions, reorder widgets on Home, and remove a widget without dragging or swiping.
15. The host view subclass (rules 30–31): a vertical drag on a scrollable test widget scrolls the widget and not Home; a horizontal drag on a stack pages it; a long-press on a widget opens its edit menu even when the child consumes touches; a system back-gesture cancel reaches the child as a cancel. Tested with a fake child view in Robolectric and once on a device with a real collection widget.
16. DastLauncher does not listen for widget updates while Settings is in front (rule 22), checked with a fake host.

## 9. Out of scope for 1.0

- free-form 2D widget grid;
- horizontal resizing;
- custom built-in launcher widgets (Notes, Weather, Calendar);
- forcing launcher theme colors onto third-party widgets;
- widget background opacity/blur overrides;
- Private Space widgets.

### Not built yet

- The Widget page: a separate list of widgets, opened with a swipe toward the non-thumb side.
- A Settings page for widgets, with a list of all placed widgets.
- A dimmed "Work apps paused" cover over work widgets while the work profile is paused.

## 10. Open questions

1. **Widget page entry gesture.** Open until the Widget page is built. *Recommended:* swipe toward the non-thumb side on Home.

## Platform references

- [App widgets overview (Android Developers)](https://developer.android.com/develop/ui/views/appwidgets/overview)
- [Build an app widget host (Android Developers)](https://developer.android.com/develop/ui/views/appwidgets/host)
- [AppWidgetHost (Android Developers)](https://developer.android.com/reference/android/appwidget/AppWidgetHost)
- [AppWidgetManager (Android Developers)](https://developer.android.com/reference/android/appwidget/AppWidgetManager)
- [AppWidgetProviderInfo (Android Developers)](https://developer.android.com/reference/android/appwidget/AppWidgetProviderInfo)
- [AppWidgetHostView (Android Developers)](https://developer.android.com/reference/android/appwidget/AppWidgetHostView)
- [Restrictions on starting activities from the background (Android Developers)](https://developer.android.com/guide/components/activities/background-starts)
- [Support generated widget previews (Android Developers)](https://developer.android.com/develop/ui/views/appwidgets/previews#generated)
- [Provide rounded corners for widgets (Android Developers)](https://developer.android.com/develop/ui/views/appwidgets#rounded-corner)
- [LauncherApps.PinItemRequest (Android Developers)](https://developer.android.com/reference/android/content/pm/LauncherApps.PinItemRequest)
- [Android 12 widget improvements (Android Developers)](https://developer.android.com/about/versions/12/features/widgets)
- [android.R.dimen (Android Developers)](https://developer.android.com/reference/android/R.dimen)
- [Understand gestures in Compose (Android Developers)](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures)
