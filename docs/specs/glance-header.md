# Glance header

Functional spec for milestone M5. It follows the template and vocabulary in [README.md](README.md). Sources: the plan sections 1–5, the notes on Kvaesitso, Olauncher, Grace, Victoria and Pixel Launcher in research/, and official Android documentation (section 6 and Platform references).

## 1. Purpose

At the top of Home, the Glance header gives the time, the date, and one adaptive contextual slot showing the next calendar event, upcoming alarm, or battery state — plus an active countdown timer when one is running and optional local weather shared by an installed weather app. Tapping the time, date, or slot opens the right app straight away, without cluttering Home or touching the network.

## 2. Behaviour

### 2.1 Layout and typography

1. **Placement:** on compact and medium windows (`< 840 dp`), the Glance header sits at the top of Home in the header zone, above the home column ([home-and-rail.md](home-and-rail.md) rule 3), sitting directly above the first favourite and left-aligned with the rows ([home-and-rail.md](home-and-rail.md) rules 3 and 6), whichever the thumb side. On expanded windows (`>= 840 dp`), it sits at the top of the supporting pane opposite Favourites and the Rail (`PLAN.md` §4).
2. **Typography and contrast:** the clock uses Material 3's emphasised display/headline typography roles, which are reserved exclusively for the Glance header (`PLAN.md` §4). Text and icons use `onWallpaper` and `onWallpaperVariant`, backed by an adaptive contrast scrim whenever wallpaper luminance contrast falls below 4.5:1 (or a fixed scrim when the wallpaper reports no colour hints).
3. **Three lines at rest:**
   - **Line 1 (Clock):** current local time in the device's 12-hour or 24-hour format (`DateFormat.is24HourFormat`), without seconds. Updates immediately on `ACTION_TIME_TICK`, `ACTION_TIME_CHANGED`, and `ACTION_TIMEZONE_CHANGED`.
   - **Clock styles:** the time can be drawn in the typographic styles or as a **dot matrix** — a grid of lit dots whose glyphs are written in code, with no font or asset. The dots use the same monochrome ink as the text clock styles, with no background, outline or glow: no container, card, wash or unlit grid, only solid dots straight on the wallpaper. Brightness adjusts dot opacity and dot size is adjustable. It can optionally show seconds in smaller dots after the minutes and the numeric date in dots under the time in place of the text date. The date in dots is an item of its own, so a tap on it opens the date target, not the clock. A minute change springs the dots that differ on the expressive effects spring, never linearly; reduced motion swaps at once. The dots are drawn in the draw phase: without seconds nothing updates between minutes, and with them only the face redraws, never the header around it. At a 200 % font or on a narrow display the cells shrink to the width given instead of clipping. TalkBack reads the time, and the date as its own stop, in words, whatever the dots show.
   - **Line 2 (Date, optional weather, Search button):** formatted date in the user's locale (short weekday, day, month, e.g. `"Sat 12 Dec"` / `"so 12. 12."`), followed by an inline weather summary (condition icon and `"8 °C"`) when weather sharing is active and fresh, and the Search icon button (`>= 48 dp` target) at the trailing edge of the header.
   - **Line 3 (Adaptive slot):** shows at most **one** contextual item at a time (2.3), or collapses to zero height when nothing qualifies.
   - **One item, one geometry:** the date, battery, steps, Do Not Disturb moon, slot, Bluetooth device and Bluetooth access are all drawn by the same `GlanceItem`: an optional icon of one size (`Sizes.GlanceIcon`, 20 dp, growing with the font), a 4 dp gap, then the text; the icon is centred on the first line of the text, also when the text wraps. Items on one line are 16 dp apart and lines are 12 dp apart, always from the same item padding, so no item brings its own. The visible item stays compact; its touch area reaches 48 dp. The battery icon fills in eight steps with the charge. The moon stands on the date line, so the slot and the Bluetooth device always start at the same edge and have the full width. A text has at most two lines; a long event or device name is shortened, while the time or the percentage after it stays whole and never leaves its dot behind. A line that does not fit wraps a whole item, never an icon away from its text.

### 2.2 Tap targets and quick settings

Every item opens exactly one target of its own and vibrates lightly when it does. A failed start (`ActivityNotFoundException`, `SecurityException`) moves on to the next target in the list.

