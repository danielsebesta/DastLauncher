# Widgets

Functional spec for milestone M6. It follows the template and vocabulary in [README.md](README.md). Sources: the plan sections 1–5, the notes on Grace, ARK, Niagara, Kvaesitso and Victoria in research/, [settings-backup-onboarding.md](settings-backup-onboarding.md), and official Android documentation (section 6 and Platform references).

## 1. Purpose

The user hosts real Android app widgets on a list-first, one-handed launcher that has no 2D desktop grid. Widgets live inline on Home, in a dedicated scrollable Widget page, stacked horizontally, or inside a Row popup, resize cleanly in height, adopt system rounded corners on Android 12+, survive process death and backup restores by persisting providers rather than device-local widget IDs, and isolate provider crashes or removals.

## 2. Behaviour

### 2.1 Where widgets live (no grid)

1. DastLauncher uses **one `AppWidgetHost`** instance (with one fixed host ID) across every surface. There is no 2D cell grid and no multi-page home desktop.
2. Widgets live in three places:
   - **Home inline slot** (optional, setting On by default): is the first item of the home column, under the Glance header and above the Media card when present and the Favourites, on compact/medium windows, or, **post-1.0** (PLAN section 3), inside the supporting pane on expanded windows (`>= 840 dp`); in 1.0 the one-column layout applies at every width. Holds at most **one** widget or **one** widget stack on compact/medium windows so Favourites always stay within lower-screen thumb reach. Leaves a horizontal margin clear of the Rail's touch strip (`niagara.md` §8).
   - **Widget page** (optional, setting On by default): a dedicated single-column vertical scrolling list of widgets and widget stacks, reached by swiping toward the non-thumb side on Home (or via Home menu `"Widgets"`, or an accessibility action). Post-1.0: on expanded windows (`>= 840 dp`), the supporting pane displays Glance and the Widget page list together without needing a swipe, staying wholly on one side of any hinge (`PLAN.md` §4).
   - **Row popup** (at most **one** widget per app): added via the App sheet's `"Add widget"` action (filtered to that app's providers). Renders in that app's Row popup, the popup that grows out of the row on a row swipe ([app-popup.md](app-popup.md) rule 55), above notifications and shortcuts, capped at 30 % of window height.
3. Every hosted widget fills the column width. On Home inline it has the same side margins as the rows and the player card, so it ends before the Rail on either thumb side; a stack does the same page by page. "Full width" in the widget's options removes both margins and moves the padding Android puts inside every widget out past the edges, so the widget itself touches both sides of the screen, and only then may the widget reach under the Rail. The switch is left out for a widget that replaces the clock, because the header already gives it the whole width it has. Height is explicit in dp and user-resizable.

### 2.2 Widget stacks

