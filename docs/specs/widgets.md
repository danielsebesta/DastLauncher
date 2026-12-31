# Widgets

Functional spec for milestone M6. It follows the template and vocabulary in [README.md](README.md). Sources: the plan sections 1–5, the notes on Grace, ARK, Niagara, Kvaesitso and Victoria in research/, [settings-backup-onboarding.md](settings-backup-onboarding.md), and official Android documentation (section 6 and Platform references).

## 1. Purpose

The user can host real Android app widgets on a list-first, one-handed launcher that has no 2D desktop grid. Widgets:

- live inline on Home, on a dedicated scrollable Widget page, stacked horizontally, or inside a Row popup;
- can be resized cleanly in height;
- use the system rounded corners on Android 12+;
- survive process death and backup restores, because DastLauncher saves the provider, not only the widget ID that is local to the device;
- keep a provider crash or removal isolated from the rest of the launcher.

## 2. Behavior

### 2.1 Where widgets live (no grid)

1. DastLauncher uses **one `AppWidgetHost`** instance (with one fixed host ID) across every surface. There is no 2D cell grid and no multi-page home desktop.
2. Widgets live in three places:
   - **Home inline slot** (optional, setting On by default):
     - On compact and medium windows, it is the first item of the home column: under the Glance header, and above the Media card (when present) and the Favorites.
     - **Post-1.0** (PLAN section 3): on expanded windows (`>= 840 dp`), it is inside the supporting pane instead. In 1.0, it stays in the home column at every width.
     - On compact and medium windows, it holds at most **one** widget or **one** widget stack, so Favorites always stay within thumb reach in the lower part of the screen.
     - It leaves a horizontal margin that keeps the Rail's touch strip clear (`niagara.md` §8).
   - **Widget page** (optional, setting On by default): a separate single-column list of widgets and widget stacks that scrolls vertically.
     - The user opens it by swiping toward the non-thumb side on Home, with the Home menu item `"Widgets"`, or with an accessibility action.
     - Post-1.0: on expanded windows (`>= 840 dp`), the supporting pane shows Glance and the Widget page list together, with no swipe needed. It stays completely on one side of any hinge (`PLAN.md` §4).
   - **Row popup** (at most **one** widget per app): added from the box in an empty Row popup or with the App sheet's `"Add widget"` action. The picker offers the widgets of every app, that app's own first (maintainer decision, 2026-12-31). The widget is shown in that app's Row popup (the popup that grows out of the row on a row swipe, [app-popup.md](app-popup.md) rule 55), above notifications and shortcuts. Its height is at most 30 % of the window height.
3. Every hosted widget fills the column width.
   - On Home inline, it has the same side margins as the rows and the player card, so it ends before the Rail with either thumb side. A stack does the same, page by page.
   - "Full width" in the widget's options removes both margins. It also moves the padding that Android puts inside every widget out past the edges, so the widget itself touches both sides of the screen. Only then may the widget reach under the Rail.
   - The switch is not shown for a widget that replaces the clock, because the header already gives it its whole width.
   - Height is set explicitly in dp, and the user can resize it.

### 2.2 Widget stacks