4. **Clock tap:** launches the target chosen in `"Clock tap opens"` (default: system Clock app via `AlarmClock.ACTION_SHOW_ALARMS`, then `AlarmClock.ACTION_SHOW_TIMERS`).
5. **Date tap:** launches the target chosen in `"Date tap opens"` (default: today in the Calendar app via `CalendarContract.CONTENT_URI/time/<now>`, then any Calendar app via `Intent.makeMainSelectorActivity(ACTION_MAIN, CATEGORY_APP_CALENDAR)`).
6. **Weather tap** (on the weather chip beside the date): opens the weather provider that was chosen or that sent the update; when the update does not say who sent it (the Gadgetbridge intent carries no sender), it opens the system's weather app (Android 13 and later), and without one Breezy Weather or QuickWeather if installed.
7. **Adaptive slot tap:** opens the item currently shown:
   - **Next calendar event:** opens that occurrence in the Calendar app (`ACTION_VIEW` on `CalendarContract.Events.CONTENT_URI` with `EXTRA_EVENT_BEGIN_TIME` and `EXTRA_EVENT_END_TIME`), then its day, then any Calendar app.
   - **Next alarm:** launches `AlarmClockInfo.showIntent` if non-null, sent with the visible-sender background activity start mode (Android 14+), otherwise `AlarmClock.ACTION_SHOW_ALARMS`.
   - **Battery/charging**, in the slot or as the percentage after the date: opens `Intent.ACTION_POWER_USAGE_SUMMARY` (Settings > Battery), then `Settings.ACTION_BATTERY_SAVER_SETTINGS`, then Settings.
   - **Do Not Disturb moon** (its own item, after the date): opens `android.settings.ZEN_MODE_SETTINGS`, then sound settings, then Settings.
8. **Timer tap** (when a running timer replaces the date, rule 12): fires the timer notification's `contentIntent` (fallback: `AlarmClock.ACTION_SHOW_TIMERS`).
9. **Search button:** opens Search (`search.md`). It cannot be disabled if no home gesture is bound to `"Open search"` (`settings-backup-onboarding.md` rule 36).
10. **Unavailable target:** every tap tries its targets in order and stops at the first one that starts. A rebound app that is gone falls back to the default target of that line; the user's choice stays saved, so reinstalling the app brings it back. If nothing resolves, Home stays open and nothing happens.
11. **Long-press:** long-pressing empty header text (clock, date, or adaptive slot) opens a compact Glance quick-settings modal bottom sheet with switches for Next event, Alarm, Battery, Weather, and a `"More options"` row jumping to Settings > Home > Glance header. The sheet also has `"Move clock & favourites"` ([home-and-rail.md](home-and-rail.md) rule 3).

### 2.3 How the header adapts

12. **Running timer replaces the date:**
    - Android provides **no public SDK API** to query running timers directly from the Clock app (`AlarmClock` only provides launch intents, and `AlarmManager.getNextAlarmClock()` returns alarms only).
    - When Notification Access is already enabled (`notifications-and-media.md`) and `"Show running timer"` is On, DastLauncher detects active countdown notifications carrying `Notification.EXTRA_SHOW_CHRONOMETER = true` and `Notification.EXTRA_CHRONOMETER_COUNT_DOWN = true` (or Android 16+ `ProgressStyle` timer notifications) whose target timestamp `Notification.when` is in the future (or actively ringing).
    - While such a timer runs, it **replaces the Date text** on Line 2 with a timer icon and live countdown (`"04:12"`, or `"1:04:12"`, switching to `"Time's up"` while ringing until dismissed), freeing Line 3 so an upcoming meeting or alarm remains visible. When the timer stops or is dismissed, Line 2 transitions back to the date.
    - DastLauncher never prompts for Notification Access from the Glance header just for timers; if Notification Access is off, timers are silently omitted.
13. **Calendar line (Line 3):** while `"Next event"` is On, the calendar has a line of its own that no alarm or battery state hides. It shows the first of:
    1. **Imminent or ongoing timed event** (starting within 30 minutes, or currently in progress until its `end` time): title and relative/clock time (`"in 12m"` or `"14:00–15:00"`).
    2. **Next timed event within 24 hours**: title and start time (`"Dentist · 16:30"`).
    3. **All-day event today**: title alone.
