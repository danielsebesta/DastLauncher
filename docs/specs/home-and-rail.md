# Home, app list and alphabet rail

This is the functional spec for milestone M3. It follows the template and vocabulary in [README.md](README.md).

Sources:

- the specs for the [app index](app-index-and-profiles.md), [glance header](glance-header.md) and [settings](settings-backup-onboarding.md);
- official Android documentation (section 6).

The behavior is described in our own words. The values are our own.

## 1. Purpose

Home is one surface over the wallpaper. From top to bottom:

- empty wallpaper;
- the glance header, directly above the favorites;
- one continuous column. It holds the user's favorites first and then, below the fold, every app.

Rows are left-aligned with a wide start margin, for left-handed and right-handed use alike. The thumb side moves only the rail.

The rail on the thumb edge reaches any app in one continuous gesture. It can also be reached from the other edge (rule 23).

- Touch a letter, and that section stands out from the dimmed list.
- Slide to scrub through the sections, with a haptic tick for each.
- Lift, and the column stays where it is.

Every touch on Home has exactly one owner at a time, so scrolling, scrubbing, swiping a row and the system back gesture never conflict. Every gesture has an alternative that needs no button and no gesture, for TalkBack and Switch Access users.

## 2. Behavior

### 2.1 Layout of Home

1. Home is one surface in one window.
    - From the top, it has: the status-bar inset with bare wallpaper, empty wallpaper, the **header zone** and the **column**.
    - The header zone holds the glance header, which sits directly above the first favorite.
    - The column is one vertical scrolling list. It holds the favorites first and then the whole app list, in a single scrolling surface.
    - The column is **at rest** when it is scrolled to its start, with the first favorite at the **top line** (rule 3).
    - At rest, only the header, the favorites and the action button are on screen. The app list is not part of the column until it opens behind the solid scrim, from the rail strip or a jump (design brief sections 1 and 5).
    - The rail is drawn over the column. Its glyphs show at rest by default (maintainer decision, 2026-12-13, reversing the earlier hidden-at-rest default).
    - With "Show letters on Home" off (Settings > Alphabet rail), the glyphs are hidden at rest until the strip is touched or the list opens. The strip keeps its place, its touch and its TalkBack node, because it is what opens the list. With the list open, the rail is the same as always.
2. **Choice:** favorites and the app list are one continuous column, as in Niagara, not two layers. The maintainer decided this on 2026-12-12. It replaces the earlier two-layer model with bottom-anchored favorites.
    - Reason: "up from the favorites is the list" is one gesture and one scroll surface. So there is no layer swap, no cross-fade and no second state for the rail to manage. The rail's only job is to move the column.
    - Cost: favorites scroll out of reach when the list is scrolled.
    - The first favorite's place stays fixed at the column's top line, because favorites come first and do not depend on the length of the list. Home, Back and the rail's home entry bring the column back to rest (rules 9 and 32).
