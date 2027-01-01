# Keyboard, gamepad and assistive input

Status: rules 1 to 11 are built, except where a rule says planned. Rules 12 to 14 are targets that are not fully met
yet. Every gesture already has a non-gesture alternative (AGENTS.md). This spec adds the input methods other than touch.

## Rules

1. **Focus indicator.** A control focused by keyboard, D-pad or gamepad shows a two-tone ring:
   - 3 dp wide, 2 dp away from the control, with a 1 dp halo in the opposite tone on both sides, so it keeps 3:1 on any
     surface or wallpaper.
   - It is drawn only while the window is in keyboard input mode, never for touch.
   - Controls that take the theme's indication get it from `ProvideFocusRingIndication`, wallpaper rows from
     `wallpaperRowContainer`, and the rail, the Dast Button and Material 3 buttons from `Modifier.focusRing`.
     (`core/designsystem/.../focus`)
2. **One key map.** `LauncherKeyMap` is the only place that names a key or a gamepad button (table below). Compose
   handles focus movement (Tab, Shift+Tab, arrows, D-pad) and activation (Enter, Space, D-pad center).
3. **Keys that nothing handled.** Compose delivers a key only to the focus owner and its ancestors. So with nothing
   focused, a surface cannot see Start or Page Down. The activity forwards every launcher key that no focused element
   handled to `LauncherKeyHost`. Handlers form a stack, and the newest answers first. Home answers while no sheet, popup
   or prompt covers it.
4. **Gamepad.**
   - A is the D-pad center key (Compose does not click on A).
   - The left stick and the hat are D-pad presses with a dead zone of 0.6 and a repeat after 400 ms, then every 120 ms
     (`StickDirectionKeys`).
   - B and Escape are Back.
   - Escape never closes home at rest; in settings it closes like Back.
5. **Home keys.** Start, Menu and X open home's menu. Y and Select open search. L1, R1, Page Up and Page Down step one
   section (from the favorites, the next section opens the list). Home and End go to the first and last section.
   They work whichever control on Home has focus (`Modifier.sendsSectionKeys`, and `sendsSectionKeysBeforeScrolling` on the column, which
   would otherwise scroll by a page); a focused rail answers first (rule 7).
6. **Long-press equivalent.** Shift+Enter, Shift+F10, Menu and gamepad X do what a long press does on the focused
   control: a row opens its Row popup ("More options" in it opens the App sheet), the Dast Button opens its chooser, empty space opens home's menu. Both phases of the
   key are consumed, so the Enter release does not also click.
7. **Rail.** A focused alphabet rail (the rail on home and the one in the widget picker) moves as follows (`RailKeys`):
   - Up and Down, L1 and R1: one entry;
   - Page Up and Page Down: five entries;
   - Home and End: to the ends.

   It stays an adjustable control for TalkBack (`progressBarRangeInfo`, `setProgress`, custom actions).
8. **Secondary click.** A right click or trackpad secondary click on a row does what a long press does. It is consumed,
   so the row does not also launch. A primary click still launches.
9. **Wheel.** Scrolling down with a scroll wheel or two fingers over home at rest opens the app list, as a swipe up
   does. Once the list is open, the column scrolls itself.
10. **Dismiss.** Escape and gamepad B close, in this order: the popup, the search field's text and then search, the app
    list, a settings page. They use the same Back route as the system button.
11. **Overlays keep focus.** A popup that is not a window takes focus when it opens. The popup and search keep Tab and
    the arrows inside (`Modifier.keepsFocusInside`): Tab after the last control goes back to the first one, Shift+Tab and
    the arrows stop at the edge. Nothing behind them can be focused or opened by a key. When a row's popup
    closes, the row has the keyboard focus again. *(planned)* The same for TalkBack without a keyboard.
12. *(planned)* **Windows.** Sheets and dialogs are their own windows and bypass the activity: gamepad A and the stick
    need the same translation there.
13. **No gesture as the only path, no timed control.**
    - Every swipe, drag and long press has a semantics action.
    - 48 dp is the smallest target (`Sizes.MinTouchTarget`).
    - The long-press time is the system's.
    - No control disappears on a timer. The breathing pause cannot be skipped (maintainer decision, 2027-01-01), but "Not now" or "Stay in mode", Back and Home always close it.
14. **Not by color or sound alone.** Selected, paused, new and error states use text, an icon or a semantics state as
    well as color. Haptics are optional and never the only feedback. Nothing is communicated by sound.

## Key map

| Action | Keyboard | Gamepad |
|---|---|---|
| Move focus | Tab, Shift+Tab, arrows | D-pad, hat, left stick |
| Activate | Enter, Numpad Enter, Space | A (as D-pad center), D-pad center |
| Dismiss / Back | Escape | B |
| Long-press equivalent | Shift+Enter, Shift+F10, Menu | X |
| Home's menu | Menu on empty space | Start |
| Search | printable key, Search, Ctrl+F | Y, Select |
| Previous / next section | Page Up / Page Down | L1 / R1 |
| First / last section | Home / End | |
| Rail entry | Up, Down, Page keys, Home, End | L1, R1 |
| Right click | secondary mouse button = long press | |
| Scroll wheel down at rest | opens the app list | |