13a. **Adaptive slot priority (Line 4):** evaluates enabled items in fixed priority order and displays the highest-priority item that currently qualifies:
    1. **Next alarm within 12 hours** (`AlarmManager.getNextAlarmClock()`): shows alarm icon and trigger time (`"Alarm 07:00"`). Alarms further than 12 hours ahead are omitted so daily alarms do not permanently occupy the slot.
    2. **Battery / charging status** (when Battery is On and mode is Smart): shows when charging or full on power (`"Charging · 68%"`), when battery is `<= 20%` (`"Low battery · 15%"`), or when Battery Saver is active (`"Battery saver · 34%"`). When mode is `"Always"`, it shows whenever no higher-priority item is active.
14. **Motion:** transitions on Line 2 (date <-> running timer) and Line 3 (empty <-> item, or switching between items) use Compose `AnimatedContent` driven by `MaterialTheme.motionScheme` (`MotionScheme.expressive()`), one of the five expressive motion moments reserved in `PLAN.md` §4. Spatial bounds settle with the expressive spring; text opacity crossfades using the effects spec without overshoot.

### 2.4 Calendar source

15. Requires `READ_CALENDAR`. When `"Next event"` is turned On without the permission, DastLauncher shows the explanation bottom sheet (`settings-backup-onboarding.md` rule 15) and requests `READ_CALENDAR`.
16. Queries `CalendarContract.Instances` from the personal profile only (`search.md` rule 61), covering `[now, now + 24 hours]`, filtered to calendars marked `VISIBLE = 1` (or user-selected calendars when custom selection is active) and excluding declined/cancelled occurrences (`STATUS_CANCELED`, `SELF_ATTENDEE_STATUS == ATTENDEE_STATUS_DECLINED`).
17. Refreshes on Home start/resume, via a `ContentObserver` on `CalendarContract.Events.CONTENT_URI` while Home is resumed, and at event start/end boundaries scheduled in memory while Home is visible.

### 2.5 Weather integration (optional, no network)

18. DastLauncher declares no `INTERNET` and no location permission (the ban stays, decided 2026-12-12). Weather is **Off by default** and comes only from an installed weather app that implements the local broadcast contract in [weather-provider.md](../weather-provider.md). DastLauncher never fetches weather itself and draws no forecast of its own: tapping the weather opens the weather app (rule 6).
19. The exported receiver listens for `dev.sebesta.dastlauncher.action.WEATHER_UPDATE` without a sender permission, so any installed provider can reach it. Package visibility uses the existing launcher intent query; there is no per-app weather `<queries>` list because any installed app may send the broadcast.
20. When turned On in settings, the user may pick one trusted provider app (or leave it as any app). Enabling needs no extra permission. Android cannot authenticate a broadcast sender, so the optional shared token is the real gate and the package name is a routing label.
21. Weather reads: current temperature (formatted in the chosen unit), condition icon mapped to a local Material vector icon, and `updatedAt` timestamp. A short place label may be shown. Location coordinates are never stored on disk.
22. Data older than 3 hours is treated as stale: it is omitted from Line 2 on Home (so Home never displays misleading old weather) and marked `"Weather data outdated — open app to refresh"` in Glance settings.

### 2.6 Bluetooth device line (queue item 24)

- **Off by default.** The home menu sheet carries a "Bluetooth device" switch; turning it on asks for
  `BLUETOOTH_CONNECT` on Android 12+ (below that the normal `BLUETOOTH` permission, capped at API 30,
  needs no prompt). No scanning, no location, no `INTERNET`: only already-connected devices are named.
  The same sheet opens from Settings > Clock and header.
- **Access.** The setup guide asks once and turns the switch on when access is granted. Later, while the switch is on and access is missing, line 4 reads "Allow
  Bluetooth access" and a tap asks for it. After a denial that Android no longer asks about, the tap and
  the sheet's access row open the app info instead.
- **Live state.** The sheet lists every connected device with its percent or "Does not report its battery". A status row
  appears only when something is needed: access is missing or blocked, or Bluetooth is off.