4. Widget stacks are supported in the **Home inline slot** and as items on the **Widget page**. A stack holds **2 to 6** widgets. Row popup widgets do not stack.
5. A stack renders as a horizontal pager (`HorizontalPager`). The page that leaves shrinks to 92 % and fades while the next one grows in; with reduced motion pages only slide. Under the stack, outside the height of the widgets, a 24 dp row shows one dot per page: the current one is a pill that stretches from dot to dot as the page moves. Tapping a dot opens its page, and TalkBack also has "Next widget" and "Previous widget" (maintainer request, 2026-12-24, replacing the arrow buttons that took 48 dp of the widgets' height).
6. **Uniform height:** a stack's height equals the largest member height (or the user's explicit stack height), clamped to viewport bounds, so paging between widgets never shifts Favourites or widgets below it.
7. **Touch arbitration:** horizontal drags inside a stack page the stack (except drags starting inside the Rail's touch strip, which belong to the Rail). Vertical drags inside a scrollable widget (`ListView` / `GridView` / collection widget) pass to the widget when it can scroll vertically in that direction, and otherwise scroll the Widget page or trigger Home vertical gestures.
8. **Stack management:** "Add to stack" (a single widget) and "Edit stack" (a stacked one) in the widget's options open the stack editor, a sheet with the pages in their order, each with a picture, its name and its position. A page moves up or down or leaves the stack with its buttons. Below them are the other widgets on Home, which join with a tap, and "Add a new widget", which opens the picker and puts the chosen widget straight into the stack. Nothing joins a stack by itself. Removing down to 1 item turns the stack back into a single widget.

### 2.3 Adding, binding and configuration

9. **Widget picker:** opens from Home menu `"Add widget"`, Widget page Edit mode (`"Add"`), Settings > Widgets > `"Manage widgets"`, or an App sheet `"Add widget"` (pre-filtered to that app). Lists installed providers from `AppWidgetManager.getInstalledProvidersForProfile` for the personal profile and any active work/clone profile (work providers carry the work badge), grouped by app and searchable by app or widget label.
9a. **Picker rail:** the picker's alphabet is Home's rail ([home-and-rail.md](home-and-rail.md) section 2.4) on the sheet's surface: the same letters at the same height on the screen, with the same size, spacing, bow, letter bubble and haptics, on the thumb side set for Home (maintainer decision, 2026-12-24). The sheet therefore always takes the whole height, and the rail runs beside its title and search field. A letter of Home without any widget is drawn at 32 % and opens the next section that has some, or the last one; keys and TalkBack step over it. A widget whose letter Home does not have belongs to the letter before it, and accented Latin letters file under their base letter, as in the app list. The gear has no place here, so its slot stays empty. While the finger is down the chosen section stays at full opacity and the rest is dimmed to 32 %. The highlighted letter follows the list. The star stands for the suggestions. As in the open app list, the screen edge stays with Back.
10. **Picker previews:** on Android 15+ (API 35+), if `providerInfo.generatedPreviewCategories` includes `WIDGET_CATEGORY_HOME_SCREEN`, fetch the dynamic preview via `AppWidgetManager.getWidgetPreview()`; otherwise, on Android 12+ (API 31+), draw the provider's `previewLayout`, the way the system launcher does; otherwise load `providerInfo.loadPreviewImage()`. The first two are real widgets: they are laid out at the size they would get and scaled down as a whole into a 144 dp high box, take no touches and are silent for TalkBack. A provider without any of them, or one whose layout fails, shows the app icon. Every row shows the name and the widget dimensions under the preview (`targetCellWidth × targetCellHeight` or `minWidth × minHeight`).
11. **Binding per profile:**
    - Allocate a new ID via `appWidgetHost.allocateAppWidgetId()`.
    - Build initial size options (`2.4`) and attempt `appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, profile, provider, options)`.
    - If `true`: proceed to configuration (rule 12).
    - If `false`: launch `AppWidgetManager.ACTION_APPWIDGET_BIND` with `EXTRA_APPWIDGET_ID`, `EXTRA_APPWIDGET_PROVIDER`, and `EXTRA_APPWIDGET_PROVIDER_PROFILE` (`UserHandle`). Note: consent is per profile (unless the user checks `"Always allow"` in the system dialog for that profile).
    - If the bind dialog returns `RESULT_CANCELED`: call `appWidgetHost.deleteAppWidgetId(appWidgetId)` immediately, add nothing, and show a snackbar `"Widget wasn't added"` (`settings-backup-onboarding.md` rule 19).
12. **Configuration activity through the host:**
    - Check `providerInfo.configure != null`.
    - If Android 12+ (API 31+) `WIDGET_FEATURE_CONFIGURATION_OPTIONAL` is set on `providerInfo.widgetFeatures`, skip mandatory configuration on add and place the widget immediately (it remains reconfigurable later).
    - Otherwise launch the configuration activity **through the host** via `appWidgetHost.startAppWidgetConfigureActivityForResult(activity, appWidgetId, 0, requestCode, options)` — passing `ActivityOptions` with `MODE_BACKGROUND_ACTIVITY_START_ALLOWED` on Android 14+ (`targetSdk 37`) so cross-app/cross-profile configuration launches are never blocked by background activity launch restrictions.
    - On `RESULT_OK`: commit the placement in Room and display the widget.
    - On `RESULT_CANCELED`: call `appWidgetHost.deleteAppWidgetId(appWidgetId)`, delete the pending record (rule 13), and place nothing.
13. **Process death during configuration:**
    - Before calling `startAppWidgetConfigureActivityForResult`, DastLauncher persists a **pending-config** row in Room containing `appWidgetId`, target surface/stack, `provider`, `profileKind`, and `heightDp`, plus stores `requestCode -> placementUuid` in `SavedStateHandle`.
    - If Android kills DastLauncher while the user is in the provider's configuration screen and recreates the activity when the configuration finishes: DastLauncher matches the returned `requestCode` against the persisted pending-config row — committing it on `RESULT_OK`, or calling `deleteAppWidgetId(appWidgetId)` and removing the row on `RESULT_CANCELED`.
    - If the user abandons configuration without an activity result (for example force-stop or device reboot while configuring), DastLauncher detects leftover pending-config rows on cold start (after confirming no configuration result is pending) and sweeps them via `deleteAppWidgetId(appWidgetId)`.
14. **Reconfiguration:** whenever `providerInfo.configure != null` and `WIDGET_FEATURE_RECONFIGURABLE` (API 28+) is set, the widget's edit menu shows `"Reconfigure"` and launches `startAppWidgetConfigureActivityForResult` for the existing `appWidgetId`.

### 2.4 Sizing, resize and rounded corners

15. **Initial height:** computed from `providerInfo.targetCellHeight` (API 31+, at 72 dp per cell) when non-zero, otherwise `providerInfo.minHeight` dp, clamped between `minAllowedHeight` (`max(64 dp, providerInfo.minResizeHeight)`) and `maxAllowedHeight` (`70 %` of safe window height, or `providerInfo.maxResizeHeight` on API 31+ when > 0, whichever is smaller).
16. **Reporting size to providers:** call `AppWidgetHostView.updateAppWidgetSize(options, sizes)` on creation, resize, and orientation/window-size change:
    - On API 31+, pass `List<SizeF>` (`OPTION_APPWIDGET_SIZES`) along with `OPTION_APPWIDGET_MIN_WIDTH`, `MAX_WIDTH`, `MIN_HEIGHT`, and `MAX_HEIGHT` matching the single-column width and assigned height in dp.
    - Below API 31, pass the `minWidth`, `minHeight`, `maxWidth`, `maxHeight` bounds.
17. **Resizing:**
    - Entered by tapping `"Resize"` in the widget's edit toolbar or entering Edit mode on the Widget page.
    - Draws an outline around the widget with top and bottom drag handles. It lies over the widget and takes no room, so nothing on Home moves when resizing starts or ends, and it fades in and out (maintainer request, 2026-12-24). The edges follow the finger to the pixel with no touch slop and no snapping, and the edge that is not held stays where it is: a pull on the top handle moves only the top edge, over whatever is above, and the rows below do not move. When the finger lifts, the height glides to the `16 dp` grid on the expressive spatial spring, with one haptic tick when it changed; from the top handle the widget also slides back under its neighbour, because the column keeps no free space above it, and the rows below make room. An edge caught again on the way goes on from where it is. There are no stepper buttons, no height number and no Done button. The height is saved and resizing ends by itself after 1 s without a touch (8 s if the user never touches an edge), or with Back; touching an edge again keeps it open. The widget keeps the chosen height while it is being saved. The outline and its handles take every touch on them, so a drag on a handle is never taken for a scroll, a swipe or a long-press on home or the widget. The provider hears about its new size at most every 100 ms and once more when the edge rests, so its content follows along; a report on every frame made it draw again all the time and the edge stutter. At 100 % font scale the widget is drawn at exactly the saved height; only with enlarged text may wrapping content grow past it.
    - In a stack the outline goes around the whole stack, whose pages have one height: the new height is saved for every page that can be resized, and the lower limit is the tallest page that cannot shrink. Paging rests meanwhile. A widget that replaces the clock is resized in the same way in the header. A widget that fills the screen offers no resizing.
    - Respects `providerInfo.resizeMode`: if `RESIZE_VERTICAL` is absent (`RESIZE_NONE` or `RESIZE_HORIZONTAL` only), resizing is disabled with `"Fixed height"` shown. Horizontal resizing is absent in 1.0 because DastLauncher uses a single-column layout.
    - Clamps height between `effectiveMinHeight` and `effectiveMaxHeight`. Persists `heightDp` in Room at idle, or at once for an accessibility action.
18. **Rounded corners on API 31+:**
    - On Android 12 (API 31) and later, DastLauncher reads `@android:dimen/system_app_widget_background_radius` (clamped to the host's corner cap) and clips each `AppWidgetHostView` container with `clipToOutline = true` to that corner radius (`PLAN.md` §5). Providers using `system_app_widget_background_radius` and `system_app_widget_inner_radius` align naturally, and legacy rectangular widgets gain clean rounded corners without overlapping edges.

### 2.5 Pin-widget requests

19. When another app sends `LauncherApps.ACTION_CONFIRM_PIN_APPWIDGET` (requires DastLauncher to hold the Home role), DastLauncher reads `LauncherApps.getPinItemRequest(intent)`. If null or `requestType != PinItemRequest.REQUEST_TYPE_APPWIDGET`, it finishes immediately.
20. Shows a confirmation modal bottom sheet displaying the provider's name, app icon/work badge, preview (`2.3` rule 10), and destination selector (`"Home"` or `"Widget page"`, defaulting to `"Widget page"` if the Home inline slot is already occupied or `"Widget page"` is enabled), with `"Add widget"` (filled) and `"Cancel"` (text).
21. On `"Add widget"`: allocates `appWidgetId`, calls `request.accept(Bundle().apply { putInt(EXTRA_APPWIDGET_ID, appWidgetId) })`, runs configuration if required (`2.3` rule 12), and persists the placement. If `accept()` returns `false` or the user taps `"Cancel"`, deletes `appWidgetId` and closes.

### 2.6 Recovery cases and lifecycle

22. `appWidgetHost.startListening()` runs in `onStart()` (whenever Home or the Widget page is active) and `appWidgetHost.stopListening()` runs in `onStop()`.
23. **Orphan ID sweep:** once Room placements and the app index are loaded on startup, compare `appWidgetHost.getAppWidgetIds()` with persisted IDs in Room (excluding active pending-config rows). Call `deleteAppWidgetId(id)` on any orphan ID.
24. **Provider uninstalled vs updating:**
    - When `AppWidgetManager.getAppWidgetInfo(id)` returns `null` (or `onAppWidgetRemoved` fires), check `App index` / `LauncherApps.Callback`: if the provider's package is mid-update (`ACTION_PACKAGE_REPLACED` / `onProviderChanged`), show `"Updating widget…"` briefly and re-create the `AppWidgetHostView` when the update finishes.
    - If the provider package is uninstalled or no longer exposes that `ComponentName` in `getInstalledProvidersForProfile`, keep the slot as a **"Widget unavailable"** card showing the saved app/widget name, `"Replace"` (opens picker), and `"Remove"`. If the app is reinstalled later with the same provider, the card switches to `"Set up"` (rule 27); otherwise the card remains until the user removes it so a widget never vanishes silently.
25. **Stale ID** (a persisted `appWidgetId` returns `getAppWidgetInfo(id) == null`, yet the exact provider `ComponentName` IS installed in that profile):
    - Allocate a new `appWidgetId` and try `bindAppWidgetIdIfAllowed(newId, profile, provider, options)`.
    - If `true` and configuration is absent or optional: update the persisted `appWidgetId` in Room silently and render the widget.
    - If `false` or mandatory configuration is required: clear the stale `appWidgetId` (`null`) and render the `"Set up"` placeholder card (rule 27).
26. **Provider crash:**
    - `AppWidgetHost.createView()` and `AppWidgetHostView` updates/layouts run inside an error boundary (catching `RuntimeException`, `RemoteViews.ActionException`, `DeadObjectException`).
    - A failing widget never crashes DastLauncher. The slot shows `"Widget couldn't load"` with `"Reload"` (re-creates the `AppWidgetHostView`) and `"Remove"` buttons.
27. **Restore / re-bind after backup import:**
    - Backups export `provider`, `profile` (`"personal"` or `"work"`), `surface`, `stackId`/`stackOrder`, and `heightDp` — **never** `appWidgetId` (`settings-backup-onboarding.md` rules 44–45, 60).
    - Imported placements start with `appWidgetId = null` and render as `"Set up"` placeholder cards showing the saved widget label, `"Set up"`, and `"Remove"`.
    - Tapping `"Set up"` runs the single-widget bind + configure flow (`2.3`) for that slot alone, avoiding a burst of system dialogs. If the provider app is not yet installed, the card reads `"App not installed"` with `"Remove"` (and switches to `"Set up"` once the app is installed).
    - Tapping `"Set up"` binds the saved provider in the saved profile (`2.3` rules 11–12, silently when `bindAppWidgetIdIfAllowed` allows it, otherwise through the consent and configuration screens) and the new widget takes the card's place: the same position, page in its stack, height, full width and clock or full-screen role. Cancelling consent or configuration leaves the card exactly as it was. A stale ID found while the provider is installed is handled by rule 25 when the placements load, when Home starts and whenever the providers change.
27a. **The recovery card.** Every place a widget can live (the Home column, a stack page, the clock's place, the full-screen widget and a widget in a popup) shows the same card when the widget cannot show itself. It sits on the wallpaper card surface, is at least the saved height so Home does not move, and shows the saved widget label (with `", work"` for work widgets), a status line and the buttons of its state in reading order, which wrap under each other with large text:

| State | Status line | Buttons |
|---|---|---|
| Restored or stale, provider installed | `"Widget not set up"` | `"Set up"`, `"Remove"` |
| Restored, provider not installed | `"App not installed"` | `"Remove"` |
| Bound, provider gone | `"Widget unavailable"` | `"Replace"`, `"Remove"` |
| View could not be created | `"Widget couldn't load"` | `"Reload"`, `"Remove"` |
| Provider updating | `"Updating widget…"` | none |

TalkBack reads the label and status line as one stop and each button as its own stop. The texts are string resources of `feature/widgets`; the decision itself (`WidgetRecoveryDecision`) holds no text.

### 2.7 Work profile and Private Space

28. **Work profile (and clone profiles):** work widgets are listed in the picker with the system work badge, bound with the work profile's `UserHandle`, and configured via `startAppWidgetConfigureActivityForResult`. While the work profile is **paused** (`UserManager.isQuietModeEnabled`), work widgets stay in place beneath a dimmed `"Work apps paused"` overlay with a `"Turn on"` tap target; touches do not reach the underlying widget. When resumed, views refresh automatically.
29. **Private Space (Android 15+):** Android does not allow home-screen widgets from Private Space apps, and DastLauncher stores nothing about Private Space. Private Space profiles are excluded from the widget picker, Home, the Widget page, Row popups, and pin requests.

### 2.8 The host view and touches

30. **Own host view.** Hosted widgets are created through `AppWidgetHost.createView` and shown as a DastLauncher subclass of `AppWidgetHostView`. The platform class is a plain `FrameLayout`: it does not intercept touches, so every child of the widget sees them first. The subclass owns three things: (a) it overrides touch interception so that the gesture arbiter ([home-and-rail.md](home-and-rail.md) section 2.5) can claim a touch, for the long-press that opens the widget's edit menu and for the horizontal drag that pages a stack, while a vertical drag on a scrollable child stays with the widget (rule 7); (b) it passes the arbiter's cancel through to the children; (c) it clips itself to the system corner radius (rule 18).
31. **Touch hand-off.** A touch that starts on a widget is undecided until the touch slop or the long-press time passes, like a row (home-and-rail rule 41). Until then the widget's children get the touch. When the arbiter claims it, the subclass takes the touch from the children, who receive a cancel. A widget that asks its parent not to intercept (a child calls the platform's disallow-intercept request) keeps the touch for as long as it asks, except for the long-press, which the user can always use to reach "Resize", "Reconfigure" and "Remove" (rule 8); that long-press is also offered as the custom accessibility action "Widget options".
32. **Lifecycle and sizing.** `startListening` runs in `onStart` and `stopListening` in `onStop` of the home activity (rule 22), and not while the settings activity is in front. Size is reported through `updateAppWidgetSize` as in rule 16. The host's own padding is not subtracted again by the app: the platform subtracts the host view's default padding itself, so the sizes passed are the view's full size.

## 3. States

| State | What shows | Way out |
|---|---|---|
| Home inline empty | Zero height; Favourites start at the column's top line | Add a widget to Home or accept a pin request |
| Widget page empty | `"No widgets yet"` with `"Add widget"` button | Tap `"Add widget"` |
| Binding permission denied | Snackbar `"Widget wasn't added"`; ID deleted | Try adding again and allow |
| Configuration pending / interrupted | Persisted pending-config row awaits result; abandoned rows swept on next cold start | Complete or cancel configure activity |
| Restored / unconfigured (`appWidgetId == null`) | `"Widget not set up"` card with `"Set up"` and `"Remove"` | Tap `"Set up"` to bind & configure, or `"Remove"` |
| Restored, provider not installed | `"App not installed"` placeholder card with `"Remove"` | Install the app (turns into `"Set up"`), or `"Remove"` |
| Provider uninstalled | `"Widget unavailable"` card with `"Replace"` and `"Remove"` | Tap `"Replace"` or `"Remove"` |
| Provider crashed | `"Widget couldn't load"` card with `"Reload"` and `"Remove"` | Tap `"Reload"` or `"Remove"` |
| Work profile paused | Dimmed `"Work apps paused"` overlay over the widget | Tap to turn work apps on |
| Not Home role | Pin-widget requests never arrive; existing hosted widgets continue working | Set as home screen for pin requests |

## 4. Settings

All settings live in **Settings > Widgets**.

| Setting | Control | Default |
|---|---|---|
| Widget page | Switch | On |
| Show widgets on Home | Switch | On |
| Manage widgets | Action (opens Widget editor listing all placed widgets, stacks and placeholders) | Not applicable |

## 5. Accessibility

- **TalkBack:** each widget container announces its widget label and profile (`"Weather, work"`), plus custom accessibility actions, each only where it applies: `"Widget options"` (the options sheet with `"Resize"`, `"Configure"` and the rest), `"Move up"` / `"Move down"`, `"Replace clock"`, `"Fill screen"`, `"Add another widget"`, `"Add to stack"` / `"Remove from stack"`, `"Next widget"` / `"Previous widget"` (in stacks), and `"Remove"`. In the stack editor every button names its widget (`"Move up, Weather"`), and the page line reads its position (`"Page 1 of 3"`). Placeholder cards announce their state and expose `"Set up"`, `"Reload"`, `"Replace"`, and `"Remove"` buttons in reading order.
- **Switch Access:** resizing uses the custom accessibility actions "Increase height" and "Decrease height" on the resize outline (`16 dp` per action, saved at once); reordering uses `"Move up"` / `"Move down"`; stack paging uses the focusable page dots. Zero drag-only or swipe-only widget operations exist (`PLAN.md` §4).
- **Large text (200 %):** picker rows, stack indicators, edit toolbars, and placeholder cards grow and wrap without clipping. Users can increase widget height by dragging an edge, or with the "Increase height" action, if provider `RemoteViews` wrap onto more lines.
- **Reduced motion:** stack paging, edit outlines, and resize adjustments snap or crossfade without spring bounce.
- **RTL:** picker, edit toolbars, and stack paging mirror for RTL. Home inline horizontal exclusion margin follows `Thumb side` so the Rail always stays clear.
- **Keyboard:** Tab/arrow keys navigate between widgets and controls; Shift+F10 or context-menu key opens the widget's edit menu.

## 6. Platform notes

Checked against `developer.android.com` for API 29–37 on 2026-12-12.

- **Host & manager:** `AppWidgetHost` (`startListening`, `stopListening`, `allocateAppWidgetId`, `deleteAppWidgetId`, `getAppWidgetIds`, `onProviderChanged`, `onAppWidgetRemoved`) and `AppWidgetManager` (`getInstalledProvidersForProfile`, `bindAppWidgetIdIfAllowed`, `ACTION_APPWIDGET_BIND`, `getAppWidgetInfo`). DastLauncher does not declare `BIND_APPWIDGET` (`signature|privileged` system-only). Confirmed.
- **Configuration & BAL (API 34+):** `AppWidgetHost.startAppWidgetConfigureActivityForResult` (API 21+) handles cross-profile launches safely. Apps targeting API 34+ must pass `ActivityOptions.setPendingIntentBackgroundActivityStartMode(MODE_BACKGROUND_ACTIVITY_START_ALLOWED)` so the system does not block launching the provider's configure activity. Confirmed.
- **Sizing & features (API 28–31+):** `AppWidgetProviderInfo.targetCellWidth`, `targetCellHeight`, `maxResizeWidth`, `maxResizeHeight`, `WIDGET_FEATURE_CONFIGURATION_OPTIONAL` (all API 31+), `WIDGET_FEATURE_RECONFIGURABLE` (API 28+), and `AppWidgetHostView.updateAppWidgetSize(Bundle, List<SizeF>)` / `AppWidgetManager.OPTION_APPWIDGET_SIZES` (API 31+, replacing the deprecated 4-int overload). Confirmed.
- **Generated previews (API 35+):** `AppWidgetProviderInfo.generatedPreviewCategories` and `AppWidgetManager.getWidgetPreview()` allow live `RemoteViews` previews in the picker. Confirmed.
- **Rounded corners (API 31+):** `@android:dimen/system_app_widget_background_radius` and `system_app_widget_inner_radius`, enforced with host outline clipping on `AppWidgetHostView`. Confirmed.
- **Pin requests:** `LauncherApps.ACTION_CONFIRM_PIN_APPWIDGET`, `getPinItemRequest`, `PinItemRequest.REQUEST_TYPE_APPWIDGET`, `getAppWidgetProviderInfo`, `accept(Bundle)` (API 26+). Requires `ROLE_HOME`. Confirmed.
- **Host view (API 21+, checked 2026-12-12):** "Build a widget host" says the system creates an `AppWidgetHostView` by default and that "the host can create its own subclass". The AOSP class extends `FrameLayout` and has no touch interception of its own and no corner clipping, so both are the host's job. In Compose, the guide on gestures says a parent can see and consume an event in the Initial pass before its child; whether an `AndroidView` still gets a touch a Compose parent consumed in that pass is not stated, which is why rule 30 does the hand-off inside the View hierarchy instead of relying on `pointerInput`. `RequestDisallowInterceptTouchEvent` is the Compose-side analogue of the View call. Confirmed except that last point.
- **Corner radius (API 31+):** `android.R.dimen.system_app_widget_background_radius` and `system_app_widget_inner_radius` are public (`R.dimen`, API 31); the Android 12 widgets page says the launcher crops the widget's background to the rounded corner and that the radius varies by device and launcher.
- **Force-stopped widgets (Android 15+):** Android 15 disables/greys out widgets whose provider package is force-stopped until the user reopens the app; DastLauncher lets the system render that disabled state without treating the widget as uninstalled. Confirmed.

## 7. Data

- **Room (`widget_placements`):** `uuid`, nullable `appWidgetId` (`Int?`), `providerPackage`, `providerClass`, `profileKind` (`personal` / `work`), `profileSerial`, `surface` (`home_inline` / `widget_page` / `row_popup`), optional `hostAppKey` (for Row popup widgets), `stackId`, `stackOrder`, `heightDp`, `savedLabel`, and `isPendingConfig` (`Boolean`).
- **Memory only:** `AppWidgetHostView` instances, picker preview bitmaps, and transient crash/update status per slot.
- **Settings (DataStore):** `"Widget page"` and `"Show widgets on Home"` switches.
- **Backup:** exports `widget_placements` with `providerPackage`, `providerClass`, `profileKind`, `surface`, `hostAppKey`, `stackId`, `stackOrder`, `heightDp`, `savedLabel`, `fullWidth`, and `sortOrder` (position within the surface; a file without the last two reads as not full width, in file order). Never exports `appWidgetId`, `profileSerial`, `isPendingConfig`, or Private Space data. On restore, work widgets map to the current work profile or are skipped if none exists (`settings-backup-onboarding.md` rule 57).

## 8. Acceptance criteria

1. Adding a widget without prior bind consent triggers `ACTION_APPWIDGET_BIND`; cancelling cleans up `allocateAppWidgetId` (`getAppWidgetIds()` shrinks back) and shows `"Widget wasn't added"`.
2. Adding a widget whose provider requires configuration launches configure via `startAppWidgetConfigureActivityForResult` (including on API 34–37 without BAL block); cancelling `RESULT_CANCELED` deletes the `appWidgetId` and adds no slot.
3. Adding a widget with `WIDGET_FEATURE_CONFIGURATION_OPTIONAL` on API 31+ places it immediately without forcing configuration, while `"Reconfigure"` remains available in its edit menu.
4. Process death simulation: start configuration, kill the DastLauncher process (`am kill`), return `RESULT_OK` from configure — the widget finishes binding and appears; repeat and return `RESULT_CANCELED` — no slot appears and the ID is deleted; force-stop without finishing — cold start sweeps the orphan ID.
5. Resizing updates `heightDp`, snapped to the 16 dp grid on release and clamped to `minResizeHeight` / `maxResizeHeight`, calls `updateAppWidgetSize` with `OPTION_APPWIDGET_SIZES` on API 31+, and survives configuration change and process restart.
6. A stack holds up to 6 widgets, maintains uniform height across pages without shifting Favourites below it, lets scrollable inner `RemoteViews` scroll vertically, and unstacks cleanly when reduced to 1 item.
7. On API 31+, a widget without its own rounded background is clipped cleanly to `system_app_widget_background_radius`.
8. Sending `ACTION_CONFIRM_PIN_APPWIDGET` while DastLauncher holds `ROLE_HOME` shows the confirmation sheet with preview; accepting binds and places the widget, declining cleans up the ID.
9. Uninstalling a placed widget's provider turns the slot into `"Widget unavailable"` (not a crash and not silently vanished); updating the provider retains the slot and refreshes the view.
10. Simulating a stale `appWidgetId` while the provider remains installed auto-rebinds silently when allowed, or shows `"Set up"` when consent/configuration is needed.
11. Injecting a throwing `RemoteViews` / view inflation failure shows `"Widget couldn't load"` with `"Reload"` and `"Remove"` without crashing Home.
12. Exporting a backup contains zero `appWidgetId` or `profileSerial` integers; importing it onto a fresh emulator creates `"Set up"` placeholders (or `"App not installed"` when absent), and tapping `"Set up"` binds and configures one widget at a time.
13. Pausing the work profile overlays work widgets with `"Work apps paused"` and blocks touches to them; Private Space exposes zero providers in the picker and accepts zero widgets.
14. Switch Access can add, page a stack, resize height via the "Increase height" / "Decrease height" actions, reorder on the Widget page, and remove a widget without dragging or swiping.
15. The host view subclass (rules 30–31): a vertical drag on a scrollable test widget scrolls the widget and not Home; a horizontal drag on a stack pages it; a long-press on a widget opens its edit menu even when the child consumes touches; a system back-gesture cancel reaches the child as a cancel. Tested with a fake child view in Robolectric and once on a device with a real collection widget.
16. `startListening` is not called while the settings activity is in front (rule 32), checked with a fake host.

## 9. Out of scope for 1.0

Free-form 2D widget grid; horizontal resizing; custom built-in launcher widgets (Notes, Weather, Calendar); forcing launcher theme colours onto third-party widgets; widget background opacity/blur overrides; widgets inside folders; Private Space widgets.

## 10. Open questions

1. **Home inline capacity.** *Recommended:* cap the Home inline slot at 1 widget or 1 stack (max 6 pages) so Favourites remain within lower-screen thumb reach; additional widgets live on the Widget page.
2. **Widget page entry gesture.** *Recommended:* swipe toward the non-thumb side on Home (plus Home menu `"Widgets"`), keeping swipe-up for Search, swipe-down for notifications, and the Rail side for the App list; confirm alignment with the gestures spec.

## Platform references

- [App widgets overview (Android Developers)](https://developer.android.com/develop/ui/views/appwidgets/overview)
- [Build an app widget host (Android Developers)](https://developer.android.com/develop/ui/views/appwidgets/host)
- [AppWidgetHost (Android Developers)](https://developer.android.com/reference/android/appwidget/AppWidgetHost)
- [AppWidgetManager (Android Developers)](https://developer.android.com/reference/android/appwidget/AppWidgetManager)
- [AppWidgetProviderInfo (Android Developers)](https://developer.android.com/reference/android/appwidget/AppWidgetProviderInfo)
- [AppWidgetHostView (Android Developers)](https://developer.android.com/reference/android/appwidget/AppWidgetHostView)
- [Restrictions on starting activities from the background (Android Developers)](https://developer.android.com/guide/components/activities/background-starts)
- [Support generated widget previews (Android Developers)](https://developer.android.com/develop/ui/views/appwidgets/generated-previews)
- [Provide rounded corners for widgets (Android Developers)](https://developer.android.com/develop/ui/views/appwidgets/styles#rounded-corners)
- [LauncherApps.PinItemRequest (Android Developers)](https://developer.android.com/reference/android/content/pm/LauncherApps.PinItemRequest)
- [Android 12 widget improvements (Android Developers)](https://developer.android.com/about/versions/12/features/widgets)
- [android.R.dimen (Android Developers)](https://developer.android.com/reference/android/R.dimen)
- [Understand gestures in Compose (Android Developers)](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures)