3. The column's **top line** is where its first item starts at rest.
    - It is 4 dp under the header's measured bottom, whatever the header holds (a one-line or two-line clock, the date, the slot, any font scale). Home therefore stacks from the header down with no reserved gap (maintainer decision, 2026-12-14, replacing the fixed line a third of the way down).
    - The last header line has 2 dp under it, the header 4 dp, and a row has 8 dp of space above its icon. With the line height of the text, the visible free space between the last header line and the first icon is about 28 dp, the lower end of the design brief's 28–40 dp.
    - An empty slot above the favorites (setup cards, media card, widget) takes no height and no padding.
    - **Reason for the choice:** with 32 dp under the measured bottom, plus setup-card padding drawn with no card, the visible gap measured 69 dp on a phone (polish audit, 2026-12-15).
    - The header starts 112 dp under the status-bar inset: a 32 dp margin (design brief section 1) and the default offset of 80 dp, which brings the clock closer to the thumb (maintainer decision, 2026-12-30). In a window shorter than 480 dp the margin is 8 dp and the default offset is 0. It is left-aligned with the rows (rule 6) and, like the column, is the same for both thumb sides. It is a reserved slot that the glance header fills ([glance-header.md](glance-header.md)).
    - Everything above the header is bare wallpaper: no title, no bar and nothing in the status-bar inset.
    - The header scrolls away with the column (it is a layer above the first favorite, moved by the column's scroll). It is hidden while the rail scrubs (rule 31).
    - The gap was 16 dp until 2026-12-24. The last line of the header brings its own touch room, so the favorites looked detached from it (maintainer request).

   **Moved block:** "Move clock and favorites" in the glance menu moves the header and the content under it together. The top line moves with them, so the column, the landing line (rule 15) and the rail (rule 21) follow.

   - A bar between the header and the favorites holds a reset button and a drag handle. A tap outside it, or Back, leaves this mode.
   - The handle also responds to the arrow keys and to the "Move up", "Move down" and "Done" accessibility actions.
   - The header can go up to 4 dp under the status bar and down to 38 % of the window height, or less where the favorites would lose their last two rows.
   - The offset is stored in dp and narrowed to the current window when shown. A position the user chose stays when the default changes. The reset button returns to the default.
4. Favorites are rows at the start of the column, in the user's manual order.
    - The first favorite's top edge is at the top line.
    - Before the first favorite, the column may hold the media card ([notifications-and-media.md](notifications-and-media.md) rule 27) and the inline widget ([widgets.md](widgets.md) rule 2). Each takes no height when absent.
    - Adding a favorite adds a row at the end of the block and moves the list below it down. Nothing above it moves.
    - The app list follows the last favorite after a gap. The gap is at least 24 dp, and also large enough to keep the first section's header below the window's bottom edge at rest (rule 13).
    - There is no divider and no heading for the favorites.
    - With no favorites, the list starts at the top line, after the line of text from the state table, because an empty home would give no way to the apps.
5. A row is 56 dp tall (the row pitch; taller when the label wraps).
    - It shows the icon (40 dp, circle) at its start and the label to the right of it.
    - The label uses the title-medium style (15 sp in the bundled faces, 16 sp in the system font), never a display size.
    - The names of favorites can be switched off in settings ("Show favorite names"). Icons always show.
    - A long label wraps onto a second line instead of being cut.
    - Rows on home have no cards, no dividers and no elevation.
    - Tapping anywhere on the row opens the app.
6. **Choice:** rows, section headers, the header slot and the "No favorites" line are **left-aligned**, by physical edge, for both thumb sides, with a start margin of 24 dp with the rail on the right and of the strip width plus 8 dp with the rail on the left. Text is left-aligned in left-to-right scripts and follows its script inside the row. The thumb side moves only the rail. **Choice reason:** the reference experience reads as one left-aligned block whichever hand holds the phone. A margin as wide as the strip on both edges, tried in 0.1.10, left too much empty space on the left (maintainer decision, 2026-12-29). With the rail on the right the rows end at the strip.
7. The column scrolls as a whole, from the favorites through to the last app.
    - Home is one body: the header, the cards, the widget and the favorites move together.
    - A pull past either end of the column moves them with rubber-band resistance (at most 104 dp on Home). They spring back on the expressive fast spatial spring when the finger lifts.
    - A vertical swipe at rest follows rules 56 and 57.
    - With reduced motion nothing stretches.
    - Every other scrolling surface of the launcher (the search results, the settings pages, sheets) uses the same rubber band on the standard motion scheme, so it settles without overshoot (maintainer decision, 2026-12-20).
    - The column spans the window from the status-bar inset to the bottom edge. So rows run under the navigation bar and past the action button instead of stopping above an empty band (maintainer decision, 2026-12-19).
    - While more content remains below, rows fade out across the bottom inset (at least 24 dp).
    - At the end of the list, the last row rests above the bottom inset. No room is reserved for the action button, which floats over the rows.
    - Rows that scroll up to the top edge fade out over their top 16 dp instead of being cut off sharply.
    - With reduced motion, neither edge fades.
    - The glance header is part of the same scroll. It moves up with the column at the column's own speed and leaves the screen with it. It does not fade, and no scrim or gradient is drawn behind it (maintainer decision, 2026-12-17).
    - While the column scrolls, and for 0.7 s after, the current letter shows in a bubble in the middle of the window beside the rail (not for the favorites). This way it is visible even where the rail's glyphs sit low, as in a short landscape window. The scrub bubble takes over while a finger is on the strip.
8. Nothing swaps.
    - Selecting a section on the rail moves the column to it without an animated scroll, so the section is at the landing line (rule 15) in the first frame after touch-down.
    - Returning to rest (rules 9 and 32) scrolls the column to its start with the expressive fast spatial spring. With reduced motion the move is immediate.
9. Home and Back:
    - Pressing Home while the column is away from rest returns it to rest.
    - Pressing Home while it is at rest runs the "Home pressed while home" binding of the [gestures spec](gestures.md) rule 13.
    - Pressing Back while the column is away from rest returns it to rest. Back is registered only while the column is away from rest, never by home at rest.
10. When Home is stopped (another app comes to the front), the column is at rest the next time it is shown. There is one exception: **a direct return**.
    - A direct return is when an app was opened from the open app list, from the scrolled column or from a folder, and the user comes back straight from that app with the home gesture, the Home button or Back.
    - Then the column keeps its place, including the open list, scroll position and open folder, however long the app was open (maintainer decision, 2026-12-24; it replaces a limit of 6 s).
    - With the home gesture, the closing window lands in the icon that was tapped (rule 50b).
    - Pressing Home or Back once more on the kept place returns it to rest (rule 9).
    - Home is at rest again after the screen turned off, and after a return from another app than the one that was opened.
    - The home gesture names the closing app in its contract (rule 50b). It is compared by package, profile and activity: another icon of the same package is another app. A screen without an icon of its own belongs to the app that was opened.
    - Back and the Home button name no app. With Usage access, which DastLauncher never asks for here, the app seen last since the opening decides then (the system UI, the permission controller, the share sheet and Recents do not count). Without Usage access, the return counts as direct.
    - The place is **decided once**, synchronously, while the home intent is delivered or when home resumes, before the first frame. Nothing changes it later. When the decision is Home, the column is at rest and the scrim is gone in that first frame.
    - A glimpse of home during the predictive back gesture decides nothing.
    - An app opened from search never brings search back (search rule 4), and it leaves home at rest.
    - The folder or list stays on screen while the app opens.
    - A launch is forgotten when home is not left within `LEAVING_MILLIS` (5 s).
11. After an app is launched from anywhere in the column, the column stays where it is while the launch animation runs and, by rule 10, when the user comes back. This prevents a jump behind the launch animation.
12. **Choice:** a folder is a favorites row. It opens the **Folder sheet** ([app-popup.md](app-popup.md) rule 35) instead of expanding inline in the column: one folder at a time, closing after a launch.
    - Reason: a sheet keeps every member within thumb reach wherever the row is, and folder behavior stays in one spec.
    - A folder with no visible member is not shown (it stays stored).
    - A folder with exactly one visible member is still shown as a folder, so the user's arrangement never changes silently. This answers rule 19 of the app index spec.
    - [folders.md](folders.md) says what home draws and does.

12a. **Two columns.** In a window at least 600 dp wide and 480 dp tall, the column shows favorites, suggestions and app rows side by side in pairs. Any smaller window has one column.
    - The pairs run in reading order. A section with an odd number of apps leaves its last place empty, and the next header starts a new line.
    - The glance header, cards, widgets, section headers, the work apps row, the Private Space header and the Settings row keep the full width.
    - It is still one scrolling surface, and the rail lands on the same section headers.
    - While favorites are edited, there is one column, because a dragged row only moves up and down.
    - When the window changes size, an open list stays at its section.

### 2.2 The app list

13. The app list is the part of the column after the favorites.

    **Contents**

    - It is one run of section headers and rows, in the order and sections that the app index gives (app index spec rules 20–27).
    - A listed shortcut (a PWA that another app asked to pin, [app-popup.md](app-popup.md) rule 28) is a row of the same list. It is filed and sorted under its shown name by the same collation as the apps, so renaming it moves it.
    - A section that holds only a listed shortcut exists in the list and on the rail.
    - The shortcut's row is drawn like an app row. Its icon follows themed icons and derived glyphs exactly as an app row's icon does (a color icon is never tinted as if it were monochrome).
    - Search finds it under the same shown name.
    - TalkBack reads it in one focus stop: the name, then "{app} shortcut", or "Shortcut" for a web app that a browser pinned ([icon-packs.md](icon-packs.md) rule 35b). "Work" comes before that and "Paused" after it. The visible name stays as it is.
    - Its long-press, row swipe and "Shortcut options" action open the Shortcut sheet instead of a Row popup.
    - A shortcut pinned from an App sheet is not listed and stays out of the list.
    - A header is plain text, with no pill, and is announced as a heading.

    **Visibility and transitions**

    - **The list is not visible at rest:** the first section's header starts at or below the window's bottom edge, so no letter or app of the list shows under the favorites. Scrolling the column up reveals it.
    - When a touch on the rail opens the list from Home, Home crossfades into the list and is gone by the middle of the transition. Meanwhile the list rises 24 dp into place on the expressive slow effects spec, as the scrim fades in (maintainer decision, 2026-12-28, as in the reference launcher). With reduced motion it appears at once.
    - When the list is opened any other way, its rows are drawn in full from the first frame while the scrim fades in behind them.
    - No frame shows bare wallpaper. During a predictive back, the rows follow the scrim.
    - Closing the list (Back, Home, the favorites entry on the rail) overlaps the A–Z exit with Home's drop-in (rule 58). Home stays mounted under the list and bare wallpaper never flashes.
    - A touch on the rail or a jump in the meantime keeps the list.
14. In the open list the action button is Search ([home-design-brief.md](home-design-brief.md) section 3). The column fills the window from the status-bar inset to the bottom inset plus the action button's zone. Its content starts at the top line. Rows and headers follow rule 6. The strip width is kept free on the thumb side.
15. **Landing line:** when a section is selected, its header is placed with its top edge at the column's top line (rule 3), which is the place of the first favorite at rest. Spare space is added after the last row so that the last section can also reach the landing line. The landing line is a layout constant in 1.0, not a setting.
16. Rows in the app list open the app with the same source-bounds launch as favorites (rule 50). Favorites and list rows have the same long-press and swipe, both under the touch rules in 2.5.
17. A section with no visible entries is absent from the list and the rail (app index spec rule 36). For this rule, a listed shortcut counts as an entry of its section.

### 2.3 The alphabet rail

**Entries**

18. From top to bottom, the rail lists:
    - a **favorites entry**, drawn as an outlined star. It is never filled, also while it is selected and in the bubble (maintainer decision, 2026-12-24). It jumps back to the favorites, at rest;
    - one entry per section that has at least one visible entry (a listed shortcut counts), in the list's order;
    - the "#" section, if it exists, drawn as "#";
    - a **Settings entry**, drawn as a gear glyph (always present; last).

    About the Settings entry and section:

    - The settings row has the icon shape the user chose, and it is the only Settings row.
    - Home shows no recently installed apps, neither as a card nor as a section at the end of the list. They are in the empty search view (search rule 8).
    - Scrubbing or tapping the gear jumps to the last section of the column, Settings. Lifting leaves the column there, as for every other section.
    - The Settings section is assembled only in home. It is a plain "Settings" / "Nastavení" heading (Niagara-style; not the no-heading precedent of the favorites) and one row that looks like a normal app row (gear icon tile + the same short label).
    - It is not an app-index entry. It is not in search, backup or favorites, cannot be dragged or dismissed, and is not counted in the favorites cap.
    - The short home label stays "Settings" / "Nastavení". Search keeps the longer "DastLauncher settings" name so that hits stay distinct.

    Sections that do not exist have no letter entry. So the rail is as long as the user's own alphabet plus the fixed favorites and Settings ends, not the full alphabet. The profile work adds entries for the work apps row and for the private space. They sit after "#" and before Settings. This spec reserves their place.
19. The rail can be hidden with the "Show alphabet rail" switch in Settings > Alphabet rail (settings spec rule 35). When it is hidden, the column keeps scrolling and the "Open app list" action stays. While the index is loading, the rail is drawn at low emphasis and does not respond. When the index fails, the rail is hidden.
20. Czech uses the basic A to Z, because Č, Ch, Ř, Š and Ž fold into their base letters (app index spec rule 22). With the star, "#" and the gear, that is up to 29 entries. The rail must fit them (rules 21 and 22).

**Geometry**

21. The rail is a column of equal slots, and **every letter has one resting height that never changes**: at rest, on touch-down, in the open list, in the widget picker, and during a scrub while the finger is level with the rail (maintainer decision, 2026-12-24: a rail that opens or moves under the finger cannot be learned by the hand). The rail on Home and in the open list leaves that height only when the finger goes past one of its ends (rule 29). It comes back on lift or cancel. The last slot always ends just above the action button. "Letter spacing" (Settings > Alphabet rail, 0–100 % in steps of 5 %, 15 % by default) sets the slot height ("pitch"): at 0 % the letters stand as close as their size allows without touching, 14 dp at least; at 100 % they fill the whole height, from 16 dp under the status bar (the status bar itself in a window under 480 dp tall) to the button, 48 dp at most; between the two the pitch grows evenly. Only the upper end moves with the setting, so the lower letters stay near the thumb. When the letters need more height than there is, the pitch is that height divided by the entry count, whatever the setting. This replaces the switch "Rail moves with your finger", whose shorter rail opened around the finger; whoever had it on gets 0 % spacing.
22. **Letter size** (Settings > Alphabet rail, 10–24 sp in steps of 1 sp, 14 sp by default).
    - Letters are Medium, without font padding. The star and the gear are 15 dp at 18 sp and grow with the letters.
    - Above 18 sp the touch strip widens too (rule 23).
    - At full spacing, the size changes neither the height of the rail nor its touch map.
    - Version 0.1.7 had three sizes. Compact carries over as 15 sp and Large as 23 sp, both at full spacing. Default becomes the current default, also from a backup.
    - Only sections that have apps get an entry.
    - A capital takes at most 76 % of its slot, and the star and gear at most 92 %. So in a tight rail, large letters are drawn smaller instead of touching.
    - The size follows the system font scale only up to 1.05 times.
    - **Dots:**
        - Every entry draws its glyph while the pitch is at least 14 dp. This holds for ★ A–Z # ⚙ on any phone in portrait.
        - Below that, for example on a phone in landscape, only every second, third or further letter stays: as many as keep 22 dp between them. The letters between them become dots of 4 dp.
        - The first and the last letter, the star and the gear always stay.
        - The dots change only the drawing: a touch on a dot selects its own letter, the bubble (rule 28) shows it and TalkBack reads it.
        - The letters that stay use the room of the dots beside them, up to 1.3 pitches, and the star and the gear shrink a little to make room.
23. The **touch strip** is the rail's touch area: it is as tall as the rail column plus half a pitch above and below, and 48 dp wide, plus 4 dp for each sp of letter size above 18 and 64 dp at most (rule 22), flush against the thumb edge. It is transparent: the rail has no background, scrim or container. Glyphs are centered 24 dp from the edge, inside the strip. The strip is wider than the drawn glyphs on purpose: nothing about the target depends on hitting a glyph. **The other edge reaches the rail too** (maintainer decision, 2026-12-29, as measured in the reference launcher). The zone there is 24 dp wide and as tall as the strip. A touch that starts in it scrubs the rail where it is. The rail stays on the thumb edge and bows out as far as for a touch that rests on the strip, so its letters and rows never move across the screen. **Over a row, the row comes first.** The touch area of an app, shortcut, or folder row reaches into the zone. A tap, a long press, or a sideways swipe there belongs to the row. Only a slide that is more vertical than horizontal and longer than the touch slop starts the scrub. The scrub begins at the letter where the finger came down. The press on the row is canceled, so no app and no App sheet opens. Where there is no such row, the rail takes the touch as it does on the strip (rules 40 and 44a). Widgets, the header, and the action button keep their own touches. All of this is the same on Home and in the open list, for both thumb sides, and in right-to-left layouts. The zone registers no gesture-exclusion rectangle, and it changes no setting.
24. The strip is mirrored with thumb side (rule 38). It is not mirrored by layout direction.

**Selection and scrubbing**

25. **Touch-down selects.** The entry under the finger is selected on the first touch, with no delay and no long-press. The column shows that section in the first frame after touch-down. So a tap on a letter, without moving, moves the column to that letter, and lifting leaves it there.
26. The finger's vertical position maps linearly onto the entries. To stop flicker near the boundary between two entries, the selection changes only when the finger is more than 20 % of a pitch past the boundary. A jump over more than one entry changes the selection at once.
27. Above the first entry and below the last one, the selection stays on that entry.
28. **Letter bubble:** while the finger is down, a compact bubble in the shape of the icons (the one chosen in Settings, or the system's), 40 dp across and growing with the font scale, shows the selected entry in the `primary` and `onPrimary` roles. It sits beside the wave's peak toward the middle of the window, 11 dp from the letter's center, so the finger pushes it ahead and never covers it. The one exception is a scrub from the other edge (rule 23): the bubble stays in place there, and a finger that slides far enough can cover it. It opens and closes at that distance too, so it never lies over the letters. Its height is the finger's, held to the rail and between the status and navigation bars. It follows the finger 1:1 in the same frame and gives a short bump on each new entry (maintainer decision, 2026-12-22). For the left hand everything is mirrored.
    **Bubble dodge:** while scrubbing, dragging the finger far past the wave's capped peak, beyond the peak plus the 11 dp letter gap and one bubble diameter, springs the bubble to the thumb side of the letter, where the finger does not cover it. It returns when the finger comes back to within the letter gap of the peak, giving one bubble diameter of hysteresis so small thumb tremor cannot make it oscillate. The move uses the expressive fast spatial spring in the layer phase, gives one gentle tick when it changes side (off with "Haptic feedback"), is immediate under reduced motion, and resets on lift or cancel.
29. **Wave:** while the finger is down, letters near the finger bow out sideways, away from the edge, in a smooth wave: they shift inward by `d · exp(−(y − y_finger)² / 2σ²)`, a Gaussian centered on the finger's height whose standard deviation σ is 0.30 times the rail's height, so a shorter rail bows tighter. The peak depth `d` starts at 25 % of the safe width and grows with the finger as it moves inward, so the letters stay ahead of it across the whole window, up to the room the bubble needs at the far edge (maintainer decision, 2026-12-28, replacing a cap at 28 %). Once the letters can go no further and the finger reaches the bubble, the bubble moves to the finger's near side, 44 dp from it, with one tick. **The letters move sideways only** while the finger is level with the rail; their size never changes. **The finger takes the rail past its ends** (maintainer decision, 2026-12-29, as measured in the reference launcher): when a scrubbing finger goes above the first letter or below the last one, the whole rail moves with it, so that end stays under the finger, up to half a slot inside the status bar above and the navigation inset below. It stays where it was pushed until the finger pushes the other end, and springs back to its resting height (rule 21) on lift or cancel. A new touch during the spring-back puts the rail at its resting height at once and selects the letter that rests under the finger. While an app is being chosen (rule 34) the rail does not move. If that ends with the finger past an end of the rail, the rail glides to the finger instead of jumping. The widget picker's rail does not move. Letters rise from 65 % opacity at rest to full opacity at the peak. The selected entry has the accent colour during a scrub, next to the bubble that shows it; at rest the current entry is accented and bold; the weight comes in as the wave settles and never snaps. The wave is the same with the battery saver on. Moving sideways never changes the selected entry, which follows the finger's height alone. Only the wave's reveal is animated: it opens and closes on the expressive default spatial spring, overshooting by at most a third of the edge inset, while the letters and the bubble follow the finger 1:1. With reduced motion there is no bounce. All of it is read in the draw and layer phases, so a scrub recomposes nothing. The Dast Button fades out with the reveal and back when the wave settles.
30. **Haptics:** every change of selection, including the first one on touch-down, gives one tick.
    - Entries at the ends of the rail (the favorites star and "#") give a stronger tick than letters.
    - On Android 14 and later, the tick uses the platform segment tick. Below that, it uses a clock tick for letters and a context click for the ends.
    - It follows the system touch-feedback setting.
    - The settings switch "Haptic feedback" turns the tick off.
31. **The scrubbed section stands out while scrubbing.**

    While the finger is down:

    - The content area highlights the selected section at roughly 28.5 % from the top of the window (Niagara-style landing height on portrait phones, which leaves room above and below).
    - The header slot (the clock) is hidden.
    - Every other section, the favorites and the cards keep their place at 32 % opacity, against 100 % for the section, so the user still sees where they are in the list (maintainer decision, 2026-12-28).
    - The dimmed rows cannot be touched and the list cannot scroll.
    - The opacity is applied only while drawing: a jump to another letter recomposes neither the column nor its rows.
    - In a short window (landscape), a section that was jumped to lands in the upper part of the screen, not at the old place of the tall header. The list has enough room to let the last sections get there.

    When the finger lifts:

    - The section stays on screen.
    - The other rows brighten with the expressive default effects spec.
    - The list stays where it is, with no jump.
    - The header slot stays hidden while the column is not at rest.

    With reduced motion every change is immediate.

    **One overlay**

    - The scrub, the open list and search share one layer over the wallpaper: the theme's `surface` at 77 % in light and 77.8 % in dark.
    - It fades in once, when the first of them opens, and stays as it is while one follows another. The wallpaper dim under it does not change either.
    - No layer is blurred, because blur was available for search alone and made it look different.
    - Text takes the colors of the overlay as soon as the list opens (maintainer decision, 2026-12-23, replacing the light veil during a scrub).
32. **The favorites entry:** while it is selected, the column is at rest (favorites at the top line).
    - The column is positioned in the first frame, behind the rail. Home is shown as it is at rest: the scrim opens and the header is back while the finger is still down.
    - Moving to a letter moves the column to that section.
    - Lifting on the favorites entry leaves the column at rest, and the header comes back.
    - If the touch began with the column at rest, lifting on a letter leaves the column at that section.
33. **Release on a letter:** the column stays parked at the section, the mask fades away (rule 31) and normal scrolling returns.
34. **Release over an app (off by default):** this applies when lifting over an app is set to open it. Settings has no switch for it yet (section 9).
    - Moving the finger more than 72 dp inward from the strip's inner edge switches the gesture from choosing a section to choosing an app.
    - The rail stays on the last letter. The row under the finger is highlighted, and a tick marks each row change. In two columns (rule 12a), it is the row at the finger's height that is nearest to the finger.
    - The gesture switches back when the finger is less than 48 dp from the strip's inner edge.
    - Lifting over a highlighted row opens that app. Lifting over nothing leaves the list where it is.

    With the setting off, moving inward does nothing to the selection. It only caps the wave and makes the bubble dodge (rule 28).
35. **Cancel:** the system may take the gesture away (a back gesture, a notification shade, a phone call). Then the rail returns to its rest state, the bubble dodge resets, and the column returns to the position it had before the touch began. No app is opened.
36. The rail has no double-tap action. A double-tap that locks the screen belongs to empty space (gestures spec), and the rail never waits to see whether a second tap comes.
37. While an overlay (App sheet, Row popup, search) is open, the rail fades out, 16 dp toward its edge. It fades back in the same way. It does not take touches while it is faded.

### 2.4 Mirroring

38. **Thumb side** (settings spec rule 39) is Right or Left and is a physical edge.
    - Left mirrors only the rail: the rail strip and glyphs, the wave direction, the letter bubble and the direction of the row swipe (rule 46).
    - Rows, headers and the glance header stay left-aligned.
    - A change takes effect live, also during a scrub, without losing the list position.

### 2.5 Touch ownership (the home touch arbiter)

Every touch has one owner from the moment it lands until the last finger lifts. The owner never changes during a gesture. The arbiter is a state machine. This section is its contract.

39. **Touch targets.** On touch-down, the point is classified as **Rail** (inside the strip, or in the zone at the other edge where there is no row, rule 23), **Row** (over an app row in the column) or **Other** (anything else: bare wallpaper in the header zone, or a gap in the column). The classification never changes during the gesture.
40. **Rail target:** the rail owns the touch at once, without waiting for movement.
    - At rest, the strip is excluded from the system back gesture.
    - While Back has something to close, the strip is not excluded. A touch in the back region first waits until its direction is known (rule 44a), and a touch that the system takes is a cancel (rules 44 and 54).
    - The list does not scroll, and no row sees the touch.
41. **Row or Other target:** the touch is undecided until one of these happens: the finger moves more than the platform touch slop, the long-press time passes (platform default, 400 ms), or the finger lifts.
    - Lifting while undecided is a tap. The arbiter takes no action; the row's own click opens the app.
    - Moving more than the slop decides by direction. The movement is horizontal when its horizontal part is more than 1.5 times its vertical part. Otherwise it is vertical.
    - On a row in the opposite-edge zone (rule 23), a slide with more vertical than horizontal travel belongs to the rail. Other movements follow the rules below.
    - For other rows, vertical movement that begins on a Row, or on Other inside the column's area, makes the column the owner. It scrolls as normal. There are two exceptions while the column is at rest. Downward movement passes to the gestures spec (swipe down), because there is nothing to scroll. Upward movement opens search (rule 57) when the column cannot scroll up.
    - Vertical movement that begins on Other in the header zone has no owner here. It belongs to the gestures spec (swipe up and down).
    - Horizontal movement on a Row makes the row the owner of a **swipe** in that direction when the gestures spec binds the direction to something other than Nothing (rule 8 there; both directions are bound by default).
    - Horizontal movement in a direction bound to Nothing, and any horizontal movement on Other, has no owner here: nothing reacts and the touch is ignored until it lifts.
    - When the long-press time passes without movement on a Row, the row becomes the owner of a **long-press**.
42. **Row swipe:** the row follows the finger 1:1 toward the edge the swipe started for.
    - On a side whose binding is "Open row popup", an app row opens the popup already at 32 dp, while the finger moves, and folds it when the finger comes back ([app-popup.md](app-popup.md) rule 53). The rest of this rule is for every other row and binding.
    - At 72 dp the row is *armed*, with one tick. Moving back below 72 dp disarms it without a tick.
    - Lifting while armed springs the row back and runs the binding for that direction. By default this is the **Row popup** for that row, which grows out of the row ([app-popup.md](app-popup.md) rule 54).
    - Lifting while disarmed springs the row back and requests nothing.
    - With reduced motion the row still follows the finger, because that is direct manipulation and the only sign of where the swipe is going. Only the spring-back is instant.
43. **Row long-press:** at the long-press time, the row requests the **App sheet**, with one long-press haptic. The row owns the touch until it lifts, so a long-press never turns into a scroll.

43a. **Reorder mode:** a long-press or a vertical drag on Home never moves a favorite. Reordering is a separate mode (maintainer decision, 2026-12-21).

- It is opened with "Reorder favorites" in a favorite's App sheet or in the home menu.
- Home stays in place, the rail and the action button slide away, and every favorite (app, shortcut or folder) gets a plate and a drag handle at its end.
- A drag on the row or its handle starts at once. The row lifts to 1.03 and the others make room on the spatial spring.
- There is one tick on pick-up and one per swapped place.
- Near the top or bottom edge, the column scrolls along.
- Every drop is saved at once.
- Taps open nothing. Search, the rail and the home gestures are off.
- "Add apps" at the bottom, beside "Done", opens a sheet with every app of the list except Private Space, with a search field and a checkbox on each row (maintainer request, 2026-12-24):
    - ticking an app puts it at the end of the favorites at once;
    - clearing the tick takes it off Home with no Undo message, because the checkbox is the undo;
    - closing the sheet returns to the mode, where the new row can be dragged.
- "Done", Back, Home and the screen turning off leave the mode.
- TalkBack offers "Move up" and "Move down" on every favorite, in this mode and outside it.
- With reduced motion, rows change places without animation.

44. **Back gesture.** With home at rest, touches that start in the strip are excluded from the back gesture, within the platform's limit (section 6). In the open list the edge belongs to Back (rule 54). Back gestures from the other edge, or from the strip while it is not excluded, are not ours. When the system takes the touch, the arbiter receives a cancel and every owner cancels with no side effect (rules 35, 42 and 43 mean that nothing opens, nothing is launched and the row springs back).

44a. **Nothing moves under Back.** From the moment the system runs its back gesture, neither the list nor the rail moves with the finger.

- A running scroll stops.
- The predictive preview only fades the list and its scrim where they are.
- A canceled gesture leaves everything in its place.

For the same reason, a touch that lands on the strip inside the system's back region, while the strip is not shielded (rule 54), moves nothing at first: no jump, wave, dimming or tick. The rail takes the touch:

- when the finger has moved along the letters by more than the touch slop;
- when the finger lifts (a tap chooses its letter); or
- after 100 ms, unless the finger is already leaning sideways. A finger that keeps leaning sideways gets the rail at the long-press time, when the system no longer wants it.

The rest of the strip, and the whole strip at rest, responds at touch-down.

**Reason:** the preview used to scroll the list toward its start. So a finger with the back arrow under it scrolled the list with no letter, dimming or tick, and a back gesture that began on a letter made the list jump there and back (maintainer decision, 2026-12-25).

45. **More than one finger.** The first finger down owns the gesture. Other fingers are ignored. If the first finger lifts while another is down, the gesture ends and the rest of the other finger's touch is ignored.
46. **Row swipe direction.** Each direction has its own binding in [gestures.md](gestures.md): toward the thumb edge (rightward with the thumb side Right) and toward the middle of the screen.
    - Both open the Row popup by default.
    - A direction bound to Nothing is not claimed by the row, and such a swipe does nothing.
    - The directions are physical and do not flip with the language.
    - Rows never extend under the strip (rule 6), so a row swipe starts outside the system back-gesture region on that edge.
47. **Empty space.** Vertical and horizontal swipes that start on Other in the header zone belong to the gestures spec (M7) and have no owner here.
    - The one exception is the swipe up while home is at rest, from the header, a favorite or bare wallpaper. It opens search when the column cannot scroll up, with the recognition of the gestures spec (rules 5 and 6 there) and the swipe-up binding. The default binding is Open search, and it can be changed in Settings > Gestures (gestures.md rule 3).
    - A swipe up that starts on a row or in the column scrolls the column while it can still scroll up.
    - With the list closed and the column at its end, there is nothing left to scroll. This happens, for example, when favorites that overflow a short landscape window have been scrolled up. The swipe up then opens search from anywhere, as it does at rest when the favorites fit.
    - The A–Z list still opens only from the rail strip or a jump (rule 1).
48. **Reset.** The arbiter returns to idle and cancels any owner when:
    - Back or Home returns the column to rest during a touch;
    - the window loses focus;
    - the layout changes (rotation, folding, thumb side, strip width);
    - an overlay opens.
49. **Positioning state.** The column is in one of these states: at rest; scrolled or parked at a section (the user's own scrolling and a released rail selection are the same state); or scrubbing a section.
    - Selecting a section moves the column to "scrubbing" for that section.
    - Releasing moves it to "parked".
    - The home entry, Back and Home move it to "at rest".
    - Cancel returns it to what it was before the touch.
    - Opening the list from the "Open app list" accessibility action moves it to "parked" at the first section.

### 2.6 Launching

50. Tapping a row opens the app's launcher activity in its own profile with the system's launcher API.

    **Window animation**

    - The launcher asks the system to scale the window up from the **icon** that was tapped, not from its row.
    - On Android 13 and later, it also asks the system to show the app's icon on its splash screen, so the app grows out of the icon with its icon inside.
    - A listed or pinned shortcut, a folder member and a search result open the same way.
    - When the icon is not on screen, the row is the origin. With neither, the app grows from the middle of the window.

    **Press feedback**

    - The row responds to the finger, not to the lift: 16 ms after touch-down, so that a scroll lights nothing, its plate appears on the fast effects spring and its icon shrinks to 92 %.
    - Both stay for 150 ms after a tap.
    - A touch that becomes a scroll, a swipe or a scrub removes them at once.
    - With reduced motion only the plate shows.
    - On launch, the icon adds one short dip that never delays the start. The system alone animates the window.

    **Bounds and repeated taps**

    - The bounds are read when the tap is handled, before anything on home changes.
    - A clip reveal was used before. For an app that was already running, it only faded the window in across the whole screen (compared frame by frame on a phone with Android 14, 2026-12-24).
    - Touches that start within 600 ms after an app was opened are ignored until home is back, so a second tap never interrupts the animation.

50a. **Coming back.** When an app that was opened from DastLauncher goes away again, home settles from 97.5 % to full size, and the icon that opened the app bounces once if it is on screen.

- Neither animation runs after an unlock, after a return from Settings or without a launch.
- Neither delays or blocks a touch.
- Reduced motion, or an animator duration scale of 0, turns both off.
- Settling can be interrupted, for example when the home gesture and resuming request it right after each other. It then continues to full size: home never rests smaller than the window.

50b. **Landing in the icon.** Some system gesture navigation offers this (AOSP and Pixel, the `gesture_nav_contract_v1` extra of the home intent). There, DastLauncher answers with the screen bounds of that app's icon, so the closing window shrinks into it. It also gives the system a surface with the picture of that icon.

*Animation*

- The system only moves that surface and does not scale it. So DastLauncher draws the icon inside it on its own spring (damping 0.75, stiffness 200, as the system's window).
- The icon appears in the middle of the window, a little narrower than the window, shrinks along with it and ends exactly in its place, wherever on the screen that is (maintainer request, 2026-12-24, compared frame by frame at a tenth of the speed).

*Which icon answers*

- The icon is looked up by profile and activity, then by package. A folder answers with its member's small icon.
- Every placed icon is known by its place (Home, the app list, an open folder, search). Only an icon of the layer that stays on screen answers.
- On a direct return (rule 10), that is the very icon that was tapped, or else the icon of that app in the kept layer.
- Otherwise it is an icon on Home, and only when Home was already at rest and uncovered.
- A favorite opened from the list therefore lands in its row in the list.
- No position is sent when home has to come to rest first, when the icon is scrolled away, or when the closing app has no icon in that layer. The system then plays its plain closing animation: a late answer would reach a window that is nearly gone.
- While the window lands, only that one icon is followed.
- The icon must be wholly on screen. Private Space icons never answer.

*Who gets an answer*

- Only the system's own gesture provider is answered: the sender that Android names must be the package of `config_recentsComponentName`.
- An intent that names its own referrer is refused, so no other app can ask what is on Home.
- The answer is sent as soon as the contract arrives, and again if that icon moves.
- A contract that names the home activity itself (the gesture on home) is ignored.

*While the window lands*

- Home stands still.
- The row hides its own icon only while the system carries the picture. The system gets the picture only when it is drawn within 130 ms of the contract, because a later one would arrive after the window has gone.
- The row's icon is drawn again when the system reports the end (measured 0.4 to 0.7 s), after 1 s without a report, or when home is left. Then the icon bounces.
- Under reduced motion only the bounds are sent.
- With no contract, no visible icon, or a system that no longer listens, rule 50a applies.

51. If the launch fails because the app is gone, a snackbar says "{App} is no longer available" and the index checks that app again (app index spec rule 4). Home stays as it was.
52. Suspended, archived and paused apps launch through the same call. The system handles them (app index spec rules 2 and 45).

**Coming back:** rules 50a and 50b cover home's own motion after an app. Home is fully opaque from the first frame.

- When home comes back because the screen turned on (unlocking, or waking with no lock), it is drawn settled, with nothing replayed.
- The first start of Home, and a recreation after a rotation, are drawn settled.
- On a cold start, the system splash screen stays until:
    - Home has its stored state;
    - the setup cards know which ones were dismissed; and
    - the icons for the favorites and suggested apps on the first screen (at most 12) are ready in the shape and colors they are shown in.
- It stays at most 1 s, and then leaves without its exit animation. So the first frame drawn is the finished Home: no loading spinner, no letter standing in for a favorite's icon, and no setup card that was already dismissed (maintainer request, 2026-12-21).
- Reason: fading in from nothing looked like a blink on every return and every unlock (maintainer feedback, 2026-12-20).

### 2.7 App sheet and Row popup requests

53. The long-press requests the **App sheet** and the row swipe requests the **Row popup** (see vocabulary). Decided on 2026-12-12, as in Niagara. The app popup spec defines their contents.

### 2.8 Touch height and shielded height

54. **The whole strip is shielded, only at rest.**
    - The touch height of the strip (rule 23) is the rail column plus half a pitch above and below. All of it is registered as a gesture-exclusion rectangle.
    - A touch that lands in the strip belongs to the rail from the first frame (rule 40) until the finger lifts, wherever it goes.
    - The shield is there only while Back has nothing to do: home at rest, with no list, search, sheet, popup, dialog, reorder mode or other cover open.
    - In every other state no rectangle is registered on either edge. So a horizontal swipe from the very edge is the system's Back, with its predictive preview, for both thumb sides.
    - A tap on a letter, a vertical scrub and a pull that starts further in than the system's back region still move the rail.
    - The system decides at touch-down, so a scrub that starts at rest and opens the list keeps the finger until it ends.
    - **Reason:** in the open list, the shield blocked Back along the whole thumb edge (maintainer decision, 2026-12-23).
55. **Where the system still limits it.**
    - The home activity is exempt from the system's 200 dp limit (section 6), so a pull from any letter stays with the rail.
    - Before DastLauncher is the home app, the limit applies: the system keeps the lowest 200 dp of the strip. The back gesture may take a pull that starts above it. The arbiter treats that as a cancel (rule 44) with no side effect.
    - **Reason:** with only the lowest 200 dp shielded, a pull from the upper letters became Back and the wave disappeared (seen on a phone with Android 14, 2026-12-22).

### 2.9 Live Home motion and Search transition

56. **Home follows a vertical drag from anywhere it can start.**
    - A downward drag at rest moves the whole Home surface under the finger with a soft saturating resistance. The drag can start on bare wallpaper, the glance header, a favorite, a media card or the column when it cannot scroll down.
    - The formula is `maxTravel × (1 − exp(−drag / resistance))`, with maxTravel 96 dp and resistance 110 dp. So a short pull is visible immediately and the surface never runs off screen.
    - The glance header and the column move apart by up to 8 dp extra at full travel (an accordion effect in the draw phase), without scaling or deforming text.
    - Releasing springs Home back to zero on an expressive spatial spring (damping 0.64, stiffness 420), or snaps under reduced motion.
    - A horizontal swipe on a media card or row, the rail, the Dast Button and widgets that own their drags keep their own touches.
57. **Swipe up drives Home and Search together.**
    - This applies when the swipe-up binding is Open search and the column has nothing left to scroll up.
    - A drag from anywhere on Home (header included) then drives one shared `progress` value from 0 (Home) to 1 (Search) over 190 dp of travel, clamped to 0–1.
    - Home lifts up to 90 dp, scales to 0.96 and fades to 0. On the same value, Search enters from 64 dp below and fades in.
    - Dragging back cancels all of it smoothly, with no flash.
    - Releasing commits at progress 0.42 (about 80 dp), or on a flick of at least 900 dp/s with progress at least 0.30. Committing springs to full; canceling springs to zero.
    - The software keyboard opens only after a committed Search settles (never during the drag).
    - A column that can still scroll up scrolls instead.
    - With the binding set to anything else, Home does not lift and the old release-on-threshold action runs unchanged.
    - With animator duration scale 0 or reduced motion, the settle is a direct jump and no spring runs.
58. **Leaving the app list drops Home in from above.**
    - While the A–Z list is open, a mounted Home rest layer stays under it, so closing never detaches Home. The layer has alpha 0, semantics disabled and no touches. It registers no row bounds, launch icons or media card. Instead of a second widget host, it draws the last picture of the widget in a space of the widget's height.
    - On every close (Back, predictive back commit, Home, the rail's favorites entry, closing the list), the A–Z layer fades out and slides down 28 dp over 180 ms.
    - At the same time, Home starts immediately from 60 dp above, scales from 0.97 and fades in with M3E spatial spring and effects motion.
    - The two overlap, so no frame with bare wallpaper appears.
    - After the A–Z exit completes, the main Home column takes over on the same drop progress without a jump.
    - A touch on the rail or a jump during the close cancels it and keeps the list open.
    - On `ACTION_SCREEN_OFF` the cleanup happens silently with no animation, so Home is already settled on wake.
    - Reduced motion and animator duration scale 0 skip the drop and close directly.
59. **Tuning and draw phase.**
    - All motion constants live in one object, `HomeMotionDefaults` in `core:designsystem`: overscroll travel/resistance/header extra, spring damping and stiffness, Search travel/threshold/flick/shift/scale/alpha, A–Z exit duration/shift and Home drop offset/scale/alpha.
    - Every translation, scale and alpha is applied in `graphicsLayer` (draw phase) from state read in the layer, with no per-frame recomposition of Home or the list.
    - The interactions never block taps, long-presses, rail scrubbing, row swipes or Dast Button gestures.

## 3. States

| State | What shows | Way out |
|---|---|---|
| Loading (first snapshot not done) | The column with an empty favorites area; rail at low emphasis and not responding | The snapshot completes |
| Error (app index cannot be read) | Centered "Couldn't load apps" with a Retry button; rail hidden | Retry, or the index recovers by itself |
| No favorites yet | A short line at the top of the column, left-aligned with the rows: "No favorites yet. Touch & hold an app to add it." The list follows it | Add a favorite; the line disappears |
| All apps hidden | List shows "All apps are hidden" with "Show hidden apps" (app index spec) | The hidden-apps page |
| Scrubbing | Rail wave, bubble; the scrubbed section at full opacity, the rest of the column at 32 %; header hidden | Lift or cancel |
| Choosing an app (opt-in) | Bubble stays; row under the finger highlighted | Lift, or move back toward the strip |
| Row popup under the finger | An app row past 32 dp, one light tick, the popup open | Lift to keep it, or move back to fold it |
| Row swipe armed | Any other row or binding past 72 dp, one tick | Lift to run it, or move back |
| Launch failed | Snackbar "{App} is no longer available" | Dismisses itself |
| Rail selection near the end of a short list | The column is padded to reach the landing line (rule 15) | None needed |
| Folded or resized window during a touch | The arbiter resets (rule 48) | The next touch starts clean |

## 4. Settings

The settings spec owns each setting's screen. The default here wins over any draft there.

| Setting | Where | Default |
|---|---|---|
| Show alphabet rail | Settings > Alphabet rail | On |
| Show letters on Home | Settings > Alphabet rail | On |
| Position: Left, Right | Settings > Alphabet rail | Right |
| Letter size | Settings > Alphabet rail | 14 sp (10–24 sp) |
| Letter spacing | Settings > Alphabet rail | 15 % (0–100 %) |
| Haptic feedback (one tick for each letter) | Settings > Alphabet rail | On |
| Show favorite names | Settings > Home screen | On |

In 1.0 there is no setting for the landing line or the size of the wave: these are tuned once. (Research: both Grace and Victoria expose raw physics values, and these became a support burden.)

## 5. Accessibility

- **Rail as a slider.** The rail is one control for TalkBack, named "Alphabet rail".
    - It exposes a range from the first to the last entry, the current entry as its state ("C, section 4 of 12"), and a set-progress action.
    - So swiping up or down with TalkBack, or the volume-key adjust, moves one entry at a time and opens the list there.
    - The state is announced once after the value changes. It is never announced while a finger scrubs, so announcements cannot flood during a scrub.
- **Jump actions.** The rail also offers the custom actions "Previous section", "Next section", "First section", "Last section" and "Home". There is no named jump to each letter; the headings below cover it.
- **Headings.** Every section header is a heading, so heading navigation in TalkBack steps through the full A–Z list without the rail. "#" is read as "Numbers and symbols" (app index spec).
- **No gesture is the only way.**
    - Home has a custom accessibility action "Open app list", which scrolls the column to the first section.
    - Every row has the custom actions "Open", "App options" (the long-press) and "Notifications and shortcuts" (the row swipe).
    - To return to the favorites, use Back, Home or the home entry on the rail.
- **Switch Access** reaches the same actions. Rows and the rail are focusable and have targets of 48 dp or larger (the strip is at least 48 dp wide and as tall as the rail).
- **Large text.** At 200 % font scale, rows wrap labels, headers wrap, the bubble grows with the text, and no label is cut. Rail glyphs stop growing at 1.05 times (rule 22) so the rail still fits. This is acceptable because the bubble and the accessibility state carry the full-size text.
- **Reduced motion.** When the system's animation scale is 0 (or "remove animations" is on):
    - immediate changes replace the wave, spring and fades;
    - the bubble appears without a scale;
    - the mask applies and lifts at once;
    - the list appears and closes without a fade, and home comes back without settling;
    - the selected glyph is still bold, still has raised opacity and still ticks.
- **Color.** The selected entry is never shown by color alone: it is bold and offset.
    - The contrast of glyphs and rows on the wallpaper follows the on-wallpaper roles.
    - Rail glyphs also have a subtle drop shadow (maintainer polish, 2026-12-13) so they stay legible where a bright area of the wallpaper crosses the strip. The strip itself still has no background.
    - The shadow is the opposite of the letters (light under dark ones). It goes away while the app list lies under the rail, as it does for the rows.
- **Right to left.** The thumb side is physical. Text inside rows follows the script direction. The rail's position does not move with layout direction.
- **Keyboard and D-pad.** The rail is focusable.
    - Up and Down move the selection by one entry, Page Up and Page Down by five, Home and End to the ends.
    - Escape or Back returns the column to rest.
    - Arrow keys move between rows. Enter opens. The context-menu key, Shift+F10 and Shift+Enter request the Row popup.
- **Back.** Predictive back is supported while the column is away from rest.
    - Dragging back fades the open list and its scrim in place and never scrolls the column (rule 44a).
    - A confirmed gesture continues from the faded state, without a flash back to full opacity, and closes as rule 9 says.
    - With the list closed, the preview shows nothing, and the column returns to rest once the gesture is confirmed.

## 6. Platform notes

| Need | Public API | API level |
|---|---|---|
| Launch an app with a source rectangle | `LauncherApps.startMainActivity(ComponentName, UserHandle, Rect, Bundle)` | 21 |
| Open the app's settings page | `LauncherApps.startAppDetailsActivity` | 21 |
| Keep the strip out of the back gesture | `View.setSystemGestureExclusionRects`, in Compose `Modifier.systemGestureExclusion` | 29 |
| Where the system gestures are | `WindowInsets.Type.systemGestures()`, `mandatorySystemGestures()` (home and recents gestures at the bottom, which cannot be excluded) | 29 |
| Haptic tick per section | `View.performHapticFeedback` with `HapticFeedbackConstants.SEGMENT_TICK` and `SEGMENT_FREQUENT_TICK`; `CLOCK_TICK` (letters) and `CONTEXT_CLICK` (ends) below 34 | 34, 21 |
| Animation scale | `Settings.Global.ANIMATOR_DURATION_SCALE` | 17 |
| Touch slop and long-press time | `ViewConfiguration` | 1 |
| Spring motion | `MaterialTheme.motionScheme` (`fastSpatialSpec`, `fastEffectsSpec`) in Material 3 1.5.0 | n/a |
| Back | `BackHandler` / predictive back, registered only while the column is away from rest | 33 |

**The gesture-exclusion limit.** The API reference for `View.setSystemGestureExclusionRects` says that the system takes into account at most **200 dp** of the vertical extent of exclusion rectangles. It also says that "the limit does not apply while the navigation bar is stickily hidden, nor to the input method and home activity". The reference page for gesture navigation says that the back gesture is an inward swipe from either edge, and that the home and quick-switch gestures at the bottom cannot be excluded. Consequences:

- **What the system source does.** This was read in the AOSP `DisplayContent.calculateSystemGestureExclusion` on 2026-12-12. The public reference states only the 200 dp figure, so this is not a documented guarantee.
    - The limit is counted separately for the left and the right edge, in the window order from top to bottom. So every window above us uses up part of the same 200 dp.
    - The rectangles of a window are consumed from the bottom up. A rectangle that does not fit is cut so that its **bottom** part survives.
    - A window is exempt when the system has typed its activity as a home activity. `ActivityRecord.setActivityType` does this when the activity is created from an intent whose action is MAIN with the single category HOME, and the system starts it.
    - An activity created by a launcher-icon intent, or started by DastLauncher with an explicit component, is not typed as home. That is why the home activity has no launcher category (settings spec rule 69).
- **Decision:** the rail registers one exclusion rectangle for its whole strip. It registers none while Back has something to close (rule 54), while the rail is hidden, or while the system-gesture inset on the thumb side is zero (three-button navigation). The exemption was confirmed on a phone with Android 14 on 2026-12-22: Back did not take a pull from the upper half of the rail across the whole screen. Where the limit applies, the system drops the excess from the top, and the arbiter handles a lost touch as a cancel (rule 44).
- Exclusion rectangles are registered only for the strip on the thumb side, never for the other edge. No rectangle is registered while the rail is faded out (rule 37).
- The bottom of the rail stays above the bottom system-gesture inset, because exclusion cannot protect that area.
- Gesture and three-button navigation are both supported. With three-button navigation the rectangles do nothing.

**Not confirmed in official documentation** (to check on the maintainer's phone, PixelOS on Android 14 with gesture navigation, and on the Android 17 emulator):

- That the "home activity" exemption applies on the maintainer's PixelOS build and on the Android 17 emulator. The source says that it depends on the activity's type, not on holding the role (see above). The type is visible in `dumpsys activity activities`.
- How a vendor's back-gesture sensitivity setting changes the width that the system treats as the back region, and whether our default strip width of 48 dp always covers it.
- That `SEGMENT_TICK` feels different from `SEGMENT_FREQUENT_TICK` on the vibration motor of the Poco X3 Pro.

## 7. Data

- **Memory only:** the column's scroll position, the rail's selection and the arbiter's state. Nothing is restored after the process dies; Home starts with the column at rest.
- **Settings:** the settings in section 4. A backup export includes them (settings spec rule 44).
- **Database:** nothing in this spec. Favorite order, folders and renames belong to the favorites storage and the app index.

## 8. Acceptance criteria

State machines (unit tests, no device):

1. Rail state machine: touch-down on any entry selects it and emits one tick. Moving within an entry emits nothing. Crossing a boundary by less than 20 % of a pitch does not change the selection, and crossing it by more does, in both directions. A jump over several entries changes the selection once. Above the first and below the last entry, the selection stays on that entry.
2. Rail state machine: ticks on the first and last entry are the stronger kind. With ticks turned off, none are emitted, but selection changes still are.
3. Rail state machine with "lifting over an app opens it" on: moving 72 dp or more inward starts choosing an app, moving back to under 48 dp stops it, and 60 dp does neither (hysteresis). Lifting while choosing reports "launch the highlighted row". With the setting off, it never starts choosing.
4. Rail state machine: cancel returns to idle and reports a cancel, never a release. A second finger changes nothing.
5. Touch arbiter: a touch that lands in the strip is owned by the rail at once; movement in any direction leaves the owner as it was; moving out of the strip leaves the owner as it was. On a row in the zone at the other edge, a tap, a long press, and a sideways swipe go to the row, and a slide up or down goes to the rail without a click or a long press (rule 23).
6. Touch arbiter, movement beyond the slop:
    - On a row, a vertical movement makes the column the owner and nothing else. The exceptions are two movements with the column at rest: downward, and upward when the column cannot scroll up. They have no owner here and pass to the gestures spec.
    - A horizontal movement in a direction whose row-swipe binding is not Nothing makes the row the owner of a swipe in that direction, with either thumb side.
    - A horizontal movement in a direction bound to Nothing, and any horizontal movement on empty space, has no owner here.
    - A horizontal-to-vertical ratio of 1.4:1 is vertical, and 1.6:1 is horizontal.
7. Touch arbiter: lifting before the slop and before the long-press time is a tap and emits nothing. The long-press time passing on a row emits one long-press request, and a later movement does not make the list the owner. A favorite row behaves the same way. Dragging works only in reorder mode (rule 43a).
8. Touch arbiter: a row swipe emits armed at 72 dp and disarmed when moving back below it. On lifting, it emits a commit when armed and a cancel when not. A cancel from the system emits cancel only.
9. Touch arbiter: a cancel from any owner returns to idle without commit, launch or open. A second finger is ignored. The first finger lifting ends the gesture. A reset cancels the owner.

9a. Touch arbiter: a touch on the strip inside the back region emits nothing on touch-down, on a sideways move or on a cancel. A move along the letters, a lift or 100 ms of rest hands it to the rail. A finger that leans sideways waits until the long-press time.

10. Column positioning state machine: touch-down on a letter with the column at rest goes to scrubbing. Release goes to parked. The favorites entry goes to at rest. Cancel returns to the state before touch-down (including from rest). Back and Home return to at rest. Opening the list from the accessibility action parks at the first section.
11. Gesture exclusion planner: the whole strip is returned. Nothing is returned while the rail is hidden, for an empty strip or without a gesture inset. The thumb side picks the left or the right edge.
12. Wave and bubble: the wave peaks at the finger's height, is symmetric, falls off on σ = 0.30 × the rail's height, starts at 25 % of the safe width and grows with the finger up to the room the bubble needs at the far edge; no letter changes its height on touch-down or during a scrub while the finger is level with the rail; past either end the rail follows the finger, but never past the status bar or the navigation inset; a lift or a cancel brings every letter back to its resting height; the rail in the widget picker never moves; letters rest at 65 % opacity; the bubble rests beside the peak and is never cut off; bubble dodge: an edge distance past the deepest peak plus the letter gap engages, returning one bubble diameter short of that disengages, with one bubble diameter of hysteresis, on both thumb sides, resetting on lift.
13. Rail layout:
    - at 100 % spacing, the rail fills the height from the status bar to the button for any entry count that does not reach 48 dp, and 10 entries get 48 dp and sit at the bottom limit (rule 21);
    - less spacing moves only the upper end;
    - at 0 % no two letters touch;
    - with more entries than fit, every spacing gives the same full rail;
    - a full ★ A–Z # rail on a 360 × 780 dp or 393 × 852 dp phone in portrait draws every glyph, and so does the same rail at 200 % font scale, in landscape and in split screen, with no glyph taller than its slot.

13a. Rail entries: only letter sections that exist have a letter entry. The first entry is the favorites star. "#" is drawn as "#" when that section exists (and is absent when it does not). The last entry is always the Settings gear. Jumping to the Settings entry lands the Settings heading on the landing line. Tapping the Settings row opens launcher settings.

13b. Haptic tick: one tick per change of selection and none for repeated reports of the same entry. The dedupe is cleared when the finger lifts.

13c. Home metrics: the top line is 4 dp under the header's measured bottom (rule 3). At rest the column holds no list.

Compose tests (JVM, Robolectric):

14. The rail exposes one node with a range from 0 to the last entry, a state description that names the current entry, a set-progress action that moves the selection, and the custom actions in section 5.
15. Setting progress to an entry reports a selection and a release. Setting it to the favorites entry reports a release on the favorites entry.
16. The list shows a header node marked as a heading for every section, and each row has the "Open", "App options" and "Notifications and shortcuts" actions.
17. With thumb side Left, the rail strip is at the left edge and the rail's exclusion rectangle is on the left; with Right, on the right. The rectangle is there only with home at rest: it goes when the list, search or any overlay opens, comes back when they close, and follows a rotation. Rows, headers and the glance header are left-aligned with the same start margin in both (with Left, after the strip).
18. A simulated touch-down on a letter moves the column to that section before the touch is lifted. A lift keeps it there. Lifting on the favorites entry leaves the column at rest.
19. A simulated scrub keeps the selected section at full opacity and every other row above 0 and under 1. After the lift, all of them return to 1, at once under reduced motion.

19a. A predictive back in the open list, at any progress and after a cancel, leaves every row and the current entry where they were. A confirmed one closes the list.

20. Previews exist for every composable.

Scripted scenarios on a phone or emulator (maintainer checks, not automated in this change):

21. Set as home. Touch "C": the list is at C in the first frame. Each letter change ticks. Lift and the list stays. Back returns to home.
22. With gesture navigation on (the phone is switched to it first), scrub from the top to the bottom of the rail along the thumb edge: no back navigation happens with the home role held. In the open list, a horizontal swipe from the very edge at the height of the letters goes back to home and leaves no letter jump behind. A tap on a letter and a vertical scrub still move the list. Check that `adb shell dumpsys activity activities` shows the home activity typed as home. On a build without the home role, the system may take a scrub that starts in the lower part of the rail; it then ends cleanly, with the list as it was.
23. Swipe an app row sideways past 32 dp without lifting: the Row popup grows out of the row and home stays bright. Move back: it folds into the row, and lifting leaves nothing open. Swipe a folder row 40 dp and lift: it springs back and nothing opens.
24. Long-press a row: the App sheet opens. Lifting does not scroll the list.
25. Launch an app from the favorites and from the list part of the column: the launch animates from the icon, and the column does not move while it runs.
26. Set thumb side Left: the rail, the bubble and the wave mirror, the rows stay left-aligned after the strip, and the list position is kept.
27. TalkBack: the rail is announced as an adjustable control. Swiping up moves one section and opens the list. Heading navigation steps letter by letter. "Open app list" is offered on Home.
28. 200 % font scale, dark theme, RTL language: no label is cut, the rail still fits with all 29 entries of a Latin alphabet, and the rail stays on the thumb edge.
29. System animation scale 0: the wave and the bubble jump into place without a spring and nothing fades. Every gesture still works.
30. With the rail covering the full A to Z, scrubbing from the top to the bottom is one gesture and every section can be selected.
31. Layout, with 20 favorites and 100 apps:
    - the column's top line is 4 dp under the header's measured bottom (rule 3);
    - the first favorite sits on it at rest, with the header above it;
    - no section header or list row is visible at rest, and the rail glyphs are visible at rest by default;
    - touching the rail opens the list behind the scrim, and Back, Home or scrolling it back to the start closes it;
    - with the header taller than the space above the top line (200 % font), the column starts below it and nothing overlaps;
    - rows show a 40 dp icon at the left and the label to the right of it in title medium, on a 56 dp pitch; a letter heading in the list is 40 dp high.
32. On a phone: with the column scrolled deep into the list, Home and Back each return it to rest. With it at rest they do not. A launched app does not make the column jump before the launch animation ends.
33. Live Home motion: the overscroll curve is monotonic, soft and saturates at 96 dp, rejects negative and non-finite input, and the header moves up to 8 dp less. Search progress clamps to 0–1 and commits at the 0.42 threshold, or on a 900 dp/s flick past 0.30. Home lifts, scales and fades while Search enters from below. The state resets cleanly on cancel and close.
34. Compose motion: dragging down on Home moves it clearly below rest, and releasing returns it to zero. A partial upward drag lifts Home, and returning the finger lowers it again. Leaving the app list keeps the Home rest layer mounted with semantics hidden, starts the drop from a negative `translationY` and settles at rest. Reduced motion skips the drop immediately.
35. Search keyboard timing: while a drag preview is mounted, the Search screen is visible with keyboard input disabled. The keyboard is enabled only after the commit settles.
36. On `ACTION_SCREEN_OFF` while the app list is open, the column closes to rest without starting the drop animation. On wake Home is already settled, and `onResume` does not replay the drop.

## 9. Out of scope for 1.0

- Free movement of the rail past its ends.
- Arming a close action by dragging off the ends.
- Holding to walk through a letter's apps.
- A rail that recenters itself.
- A color ribbon sort.
- A rail drawn on both edges at once.
- A landing line set by the user.
- Wave and bubble styles.
- A favorites pseudo-section in the list.
- The double-tap or swipe actions on empty space (gestures spec).
- The wave drawn for the work and private entries.

### Not built yet

- A switch in Settings that lets lifting over an app open it (rule 34).
- A switch that hides the app icons.

## 10. Open questions

1. **200 dp limit and the home activity.** Resolved on 2026-12-22: the exemption holds on a phone with Android 14, so the whole strip is excluded (rules 54 and 55).
2. **The landing line at the column's top line (settled).** The top line is 4 dp under the header's measured bottom (rule 3; maintainer decision, 2026-12-14). It replaces the earlier guess of a third of the height from design brief section 1. It stays a layout constant, not a setting (rule 15).
3. **Row swipe direction (settled).** The swipe runs toward the thumb edge, matching [app-popup.md](app-popup.md) and [gestures.md](gestures.md). Since 2026-12-14, the swipe toward the middle also opens the Row popup by default. The back gesture cannot take it: the touch on a row cannot start inside the strip (rule 6), and the strip is the exclusion rectangle (section 6). This is kept here so that the earlier objection to this direction stays on record.
4. **Choosing an app by lifting over it.** Off by default. Recommended: keep it off in the first release and decide on a default after the maintainer's trial.
5. **Rail thinning.** Settled (2026-12-20, revised with the letter size on 2026-12-24): every entry draws its glyph while the pitch is at least 14 dp, which holds for ★ A–Z # ⚙ on any phone in portrait. Below that, dots replace letters (rule 22). Glyphs follow the font scale only up to 1.05 times, so a large system font never thins the rail.
6. **Row swipe numbers (settled).** The numbers are rules 41 and 42 here: 1.5:1 horizontal bias, 1:1 following, armed at 72 dp. [gestures.md](gestures.md) rule 8 now defers to them, so the earlier figures of 2:1, 24 dp and 56 dp are gone. They are `ArbiterConfig` values (`horizontalBias`, `swipeArmDistance`, `thumbSide`), so a later change touches only the defaults.