- **Line 4** under the adaptive slot shows one connected device: its icon, its name (the user's alias
  when set, otherwise the advertised name shortened), and the battery percent only when known. It
  collapses when the switch is off, nothing is connected, or the pinned device is not connected.
  Tapping it opens Bluetooth settings (`Settings.ACTION_BLUETOOTH_SETTINGS`, then Settings). The menu's
  "Choose device" row, or the line's "Choose Bluetooth device" TalkBack action, opens the picker sheet;
  long-press opens the home menu.
- **Source:** no polling. On resume the connected devices are read once: bonded devices the system
  reports as connected, the devices of the headset, A2DP, hearing-aid and LE Audio profiles (each
  profile proxy is closed as soon as it answers), and GATT. After that, broadcasts keep them current:
  the ACL, A2DP and headset connection changes, the adapter state, and the battery broadcast
  (`android.bluetooth.device.action.BATTERY_LEVEL_CHANGED`, level extra
  `android.bluetooth.device.extra.BATTERY_LEVEL`). The receiver is exported, because the Bluetooth
  service does not run under the system UID and Android 13+ would drop its broadcasts otherwise; all
  of these actions are protected, so only the system can send them. It is armed only while the switch
  is on and Home or Settings is visible.
- **Battery:** the last broadcast percent, or on a reading `BluetoothDevice.getBatteryLevel()`. That
  method and `isConnected()` are not in the public SDK; they are called by reflection in one place and
  a missing or refused method counts as "unknown". A level of -1 means unknown and is never 0 %.
  A band that tells its battery only to Gadgetbridge gets it from there: with notification access, the percent is read
  from Gadgetbridge's ongoing connection notification and matched to the connected device by name, or to the only
  connected watch without a battery. It stays in memory, and what the device reports itself comes first.
  A band that Android does not list at all, because Gadgetbridge talks to it over GATT, stands as a device of its own on
  Home and in the picker, with its own name and icon like any other. Gadgetbridge drops the percent on disconnect, so a
  percent means the band is connected. Its key in the store is a hash of the name, never the name.
- **Icon:** automatic or chosen by hand; a chosen icon always wins. Automatic reads the name first, the user's own
  name before the advertised one, because many cars and watches report themselves as a headset: buds, earbuds and
  AirPods are earbuds; headphones in the languages of the app are headphones; watch and band are a watch; car, auto,
  a car make or its media unit is a car, and so is a radio that does not report itself as a speaker; a few names mark speakers, keyboards, mice and gamepads. Short words
  count only as whole words ("Audio" is not Audi), accents do not matter. A name that says nothing leaves the
  Bluetooth device class to decide, and a phone, computer, keyboard, mouse or gamepad keeps the icon of its class.
- **Name and icon:** the pencil beside a device in the picker opens the editor. It does not choose the device. The name
  has up to 40 characters and a clear button inside the field. The icons are Automatic, earbuds, headphones, watch,
  speaker, car, gamepad and Bluetooth; an icon outside this list that was chosen before stays in the list for its
  device. A stored smartwatch reads as a watch and a stored headset as headphones. Cancel and Save sit at the end of
  the sheet; Cancel and Back leave the device as it was.
- **Choice:** automatic (the first connected device that reports its battery, else the first in a stable order) or one pinned device; a pinned
  device that disconnects hides the line instead of silently swapping in another device.
- **Privacy:** the advertised name and the device address are personal data. They live in memory and,
  for the alias/icon keys, in an on-device store that backup never reads; a backup may carry alias and
  icon only, never the address or advertised name, so they are not exported today (without the address
  they could not be reattached on another phone). Nothing Bluetooth is logged.
- **Accessibility:** the line is one TalkBack stop ("Headphones connected, battery 80 percent"),
  wraps to two lines at 200 % font, and appears/disappears on the expressive spring; reduced motion
  snaps. The picker chips wrap at large font scales.

### 2.7 Steps

- **Off by default.** The home menu and Settings > Clock and header carry a "Steps" switch with the line "Today's steps from Health
  Connect". It is offered only where Health Connect is part of the system (Android 14 and newer); elsewhere the switch,
  its search result and the item do not exist.
- **Place.** The number follows the date on the same line, behind the Material Symbols "steps" shoe: "Tue, Dec 22" and "6,240 steps". When the
  line is too narrow it wraps under the date.