4. Widget stacks are supported in the **Home inline slot** and as items on the **Widget page**. A stack holds **2 to 6** widgets. Row popup widgets do not stack.
5. A stack is a horizontal pager (`HorizontalPager`).
   - The page that leaves shrinks to 92 % and fades, while the next page grows in. With reduced motion, pages only slide.
   - Under the stack, outside the height of the widgets, a 24 dp row shows one dot per page. The current page's dot is a pill that stretches from dot to dot as the page moves.
   - Tapping a dot opens its page. TalkBack also has "Next widget" and "Previous widget".
   - (Maintainer request, 2026-12-24. This replaces the arrow buttons that took 48 dp of the widgets' height.)
6. **Uniform height:** a stack's height is the height of its tallest member (or the stack height that the user set), limited to the viewport bounds. So paging between widgets never moves the Favorites or widgets below the stack.
7. **Touch arbitration:**
   - A horizontal drag inside a stack pages the stack. A drag that starts inside the Rail's touch strip is the exception: it belongs to the Rail.
   - A vertical drag inside a scrollable widget (`ListView` / `GridView` / collection widget) goes to the widget if the widget can scroll in that direction. Otherwise it scrolls the Widget page or triggers Home's vertical gestures.
8. **Stack management:** "Add to stack" (for a single widget) and "Edit stack" (for a stacked one) in the widget's options open the stack editor.
   - The editor is a sheet that lists the pages in their order, each with a picture, its name and its position.
   - A page's buttons move it up or down, or remove it from the stack.
   - Below the pages are the other widgets on Home. A tap adds one to the stack.
   - "Add a new widget" opens the picker and puts the chosen widget straight into the stack.
   - Nothing joins a stack by itself.
   - When only 1 item is left, the stack becomes a single widget again.

### 2.3 Adding, binding and configuration

9. **Widget picker:**
   - It opens from the Home menu item `"Add widget"`, from `"Add"` in the Widget page Edit mode, from Settings > Widgets > `"Manage widgets"`, or from `"Add widget"` in an App sheet (filtered to that app).
   - It lists the installed providers from `AppWidgetManager.getInstalledProvidersForProfile` for the personal profile and any active work or clone profile. Work providers have the work badge.
   - Providers are grouped by app. The user can search by app label or widget label.
9a. **Picker rail:** the picker's alphabet is Home's rail ([home-and-rail.md](home-and-rail.md) section 2.4), drawn on the sheet's surface (maintainer decision, 2026-12-24).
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
    - On Android 15+ (API 35+), if `providerInfo.generatedPreviewCategories` includes `WIDGET_CATEGORY_HOME_SCREEN`: the dynamic preview from `AppWidgetManager.getWidgetPreview()`.
    - Otherwise, on Android 12+ (API 31+): the provider's `previewLayout`, drawn the way the system launcher draws it.
    - Otherwise: `providerInfo.loadPreviewImage()`.

    The first two are real widgets. They are laid out at the size they would get and scaled down as a whole into a box 144 dp high. They take no touches, and TalkBack ignores them. A provider that has none of these previews, or whose preview layout fails, shows the app icon. Under the preview, every row shows the name and the widget dimensions (`targetCellWidth × targetCellHeight` or `minWidth × minHeight`).
11. **Binding per profile:**
    - Allocate a new ID via `appWidgetHost.allocateAppWidgetId()`.
    - Build initial size options (`2.4`) and attempt `appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, profile, provider, options)`.
    - If `true`: continue with configuration (rule 12).
    - If `false`: launch `AppWidgetManager.ACTION_APPWIDGET_BIND` with `EXTRA_APPWIDGET_ID`, `EXTRA_APPWIDGET_PROVIDER`, and `EXTRA_APPWIDGET_PROVIDER_PROFILE` (`UserHandle`). Note: consent is per profile (unless the user checks `"Always allow"` in the system dialog for that profile).
    - If the bind dialog returns `RESULT_CANCELED`: call `appWidgetHost.deleteAppWidgetId(appWidgetId)` immediately, add nothing, and show a snackbar `"Widget wasn't added"` (`settings-backup-onboarding.md` rule 19).
12. **Configuration activity through the host:**
    - Check `providerInfo.configure != null`.
    - If Android 12+ (API 31+) `WIDGET_FEATURE_CONFIGURATION_OPTIONAL` is set on `providerInfo.widgetFeatures`, skip mandatory configuration on add and place the widget immediately (it remains reconfigurable later).
    - Otherwise, launch the configuration activity **through the host** with `appWidgetHost.startAppWidgetConfigureActivityForResult(activity, appWidgetId, 0, requestCode, options)`. On Android 14+ (`targetSdk 37`), pass `ActivityOptions` with `MODE_BACKGROUND_ACTIVITY_START_ALLOWED`, so that background activity launch restrictions never block a configuration launch into another app or profile.
    - On `RESULT_OK`: commit the placement in Room and display the widget.
    - On `RESULT_CANCELED`: call `appWidgetHost.deleteAppWidgetId(appWidgetId)`, delete the pending record (rule 13), and place nothing.
13. **Process death during configuration:**
    - Before calling `startAppWidgetConfigureActivityForResult`, DastLauncher saves a **pending-config** row in Room with `appWidgetId`, the target surface or stack, `provider`, `profileKind`, and `heightDp`. It also stores `requestCode -> placementUuid` in `SavedStateHandle`.
    - Android may kill DastLauncher while the user is on the provider's configuration screen, and then recreate the activity when configuration finishes. In that case, DastLauncher matches the returned `requestCode` against the saved pending-config row. On `RESULT_OK`, it commits the row. On `RESULT_CANCELED`, it calls `deleteAppWidgetId(appWidgetId)` and removes the row.
    - The user may also leave configuration without an activity result (for example, by a force-stop or a device reboot during configuration). On a cold start, DastLauncher first confirms that no configuration result is pending. It then finds leftover pending-config rows and removes them with `deleteAppWidgetId(appWidgetId)`.
14. **Reconfiguration:** whenever `providerInfo.configure != null` and `WIDGET_FEATURE_RECONFIGURABLE` (API 28+) is set, the widget's edit menu shows `"Reconfigure"` and launches `startAppWidgetConfigureActivityForResult` for the existing `appWidgetId`.

### 2.4 Sizing, resize and rounded corners

15. **Initial height:**
    - It comes from `providerInfo.targetCellHeight` (API 31+, at 72 dp per cell) when that is not zero, otherwise from `providerInfo.minHeight` dp.
    - It is limited to the range from `minAllowedHeight` to `maxAllowedHeight`.
    - `minAllowedHeight` is `max(64 dp, providerInfo.minResizeHeight)`.
    - `maxAllowedHeight` is the smaller of `70 %` of the safe window height and `providerInfo.maxResizeHeight` (on API 31+, when > 0).
16. **Reporting size to providers:** call `AppWidgetHostView.updateAppWidgetSize(options, sizes)` on creation, on resize, and when the orientation or window size changes:
    - On API 31+, pass `List<SizeF>` (`OPTION_APPWIDGET_SIZES`) along with `OPTION_APPWIDGET_MIN_WIDTH`, `MAX_WIDTH`, `MIN_HEIGHT`, and `MAX_HEIGHT` matching the single-column width and assigned height in dp.
    - Below API 31, pass the `minWidth`, `minHeight`, `maxWidth`, `maxHeight` bounds.
17. **Resizing:**
    - Resizing starts when the user taps `"Resize"` in the widget's edit toolbar or enters Edit mode on the Widget page.
    - **Outline:** an outline with top and bottom drag handles is drawn around the widget. It lies over the widget and takes no space, so nothing on Home moves when resizing starts or ends. It fades in and out (maintainer request, 2026-12-24).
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
    - DastLauncher respects `providerInfo.resizeMode`. If `RESIZE_VERTICAL` is absent (`RESIZE_NONE` or `RESIZE_HORIZONTAL` only), resizing is disabled and `"Fixed height"` is shown. There is no horizontal resizing in 1.0, because DastLauncher uses a single-column layout.
    - The height is limited to the range from `effectiveMinHeight` to `effectiveMaxHeight`. `heightDp` is saved in Room when resizing is idle, or at once for an accessibility action.
18. **Rounded corners on API 31+:**
    - On Android 12 (API 31) and later, DastLauncher reads `@android:dimen/system_app_widget_background_radius`, limits it to the host's corner cap, and clips each `AppWidgetHostView` container to that corner radius with `clipToOutline = true` (`PLAN.md` §5). Providers that use `system_app_widget_background_radius` and `system_app_widget_inner_radius` line up naturally. Old rectangular widgets get clean rounded corners with no overlapping edges.

### 2.5 Pin-widget requests

19. When another app sends `LauncherApps.ACTION_CONFIRM_PIN_APPWIDGET` (requires DastLauncher to hold the Home role), DastLauncher reads `LauncherApps.getPinItemRequest(intent)`. If null or `requestType != PinItemRequest.REQUEST_TYPE_APPWIDGET`, it finishes immediately.
20. Shows a confirmation modal bottom sheet showing the provider's name, app icon/work badge, preview (`2.3` rule 10), and destination selector (`"Home"` or `"Widget page"`, defaulting to `"Widget page"` if the Home inline slot is already occupied or `"Widget page"` is enabled), with `"Add widget"` (filled) and `"Cancel"` (text).
21. On `"Add widget"`: allocates `appWidgetId`, calls `request.accept(Bundle().apply { putInt(EXTRA_APPWIDGET_ID, appWidgetId) })`, runs configuration if required (`2.3` rule 12), and persists the placement. If `accept()` returns `false` or the user taps `"Cancel"`, deletes `appWidgetId` and closes.

### 2.6 Recovery cases and lifecycle

22. `appWidgetHost.startListening()` runs in `onStart()` (whenever Home or the Widget page is active) and `appWidgetHost.stopListening()` runs in `onStop()`.
23. **Orphan ID sweep:** on startup, after the Room placements and the app index are loaded, compare `appWidgetHost.getAppWidgetIds()` with the IDs saved in Room (excluding active pending-config rows). Call `deleteAppWidgetId(id)` on every orphan ID.
24. **Provider uninstalled vs updating:**
    - When `AppWidgetManager.getAppWidgetInfo(id)` returns `null` (or `onAppWidgetRemoved` fires), check `App index` / `LauncherApps.Callback`. If the provider's package is in the middle of an update (`ACTION_PACKAGE_REPLACED` / `onProviderChanged`), show `"Updating widget…"` for a short time, and create the `AppWidgetHostView` again when the update finishes.
    - If the provider package is uninstalled, or no longer lists that `ComponentName` in `getInstalledProvidersForProfile`, keep the slot as a **"Widget unavailable"** card. The card shows the saved app or widget name, `"Replace"` (opens the picker) and `"Remove"`. If the app is later reinstalled with the same provider, the card changes to `"Set up"` (rule 27). Otherwise it stays until the user removes it, so a widget never disappears without notice.
25. **Stale ID** (for a saved `appWidgetId`, `getAppWidgetInfo(id) == null`, but the exact provider `ComponentName` IS installed in that profile):
    - Allocate a new `appWidgetId` and try `bindAppWidgetIdIfAllowed(newId, profile, provider, options)`.
    - If `true` and configuration is absent or optional: update the persisted `appWidgetId` in Room without telling the user, and render the widget.
    - If `false` or mandatory configuration is required: clear the stale `appWidgetId` (`null`) and render the `"Set up"` placeholder card (rule 27).
26. **Provider crash:**
    - `AppWidgetHost.createView()` and `AppWidgetHostView` updates/layouts run inside an error boundary (catching `RuntimeException`, `RemoteViews.ActionException`, `DeadObjectException`).
    - A widget that fails never crashes DastLauncher. The slot shows `"Widget couldn't load"` with `"Reload"` (re-creates the `AppWidgetHostView`) and `"Remove"` buttons.
27. **Restore / re-bind after backup import:**
    - Backups export `provider`, `profile` (`"personal"` or `"work"`), `surface`, `stackId`/`stackOrder`, and `heightDp` — **never** `appWidgetId` (`settings-backup-onboarding.md` rules 44–45, 60).
    - Imported placements start with `appWidgetId = null` and render as `"Set up"` placeholder cards showing the saved widget label, `"Set up"`, and `"Remove"`.
    - Tapping `"Set up"` runs the single-widget bind and configure flow (`2.3`) for that slot only, which avoids many system dialogs at once. If the provider app is not installed yet, the card reads `"App not installed"` with `"Remove"` (and changes to `"Set up"` when the app is installed).
    - Tapping `"Set up"` binds the saved provider in the saved profile (`2.3` rules 11–12). It does this silently when `bindAppWidgetIdIfAllowed` allows it, otherwise through the consent and configuration screens. The new widget takes the card's place, with the same position, page in its stack, height, full width setting, and clock or full-screen role. If the user cancels consent or configuration, the card stays exactly as it was. A stale ID found while the provider is installed is handled by rule 25 when the placements load, when Home starts and whenever the providers change.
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

TalkBack reads the label and status line as one stop and each button as its own stop. The texts are string resources of `feature/widgets`; the decision itself (`WidgetRecoveryDecision`) holds no text.

### 2.7 Work profile and Private Space

28. **Work profile (and clone profiles):** work widgets are listed in the picker with the system work badge, bound with the work profile's `UserHandle`, and configured via `startAppWidgetConfigureActivityForResult`. While the work profile is **paused** (`UserManager.isQuietModeEnabled`), work widgets stay in place under a dimmed `"Work apps paused"` overlay with a `"Turn on"` tap target; touches do not reach the widget underneath. When the profile is resumed, the views refresh automatically.
29. **Private Space (Android 15+):** Android does not allow home-screen widgets from Private Space apps, and DastLauncher stores nothing about Private Space. Private Space profiles are excluded from the widget picker, Home, the Widget page, Row popups, and pin requests.

### 2.8 The host view and touches

30. **Own host view.** Hosted widgets are created with `AppWidgetHost.createView` and shown as a DastLauncher subclass of `AppWidgetHostView`. The platform class is a plain `FrameLayout`. It does not intercept touches, so every child of the widget gets them first. The subclass is responsible for three things:
    - (a) It overrides touch interception, so that the gesture arbiter ([home-and-rail.md](home-and-rail.md) section 2.5) can claim a touch. This is used for the long-press that opens the widget's edit menu and for the horizontal drag that pages a stack. A vertical drag on a scrollable child stays with the widget (rule 7).
    - (b) It passes the arbiter's cancel on to the children.
    - (c) It clips itself to the system corner radius (rule 18).
31. **Touch hand-off.**
    - A touch that starts on a widget is undecided until it passes the touch slop or the long-press time, as on a row (home-and-rail rule 41). Until then, the widget's children get the touch.
    - When the arbiter claims the touch, the subclass takes it from the children, who receive a cancel.
    - A widget can ask its parent not to intercept (a child calls the platform's disallow-intercept request). It then keeps the touch for as long as it asks. The long-press is the exception: the user can always use it to reach "Resize", "Reconfigure" and "Remove" (rule 8).
    - That long-press is also offered as the custom accessibility action "Widget options".
32. **Lifecycle and sizing.** `startListening` runs in `onStart` and `stopListening` in `onStop` of the home activity (rule 22), and not while the settings activity is in front. Size is reported through `updateAppWidgetSize` as in rule 16. The app does not subtract the host's own padding again. The platform already subtracts the host view's default padding, so the app passes the view's full size.

## 3. States

| State | What shows | Way out |
|---|---|---|
| Home inline empty | Zero height; Favorites start at the column's top line | Add a widget to Home or accept a pin request |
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
- **Switch Access:** resizing uses the custom accessibility actions "Increase height" and "Decrease height" on the resize outline (`16 dp` per action, saved at once); reordering uses `"Move up"` / `"Move down"`; stack paging uses the focusable page dots. No widget operation needs a drag or a swipe (`PLAN.md` §4).
- **Large text (200 %):** picker rows, stack indicators, edit toolbars, and placeholder cards grow and wrap without clipping. Users can increase widget height by dragging an edge, or with the "Increase height" action, if the provider's `RemoteViews` wrap onto more lines.
- **Reduced motion:** stack paging, edit outlines, and resize adjustments snap or crossfade without spring bounce.
- **RTL:** picker, edit toolbars, and stack paging mirror for RTL. The horizontal margin of the Home inline slot follows `Thumb side`, so the Rail always stays clear.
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

- **Room (`widget_placements`):** `uuid`, nullable `appWidgetId` (`Int?`), `providerPackage`, `providerClass`, `profileKind` (`personal` / `work`), `profileSerial`, `surface` (`home_inline` / `widget_page` / `row_popup`), optional `hostAppKey` (for Row popup widgets), `stackId`, `stackOrder`, `heightDp`, `savedLabel`, and `isPendingConfig` (`Boolean`).
- **Memory only:** `AppWidgetHostView` instances, picker preview bitmaps, and transient crash/update status per slot.
- **Settings (DataStore):** `"Widget page"` and `"Show widgets on Home"` switches.
- **Backup:** exports `widget_placements` with `providerPackage`, `providerClass`, `profileKind`, `surface`, `hostAppKey`, `stackId`, `stackOrder`, `heightDp`, `savedLabel`, `fullWidth`, and `sortOrder` (position within the surface; a file without the last two reads as not full width, in file order). Never exports `appWidgetId`, `profileSerial`, `isPendingConfig`, or Private Space data. On restore, work widgets map to the current work profile or are skipped if none exists (`settings-backup-onboarding.md` rule 57).

## 8. Acceptance criteria

1. Adding a widget without prior bind consent triggers `ACTION_APPWIDGET_BIND`; canceling cleans up `allocateAppWidgetId` (`getAppWidgetIds()` shrinks back) and shows `"Widget wasn't added"`.
2. Adding a widget whose provider requires configuration launches configuration via `startAppWidgetConfigureActivityForResult` (including on API 34–37 without being blocked by the background activity launch (BAL) restrictions); canceling `RESULT_CANCELED` deletes the `appWidgetId` and adds no slot.
3. Adding a widget with `WIDGET_FEATURE_CONFIGURATION_OPTIONAL` on API 31+ places it immediately without forcing configuration, while `"Reconfigure"` remains available in its edit menu.
4. Process death simulation: start configuration, kill the DastLauncher process (`am kill`), return `RESULT_OK` from configure: the widget finishes binding and appears. Repeat and return `RESULT_CANCELED`: no slot appears and the ID is deleted. Force-stop without finishing: the cold start removes the orphan ID.
5. Resizing updates `heightDp`, snapped to the 16 dp grid on release and clamped to `minResizeHeight` / `maxResizeHeight`, calls `updateAppWidgetSize` with `OPTION_APPWIDGET_SIZES` on API 31+, and survives configuration change and process restart.
6. A stack holds up to 6 widgets, keeps the same height on all pages without moving the Favorites below it, lets scrollable inner `RemoteViews` scroll vertically, and becomes a single widget cleanly when reduced to 1 item.
7. On API 31+, a widget without its own rounded background is clipped cleanly to `system_app_widget_background_radius`.
8. Sending `ACTION_CONFIRM_PIN_APPWIDGET` while DastLauncher holds `ROLE_HOME` shows the confirmation sheet with preview; accepting binds and places the widget, declining cleans up the ID.
9. Uninstalling a placed widget's provider turns the slot into `"Widget unavailable"` (no crash, and it does not disappear without notice); updating the provider retains the slot and refreshes the view.
10. Simulating a stale `appWidgetId` while the provider remains installed rebinds automatically and silently when allowed, or shows `"Set up"` when consent/configuration is needed.
11. Injecting a throwing `RemoteViews` / view inflation failure shows `"Widget couldn't load"` with `"Reload"` and `"Remove"` without crashing Home.
12. Exporting a backup contains zero `appWidgetId` or `profileSerial` integers; importing it onto a fresh emulator creates `"Set up"` placeholders (or `"App not installed"` when absent), and tapping `"Set up"` binds and configures one widget at a time.
13. Pausing the work profile overlays work widgets with `"Work apps paused"` and blocks touches to them; Private Space exposes zero providers in the picker and accepts zero widgets.
14. Switch Access can add, page a stack, resize height via the "Increase height" / "Decrease height" actions, reorder on the Widget page, and remove a widget without dragging or swiping.
15. The host view subclass (rules 30–31): a vertical drag on a scrollable test widget scrolls the widget and not Home; a horizontal drag on a stack pages it; a long-press on a widget opens its edit menu even when the child consumes touches; a system back-gesture cancel reaches the child as a cancel. Tested with a fake child view in Robolectric and once on a device with a real collection widget.
16. `startListening` is not called while the settings activity is in front (rule 32), checked with a fake host.

## 9. Out of scope for 1.0

Free-form 2D widget grid; horizontal resizing; custom built-in launcher widgets (Notes, Weather, Calendar); forcing launcher theme colors onto third-party widgets; widget background opacity/blur overrides; widgets inside folders; Private Space widgets.

## 10. Open questions

1. **Home inline capacity.** *Recommended:* cap the Home inline slot at 1 widget or 1 stack (max 6 pages) so Favorites remain within lower-screen thumb reach; additional widgets live on the Widget page.
2. **Widget page entry gesture.** *Recommended:* swipe toward the non-thumb side on Home (plus Home menu `"Widgets"`), keeping swipe-up for Search, swipe-down for notifications, and the Rail side for the App list; confirm that this matches the gestures spec.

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