- **Access.** Turning the switch on asks for `android.permission.health.READ_STEPS`, the only health permission the app
  declares. After a denial the switch stays off and Home shows nothing. When Android no longer asks, the switch opens the
  app's page in Health Connect; access granted there shows the steps on the next return to Home. Access taken back there
  hides them. The privacy page that Android requires (`VIEW_PERMISSION_USAGE` with `HEALTH_PERMISSIONS`) says what is
  read and that it never leaves the phone.
- **Source.** The total of today, from local midnight until now, is read with `HealthConnectManager.aggregate` through the
  platform API, so no library is added. Health Connect counts steps of the phone itself once an app may read them (since
  SDK extension 20) and adds those of a watch or a fitness app without counting them twice.
- **When it is read.** On resume and once a minute with the clock while Home or Settings is visible; never in the
  background. A failed read keeps the last number of the same day; at midnight the old number disappears at once.
- **Tap** opens the app today's steps come from: Health Connect names the apps behind the total, and among those that can
  be opened the one with the most steps today wins; the apps are compared once an hour and again when they change. Steps counted by the phone itself have no app, so the tap opens Health
  Connect, then the system settings. The name of the app stays in memory with the number. A long-press opens the home menu.
- **Privacy.** The number is health data. It lives in memory only and is never stored, logged or exported; the state that
  holds it does not print it. Only the switch is stored, and it is not part of a backup, because the new phone has to be
  asked again.

### 2.8 Inline permission handling (not a top banner)

23. **Fresh install:** Next event defaults to **Off** (this spec owns the default, overriding the draft table in `settings-backup-onboarding.md` §4 so a fresh install never shows a permission prompt on Home); allowing the calendar in the setup guide turns it on. Alarm and Battery default to **On** and need no runtime permission.
24. **Missing calendar permission when Next event is On** (for example, after revoking `READ_CALENDAR` in system settings or importing a backup with Next event On):
    - Home never shows a full-width top banner above the clock.
    - Instead, Line 3 renders an **inline outlined card** (matching `PLAN.md` §4) reading `"Calendar access needed for next event"` with two text buttons: `"Allow"` (opens the explanation sheet -> system permission dialog, or App info if permanently denied) and `"Turn off"` (sets Next event intent to Off and collapses the card at once).

## 3. States

| State | What shows | Way out |
|---|---|---|
| Normal idle (nothing in adaptive slot) | Clock + Date (and inline weather if enabled and fresh) + Search button; Line 3 collapsed | Normal state |
| Running timer active | Timer replaces Date on Line 2; Line 3 continues showing highest-priority slot item | Timer finishes and is dismissed, or stops |
| Calendar permission missing (Next event On) | Inline outlined card in Line 3 with `"Allow"` and `"Turn off"` | Grant `READ_CALENDAR` or tap `"Turn off"` |
| Weather enabled, no update received | Line 2 shows Date without weather; Settings row states that it is waiting for an update | Send an update from the weather app or turn Weather off |
| Weather enabled, data missing or stale (> 3 h) | Line 2 omits weather; Settings notes `"Weather data outdated"` | Open weather app to refresh |
| Tap target app uninstalled | The tap opens the line's default target; the choice stays saved | Reinstall the app or pick another in Settings > Clock and header |
| Contrast below 4.5:1 on bright wallpaper | Adaptive translucent scrim behind header text | Automatic |

## 4. Settings

All settings live in **Settings > Clock and header** (with quick toggles in the long-press Glance sheet). Changes take effect immediately.

| Setting | Control | Default |
|---|---|---|
| Next event | Switch (`READ_CALENDAR` intent) | Off |
| Calendars included | List picker: Follow system visible / Choose calendars | Follow system visible |
| Next alarm | Switch | On |
| Battery status | Connected button group: Smart (charging / low / saver), Always, Off | Smart |
| Show running timer | Switch (active when notification access is on) | On |
| Weather from an installed app | Switch + app picker + optional token + temperature unit | Off |
| Clock style | Style grid in the long-press sheet; list picker in Settings | Default |
| Dot-matrix brightness and dot size | Sliders in the clock-style sheet, shown for that style; the clock follows them while the thumb moves | 100 % / 75 % |
| Dot-matrix seconds and date | Switches in the clock-style sheet, shown for that style | Off / Off |
| Clock tap opens | App picker | System Clock (alarms) |
| Date tap opens | App picker | Default Calendar app |

## 5. Accessibility

- **TalkBack:** Clock, Date (or running timer), Weather chip, Adaptive slot, and Search button are separate focus stops in top-to-bottom, start-to-end reading order. When a running timer replaces the Date, its `liveRegion` announces only state changes (`"Timer started"`, `"Timer finished"`), never every second tick; focusing it reads the current remaining time. Each element announces its tap action (`"Double tap to open Clock"`).
- **Switch Access:** Clock, Date, Adaptive slot, the lone Do Not Disturb moon, the Bluetooth line, Search button, and the inline permission card's `"Allow"` and `"Turn off"` buttons are standard focusable stops (`>= 48 dp` touch target height). Glance settings are reachable via Settings > Home without long-pressing.
- **Large text (200 %):** Clock scales up within a single-line cap (`maxLines = 1`, stepping down display size if needed so digits never wrap across lines). Date, weather, and Adaptive slot wrap cleanly up to 2 lines and push the column's top line down rather than clipping or overlapping.
- **Reduced motion:** when animations are disabled in system settings, `MotionScheme.expressive()` transitions become an instant swap with zero spring motion.
- **RTL:** header alignment mirrors (unless overridden by `Thumb side` rules on compact Home), icons and text mirror, and numeric clock/timer strings (`14:30`, `04:12`) keep LTR digit order.

## 6. Platform notes

Checked against `developer.android.com` for API 29–37 on 2026-12-12.

- **Clock and date:** `Intent.ACTION_TIME_TICK`, `ACTION_TIME_CHANGED`, `ACTION_TIMEZONE_CHANGED`, `ACTION_DATE_CHANGED`, and `android.text.format.DateFormat.is24HourFormat(context)`. Confirmed.
- **Calendar:** `CalendarContract.Instances.query()` (`READ_CALENDAR`, runtime dangerous permission), `CalendarContract.Calendars.VISIBLE`, `CalendarContract.Events.CONTENT_URI` (`ACTION_VIEW` with `EXTRA_EVENT_BEGIN_TIME` / `EXTRA_EVENT_END_TIME`). Confirmed.
- **Next alarm:** `AlarmManager.getNextAlarmClock()` and `AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED` (API 21+). Returns `AlarmClockInfo` (`triggerTime`, `showIntent`), requiring no permission. Confirmed. Platform quirk: third-party apps (for example reminder or automation apps) that call `AlarmManager.setAlarmClock()` also appear here.
- **Battery:** `Intent.ACTION_BATTERY_CHANGED` sticky broadcast (`BatteryManager.EXTRA_LEVEL`, `EXTRA_SCALE`, `EXTRA_STATUS`, `EXTRA_PLUGGED`), `PowerManager.isPowerSaveMode()`, and `PowerManager.ACTION_POWER_SAVE_MODE_CHANGED` (API 21+). Confirmed.
- **Timers:** no public Android SDK API exposes running timers from the Clock app (`AlarmClock.ACTION_SHOW_TIMERS` only opens a UI). Countdown timers are therefore observable only via `NotificationListenerService` inspecting `Notification.EXTRA_SHOW_CHRONOMETER` and `Notification.EXTRA_CHRONOMETER_COUNT_DOWN` (API 24+), plus `Notification.when`. Confirmed.
- **Weather:** Android has no public system weather API. Local data sharing uses the exported `WEATHER_UPDATE` broadcast and the JSON payload in [weather-provider.md](../weather-provider.md). The receiver is exported without a sender permission so any provider app can reach it; payloads are untrusted and display-only.
- **Expressive motion:** `MaterialTheme.motionScheme` (`MotionScheme.expressive()`) in Compose Material 3 1.5.0. Confirmed.

## 7. Data

- **Memory only:** next 24 hours of calendar instances, current `AlarmClockInfo`, current battery state, and active timer notification state.
- **Settings (DataStore):** all section 4 values, including the `"Next event"` intent flag so revoked permissions remember user intent. The latest weather snapshot, optional place label, and shared weather token live in a no-backup store with zero location coordinates.
- **Room:** nothing stored.
- **Backup:** section 4 settings are exported (tap target apps stored by package/activity, weather provider by package, and the temperature unit). The weather token and cached snapshot are never exported. Custom calendar ID lists are device-specific and reset to `"Follow system visible"` on restore to another device.

## 8. Acceptance criteria

1. Fresh install on API 29 and API 37 shows Clock, Date, Search button, and (if charging or <= 20% or alarm <= 12h) the Adaptive slot, with zero runtime permission dialogs and zero inline permission cards.
2. Turning system time forward or changing 12h/24h format updates the Clock within 1 second of `ACTION_TIME_TICK` / `ACTION_TIME_CHANGED`.
3. Rebinding `"Clock tap opens"` and `"Date tap opens"` to custom apps launches those apps when tapped; uninstalling a bound app makes the tap open the line's default target.
4. Turning `"Next event"` On prompts the explanation sheet then `READ_CALENDAR`; granting displays the next calendar event on its own line above an alarm due in 6 hours.
5. Revoking `READ_CALENDAR` in system settings while `"Next event"` is On renders the inline outlined card in Line 3 (not a full-width top banner above the Clock) with `"Allow"` and `"Turn off"`; tapping `"Turn off"` removes the card immediately.
6. With Notification Access active, starting a 5-minute countdown timer in the Clock app replaces Line 2's Date with the live countdown while Line 3 keeps showing the next event or alarm; cancelling the timer restores the Date.
7. An alarm scheduled 18 hours away does not show in Line 3; an alarm scheduled 4 hours away shows `"Alarm <time>"`.
8. Plugging in the charger shows `"Charging · <n>%"` in Line 3 (when no alarm outranks it); unplugging above 20% collapses Line 3 cleanly.
9. With Weather Off (default), incoming weather broadcasts are dropped; with Weather On and a fake weather provider returning data > 3 hours old, Home omits the stale weather and Glance settings reports it outdated.
10. Screenshot tests pass at 200% font scale, RTL, light/dark wallpaper contrast scrim (< 4.5:1 test wallpaper), and expanded width (`>= 840 dp`) with the Glance header in the supporting pane.
11. TalkBack navigates Clock, Date/Timer, Adaptive slot, and Search button in order, and does not announce per-second timer ticks.
12. With system animations disabled, Line 2 and Line 3 transitions complete with zero motion overshoot.

## 9. Out of scope for 1.0

Network weather fetching or location permissions; multi-day weather forecast sheet; in-launcher full agenda/calendar screen; stopwatch display; customisable clock fonts/faces inside a clock designer; work-profile calendar events in Glance; Smartspacer integration.

## 10. Open questions

1. **Next event default (Off vs On).** `settings-backup-onboarding.md` §4 drafted `"Next event: On"`, whereas its rules 6 and 19 require no permission prompts until the user enables a permissioned feature. *Recommended:* default **Off** here (this spec owns the default), so first run never shows a calendar permission card until requested.
2. **Weather data-sharing contract.** Settled: weather apps push the JSON broadcast in [weather-provider.md](../weather-provider.md). DastLauncher never pulls a provider `ContentProvider` and never uses the network.
3. **Non-clock apps using `setAlarmClock()`.** Some reminder or automation apps use `setAlarmClock()` and show up in `AlarmManager.getNextAlarmClock()`. *Recommended:* show `getNextAlarmClock()` verbatim in 1.0 and add an optional package filter only if testing shows real clutter.

## Platform references

- [Calendar Provider overview (Android Developers)](https://developer.android.com/guide/topics/providers/calendar-provider)
- [AlarmManager (Android Developers)](https://developer.android.com/reference/android/app/AlarmManager)
- [AlarmClock (Android Developers)](https://developer.android.com/reference/android/provider/AlarmClock)
- [Monitor the battery level and charging state (Android Developers)](https://developer.android.com/training/monitoring-device-state/battery-monitoring)
- [Notification (Android Developers — EXTRA_CHRONOMETER_COUNT_DOWN)](https://developer.android.com/reference/android/app/Notification#EXTRA_CHRONOMETER_COUNT_DOWN)
- [Material 3 MotionScheme (Android Developers)](https://developer.android.com/reference/kotlin/androidx/compose/material3/MotionScheme)
