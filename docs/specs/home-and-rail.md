# Home, app list and alphabet rail

Functional spec for milestone M3. It follows the template and vocabulary in [README.md](README.md). Sources: [the plan](../PLAN.md) sections 1, 4 and 5, the notes on Niagara, Pixel Launcher, Grace, Victoria, openLauncher, Cyclauncher and open-niagara in [research/](../research/), the specs for the [app index](app-index-and-profiles.md), [glance header](glance-header.md) and [settings](settings-backup-onboarding.md), and official Android documentation (section 6). The behaviour is described in our own words; values are our own.

## 1. Purpose

Home is one surface over the wallpaper: empty wallpaper at the top, then the glance header sitting directly above the favourites, and one continuous column that holds the user's favourites first and, below the fold, every app. Rows are left-aligned with a generous start margin, for left- and right-handed use alike; the thumb side moves only the rail. The rail on the thumb edge reaches any app in one continuous gesture: touch a letter and the screen shows only that section, slide to scrub through sections with a haptic tick for each, lift, and the column stays where it is. Every touch on Home has exactly one owner at a time, so scrolling, scrubbing, swiping a row and the system back gesture never fight. Every gesture has a button-free, gesture-free alternative for TalkBack and Switch Access users.

## 2. Behaviour

### 2.1 Layout of Home

1. Home is one surface in one window. It has, from the top: the status-bar inset with bare wallpaper, empty wallpaper, the **header zone** (the glance header, which sits directly above the first favourite) and the **column**: one vertical scrolling list that holds the favourites first and then the whole app list, in a single scrolling surface. The column is **at rest** when it is scrolled to its start, with the first favourite at the **top line** (rule 3). At rest only the header, the favourites and the action button are on screen; the app list is not part of the column until it opens behind the solid scrim, from the rail strip or a jump (design brief sections 1 and 5). The rail is drawn over the column; its glyphs show at rest by default (maintainer decision, 2026-12-13, reversing the earlier hidden-at-rest default). With "Show alphabet on home" off they are hidden at rest until the list opens.
2. **Choice:** favourites and the app list are one continuous column, as in Niagara, not two layers. Decided by the maintainer on 2026-12-12; it replaces the earlier two-layer model with bottom-anchored favourites. Reason: "up from the favourites is the list" is one gesture and one scroll surface, so there is no layer swap, no cross-fade and no second state for the rail to manage; its job is only to move the column. The cost is that favourites scroll out of reach when the list is scrolled; the first favourite's place stays fixed at the column's top line, because favourites come first and do not depend on the list's length, and Home, Back and the rail's home entry bring the column back to rest (rules 9 and 32).
3. The column's **top line** (where its first item starts at rest) is 16 dp under the header's measured bottom, whatever the header holds (a one-line or two-line clock, the date, the slot, any font scale), so home stacks from the header down with no reserved gap (maintainer decision, 2026-12-14, replacing the fixed line a third of the way down). With the header's own 4 dp bottom paddings and a row's 8 dp of air above its icon, the free space the eye sees between the last header line and the first icon is 32 dp, inside the design brief's 28–40 dp. An empty slot above the favourites (setup cards, media card, widget) takes no height and no padding. **Choice reason:** at 32 dp under the measured bottom, plus a setup-card padding drawn with no card, the visible gap measured 69 dp on a phone (polish audit, 2026-12-15). The header starts 32 dp under the status-bar inset (design brief section 1). It is left-aligned with the rows (rule 6) and, like the column, is the same for both thumb sides. It is a reserved slot: until the glance work lands it is empty and takes no height. Everything above the header is bare wallpaper: no title, no bar and nothing in the status-bar inset. The header scrolls away with the column (it is a layer above the first favourite, moved by the column's scroll), and it is hidden while the rail scrubs (rule 31).
   **Moved block:** "Move clock & favourites" in the glance menu moves the header and the content under it together (the top line moves with them), so the column, the landing line (rule 15) and the rail (rule 21) follow. A bar between the header and the favourites holds a reset button and a drag handle; a tap outside it or Back leaves. The handle also answers the arrow keys and the "Move up", "Move down" and "Done" accessibility actions. The header can go up to 4 dp under the status bar and down to 38 % of the window height, or less where the favourites would lose their last two rows. The offset is stored in dp and narrowed to the current window when shown.
4. Favourites are rows in the user's manual order at the start of the column. The first favourite's top edge is at the top line. Before the first favourite the column may hold the media card ([notifications-and-media.md](notifications-and-media.md) rule 27) and the inline widget ([widgets.md](widgets.md) rule 2); each takes no height when absent. Adding a favourite adds a row at the end of the block and moves the list below it down; nothing above it moves. The app list follows the last favourite after a gap of at least 24 dp that is also large enough to keep the first section's header below the window's bottom edge at rest (rule 13); there is no divider and no heading for the favourites. With no favourites the list starts at the top line, after the line of text of the state table, because an empty home would give no way to the apps.
5. A row is 56 dp tall (the row pitch; taller when the label wraps), shows the icon (40 dp, circle) at its start and the label right of it in the title-medium style (15 sp in the bundled faces, 16 sp in the system font), never a display size (each can be switched off in settings, but not both), and wraps the label onto a second line instead of cutting it. Rows have no cards, no dividers on home and no elevation. Tapping anywhere on the row opens the app.
6. **Choice:** rows, section headers, the header slot and the "No favourites" line are **left-aligned** with a start margin of 24 dp, by physical edge, for both thumb sides. Text is left-aligned in left-to-right scripts and follows its script inside the row. The thumb side moves only the rail. **Choice reason:** the reference experience reads as one left-aligned block whichever hand holds the phone, and it keeps the labels where the eye starts; only the rail has to be near the thumb. The rail strip's width is kept free on the thumb side: with the rail on the right, the rows end at the strip; with the rail on the left, the rows start 8 dp after the strip, so the start margin there is the strip width plus 8 dp, because a row must never be under the strip.
7. The column scrolls as a whole, from the favourites through to the last app. The column spans the window from the status-bar inset to the bottom inset plus the action button's 88 dp zone; rows that scroll up to that edge fade out over their top 16 dp instead of being cut off hard; with reduced motion the fade is a plain clip there.
8. Nothing swaps. Selecting a section on the rail moves the column to it without an animated scroll, so the section is at the landing line (rule 15) in the first frame after touch-down. Returning to rest (rules 9 and 32) scrolls the column to its start with the expressive fast spatial spring. With reduced motion the move is immediate.
9. Pressing Home while the column is away from rest returns it to rest. Pressing Home while it is at rest runs the "Home pressed while home" binding of the [gestures spec](gestures.md) rule 13. Pressing Back while the column is away from rest returns it to rest; Back is registered only while the column is away from rest, never by home at rest (PLAN section 4, Motion).
10. When Home is stopped (another app comes to the front), the next time it is shown the column is at rest. The scroll position is not remembered.
11. After an app is launched from anywhere in the column, the column stays where it is while the launch animation runs; it returns to rest only when Home is stopped (rule 10). This prevents a jump behind the launch animation.
12. **Choice:** a folder is a favourites row, and it opens the **Folder sheet** ([app-popup.md](app-popup.md) rule 35) instead of expanding inline in the column: one folder at a time, closing after a launch. Reason: a sheet keeps every member within thumb reach wherever the row sits, and folder behaviour stays in one spec. A folder with no visible member is not shown (it stays stored); a folder with exactly one visible member is still shown as a folder, so the user's arrangement never changes silently. This answers rule 19 of the app index spec. [folders.md](folders.md) says what home draws and does.

### 2.2 The app list

13. The app list is the part of the column after the favourites: one run of section headers and app rows, in the order and sections the app index gives (app index spec rules 20–27). A header is plain text, no pill, announced as a heading. **The list is not visible at rest:** the first section's header starts at or below the window's bottom edge, so no letter or app of the list peeks under the favourites. Scrolling the column up reveals it.
14. The column fills the window from the status-bar inset to the bottom inset plus the action button's zone; its content starts at the top line. Rows and headers follow rule 6. The strip width is kept free on the thumb side.
15. **Landing line:** when a section is selected, its header is placed with its top edge at the column's top line (rule 3), the place of the first favourite at rest. Spare space is added after the last row so that the last section can also reach the landing line. The landing line is a layout constant in 1.0, not a setting.
16. Rows in the app list open the app with the same source-bounds launch as favourites (rule 50). Favourites and list rows have the same long-press and swipe, both under the touch rules in 2.5.
17. A section with no visible entries is absent from the list and the rail (app index spec rule 36).

### 2.3 The alphabet rail

**Entries**

18. The rail lists, from top to bottom: a **favourites entry** drawn as a star glyph (it jumps back to the favourites, at rest), then one entry per section that has at least one visible entry, in the list's order, then the "#" section, if it exists, drawn as a small circle glyph, then a **Settings entry** drawn as a gear glyph (always present; last). Scrubbing or tapping the gear jumps to the terminal Settings section of the column and lifting leaves it parked there, as for every other section. The Settings section is assembled only in home: a plain "Settings" / "Nastavení" heading (Niagara-style; not the favourites' no-heading precedent) and one row that looks like a normal app row (gear icon tile + the same short label). It is not an app-index entry, not in search, backup or favourites, not draggable, not dismissible and not counted in the favourites cap. The short home label stays "Settings" / "Nastavení"; search keeps the longer "DastLauncher settings" name so hits stay distinct. Sections that do not exist have no letter entry, so the rail is as long as the user's own alphabet plus the fixed favourites and Settings ends, not the full alphabet. Entries for the work apps row and for the private space are added by the profile work and sit after "#" and before Settings; this spec reserves their place.
19. The rail can be hidden with the "Show the rail" switch in Settings > Home (settings spec rule 35); hidden, the column keeps scrolling and the "Open app list" action stays. While the index is loading, the rail is drawn at low emphasis and does not respond; when the index fails, the rail is hidden.
20. Czech has up to 33 entries (Č, Ch, Ř, Š and Ž are sections of their own, app index spec rules 22 and 27). The rail must fit them (rules 21 and 22).

**Geometry**

21. The rail is a column of equal slots. It spans from the column's top line (the first favourite's top edge) down to 16 dp above the bottom system-gesture inset, so it lines up with the favourites block rather than the whole screen. Slot height ("pitch") is that span divided by the entry count, limited to 14–24 dp; with few entries the slots stay at 24 dp and the rail is anchored at the bottom limit, in the thumb zone above the action button (maintainer decision, 2026-12-13: the 40 dp top-anchored span read too sparse), and with so many that the minimum applies, the rail likewise grows upward from the bottom limit. Glyphs are evenly spaced and large-ish, 18 sp for letters, in the label style.
22. When the pitch is under 18 dp (times the font scale, up to 1.3), only every second entry draws its glyph, and the ones between draw a dot. Every entry stays selectable. The glyph size follows the system font scale only up to 1.3 times; the bubble (rule 28) shows the entry at the full font scale.
23. The **touch strip** is the rail's touch area: it is as tall as the rail column plus half a pitch above and below, and as wide as the touch strip setting (default 48 dp, from 40 to 96 dp), flush against the thumb edge. It is transparent: the rail has no background, scrim or container. Glyphs are centred 24 dp from the edge, inside the strip. The strip is wider than the drawn glyphs on purpose: nothing about the target depends on hitting a glyph.
24. The strip is mirrored with thumb side (rule 38). It is not mirrored by layout direction.

**Selection and scrubbing**

25. **Touch-down selects.** The entry under the finger is selected on the first touch, with no delay and no long-press. The column shows that section in the first frame after touch-down. A tap on a letter without moving therefore moves the column to that letter, and lifting leaves it there.
26. The finger's vertical position maps linearly onto the entries. To stop flicker near the boundary between two entries, the selection changes only when the finger is more than 20 % of a pitch past the boundary. A jump over more than one entry changes the selection at once.
27. Above the first entry and below the last, the selection stays on that entry. The rail does not drift or slide in 1.0.
28. **Letter bubble:** while the finger is down, a bubble shows the selected entry in the `primaryContainer` and `onPrimaryContainer` roles, at least 56 dp across, growing with the font scale. It is round, sits inward of the wave's peak by 16 dp, 48 dp above the finger, and is kept inside the window and inside the vertical span of the rail. So it is never under the thumb, which comes from the edge and below.
29. **Wave:** while the finger is down, glyphs near the finger bow out sideways, away from the edge, in a smooth wave: they shift inward on a Gaussian curve centred on the finger's height, with a standard deviation of 1.5 pitches. The peak shift is 20 dp plus 0.4 times how far the finger is from the screen edge beyond 24 dp, at most 56 dp. Glyphs are never scaled. Glyphs rise from 72 % opacity at rest to full opacity at the peak, and the selected glyph is also bold, so the selection is not shown by motion alone. The wave grows and settles with the expressive fast spatial spring.
30. **Haptics:** every change of selection, including the first one on touch-down, gives one tick. Entries at the ends of the rail (the favourites star and "#") give a stronger tick than letters. The tick uses the platform segment tick on Android 14 and later, and a clock tick for letters and a context click for the ends below that. It follows the system touch-feedback setting. The settings switch "Haptic tick per letter" turns the tick off.
31. **Only the scrubbed section while scrubbing:** with "Show only the current letter while scrubbing" on (the default), while the finger is down the content area shows only the selected section: its letter as a small header and its apps as rows, at the place of the favourites (the top line). The favourites, the header slot (the clock) and the not-home card are hidden; other rows keep their height, are invisible and cannot be touched, and the list cannot scroll. When the finger lifts, the section stays on screen, the other rows fade in with the expressive fast effects spec and the list stays where it is, with no jump; the header slot stays hidden while the column is not at rest. With reduced motion every change is immediate. With the setting off, nothing is hidden, and the list still jumps to the landing line.
32. **The favourites entry:** while it is selected, the column is at rest (favourites at the top line), positioned in the first frame, behind the rail. Moving to a letter moves the column to that section. Lifting on the favourites entry leaves the column at rest, and the header comes back. If the touch began with the column at rest, lifting on a letter leaves the column at that section.
33. **Release on a letter:** the column stays parked at the section, the mask fades away (rule 31) and normal scrolling returns.
34. **Release over an app (off by default):** with "Lifting over an app opens it" on, moving the finger more than 72 dp inward from the strip's inner edge switches the gesture from choosing a section to choosing an app. The rail stays on the last letter, the row under the finger is highlighted and a tick marks each row change. The gesture switches back when the finger is less than 48 dp from the strip's inner edge. Lifting over a highlighted row opens that app. Lifting over nothing leaves the list where it is. With the setting off, moving inward does nothing except deepen the wave.
35. **Cancel:** if the system takes the gesture away (a back gesture, a notification shade, a phone call), the rail returns to its rest state and the column returns to the position it had before the touch began. No app is opened.
36. The rail has no double-tap action. A double-tap that locks the screen belongs to empty space (gestures spec), and the rail never waits to see whether a second tap comes.
37. The rail fades out while an overlay (App sheet, Row popup, search) is open and does not take touches while it is faded.

### 2.4 Mirroring

38. **Thumb side** (settings spec rule 39) is Right or Left and is a physical edge. Left mirrors the rail only: the rail strip and glyphs, the wave direction, the letter bubble, the start margin that keeps rows clear of the strip (rule 6) and the direction of the row swipe (rule 46). Rows, headers and the glance header stay left-aligned. Changing it takes effect live, including during a scrub, without losing the list position.

### 2.5 Touch ownership (the home touch arbiter)

Every touch has one owner from the moment it lands until the last finger lifts. The owner never changes during a gesture. The arbiter is a state machine; this section is its contract.

39. **Touch targets.** On touch-down, the point is classified as **Rail** (inside the strip), **Row** (over an app row in the column) or **Other** (anything else: bare wallpaper in the header zone, or a gap in the column). The classification never changes during the gesture.
40. **Rail target:** the rail owns the touch at once, with no waiting for movement. The strip is excluded from the system back gesture (section 6), which is why waiting is not needed. The list does not scroll, and no row sees the touch.
41. **Row or Other target:** the touch is undecided until the finger moves more than the platform touch slop or the long-press time passes (platform default, 400 ms) or the finger lifts.
    - Lifting while undecided is a tap. The arbiter takes no action; the row's own click opens the app.
    - Moving more than the slop decides by direction. The movement is horizontal when its horizontal part exceeds 1.5 times its vertical part, otherwise vertical.
    - Vertical movement that begins on a Row, or on Other inside the column's area, makes the column the owner. It scrolls as normal. The one exception is downward movement while the column is at rest: there is nothing to scroll, so the touch passes to the gestures spec (swipe down).
    - Vertical movement that begins on Other in the header zone has no owner here: it belongs to the gestures spec (swipe up and down).
    - Horizontal movement on a Row makes the row the owner of a **swipe** in that direction when the gestures spec binds the direction to something other than Nothing (rule 8 there; both directions are bound by default). Horizontal movement in a direction bound to Nothing, and any horizontal movement on Other, has no owner here: nothing reacts and the touch is ignored until it lifts, or the widget page takes it.
    - The long-press time passing without movement on a Row makes the row the owner of a **long-press**.
42. **Row swipe:** the row follows the finger 1:1 toward the edge the swipe started for. At 72 dp it is *armed* with one tick, and moving back below 72 dp disarms it. Lifting while armed springs the row back and runs that direction's binding, by default the **Row popup** for that row, which grows out of the row ([app-popup.md](app-popup.md) rule 54); lifting while disarmed springs the row back and asks for nothing. Motion is suppressed with reduced motion: the row stays still, and the arming tick and the popup opening on release are the feedback.
43. **Row long-press:** at the long-press time the row asks for the **App sheet**, with one tick. The touch stays owned by the row until it lifts, so a long-press never turns into a scroll.
43a. **Favourite drag reorder:** a long-press on a favourite row (an app row or a folder row) arms a drag instead of asking at once. Lifting while the finger is still within the touch slop asks for the App sheet, or opens the folder, as rule 43 does. Moving vertically beyond the slop drags the row: it follows the finger, the siblings between its start and its landing slot take the vacated place, and lifting commits the new order in one write through the favourites storage; a system cancel restores the original order and writes nothing. The drag direction is the column's own for both thumb sides (rule 38 mirrors only the horizontal swipe), and a sideways move after arming does not start it. Rows in the app list keep rule 43. Every favourite row also offers "Move up" and "Move down" accessibility actions, which commit the same one-step move without any gesture.
44. **Back gesture.** Touches that start in the strip are excluded from the back gesture within the platform's limit (section 6). Back gestures from the other edge, or from the strip outside its excluded range, are not ours: when the system takes the touch, the arbiter receives a cancel and every owner cancels with no side effect (rules 35, 42 and 43 mean nothing opens, nothing is launched, the row springs back).
45. **More than one finger.** The first finger down owns the gesture. Other fingers are ignored. If the first finger lifts while another is down, the gesture ends and the rest of that finger's touch is ignored.
46. **Row swipe direction.** Each direction has its own binding in [gestures.md](gestures.md): toward the thumb edge (rightward with the thumb side Right) and toward the middle of the screen. Both open the Row popup by default. A direction bound to Nothing is not claimed by the row, so a swipe toward the middle then belongs to the widget page when it is on, and does nothing here when it is off. The directions are physical and do not flip with the language. Rows never extend under the strip (rule 6), so a row swipe starts outside the system back-gesture region on that edge.
47. **Empty space.** Vertical and horizontal swipes that start on Other in the header zone belong to the gestures spec (M7) and have no owner here. The arbiter reserves the state, and the touch is ignored until the gestures work arrives. The one exception is the swipe up on empty space in the header zone while home is at rest: it already opens search, with the gestures spec's recognition (rules 5 and 6 there) and a fixed binding, until M7 makes the binding configurable. A swipe up that starts on a row or in the column scrolls the column while it can still scroll up. With the list closed and the column at its end, as when favourites that overflow a short landscape window have been scrolled up, there is nothing left to scroll, so the swipe up opens search from anywhere, as it does at rest when the favourites fit; the A–Z list still opens only from the rail strip or a jump (rule 1).
48. **Reset.** The arbiter returns to idle, cancelling any owner, when Back or Home returns the column to rest during a touch, when the window loses focus, when the layout changes (rotation, folding, thumb side, strip width) and when an overlay opens.
49. **Positioning state.** The column's state is one of: at rest; scrolled or parked at a section (the user's own scrolling and a released rail selection are the same state); scrubbing a section. Selecting a section moves the column to "scrubbing" for that section, releasing moves it to "parked", the home entry, Back and Home move it to "at rest", and cancel returns it to what it was before the touch. Opening the list from the "Open app list" accessibility action moves to "parked" at the first section.

### 2.6 Launching

50. Tapping a row opens the app's launcher activity in its own profile with the system's launcher API and the row's screen bounds as the source, so the system animates the launch from the row. DastLauncher draws no launch animation of its own (research: custom launch animations are often ignored by the system).
51. If the launch fails because the app has gone, a snackbar says "{App} is no longer available" and the index re-checks that app (app index spec rule 4). Home stays as it was.
52. Suspended, archived and paused apps launch through the same call; the system handles them (app index spec rules 2 and 45).

### 2.7 App sheet and Row popup requests

53. The long-press asks for the **App sheet** and the row swipe asks for the **Row popup** (see vocabulary); decided 2026-12-12, as in Niagara. Their contents belong to the app popup spec. Until that work lands, the first implementation shows one small sheet for both, with "Open", "Add to favourites" or "Remove from favourites", and "App info", so every gesture has a place to go and so favourites can be edited on a phone.

### 2.8 Touch height and shielded height

54. **Touch height is not shielded height.** The strip's touch height (rule 23) is the rail column plus half a pitch above and below, which is up to about 72 % of the usable height plus a pitch. The shielded height, the part of the strip registered as a gesture-exclusion rectangle, is at most 200 dp (section 6). The two are separate numbers. A touch that lands in the strip is the rail's from the first frame (rule 40) whether or not that point is shielded.
55. **The shielded band is bottom-anchored.** When the strip is taller than 200 dp, the shielded part is the lowest 200 dp of the strip, not a band centred on the rest height. Reason: when an app asks for more than the limit, the system keeps the lowest part of what was asked for, so a bottom-anchored band is what the user gets with or without the home-activity exemption, and the behaviour does not change with a condition the app cannot observe. The part of the strip above the band is unshielded: a touch that starts there may be taken by the back gesture when it moves inward, which the arbiter treats as a cancel (rule 44) with no side effect. The band's top edge is not drawn.

## 3. States

| State | What shows | Way out |
|---|---|---|
| Loading (first snapshot not done) | The column with an empty favourites area; rail at low emphasis and not responding | The snapshot completes |
| Error (app index cannot be read) | Centered "Can't read your apps right now" with a Retry button; rail hidden | Retry, or the index recovers by itself |
| No favourites yet | A short line at the top of the column, left-aligned with the rows: "No favourites yet. Long-press an app in the list to add one." The list follows it | Add a favourite; the line disappears |
| All apps hidden | List shows "All apps are hidden" with "Show hidden apps" (app index spec) | The hidden-apps page |
| Scrubbing | Rail wave, bubble; only the scrubbed section, at the favourites' place; favourites and header hidden | Lift or cancel |
| Choosing an app (opt-in) | Bubble stays; row under the finger highlighted | Lift, or move back toward the strip |
| Row swipe armed | Row offset past 72 dp, one tick | Lift to open the Row popup, or move back |
| Launch failed | Snackbar "{App} is no longer available" | Dismisses itself |
| Rail selection near the end of a short list | The column is padded to reach the landing line (rule 15) | None needed |
| Folded or resized window during a touch | The arbiter resets (rule 48) | The next touch starts clean |

## 4. Settings

The owner of each setting's screen is the settings spec; the default here wins over any draft there.

| Setting | Where | Default |
|---|---|---|
| Thumb side: Left, Right | Settings > Home, and the welcome screen | Right |
| Touch strip width | Settings > Home | 48 dp (40–96 dp) |
| Show only the current letter while scrubbing | Settings > Home | On |
| Haptic tick per letter | Settings > Home | On |
| Lifting over an app opens it | Settings > Home | Off |
| Show icons / Show labels | Settings > Appearance | On / On |

There is no setting for the landing line, the wave's size or the pitch in 1.0: these are tuned once. (Research: both Grace and Victoria expose raw physics values and they became a support burden.)

## 5. Accessibility

- **Rail as a slider.** The rail is one control for TalkBack, named "Alphabet rail". It exposes a range from the first to the last entry, the current entry as its state ("C, section 4 of 12"), and a set-progress action, so swiping up or down with TalkBack, or the volume-key adjust, moves one entry at a time and opens the list there. The state is announced once after the value changes; it is never announced while a finger scrubs, so announcements cannot flood while scrubbing.
- **Jump actions.** The rail also offers the custom actions "Previous section", "Next section", "First section", "Last section" and "Home". A named jump to each letter is not offered; the headings below cover it.
- **Headings.** Every section header is a heading, so heading navigation in TalkBack steps through the full A–Z list without the rail. "#" is read as "Numbers and symbols" (app index spec).
- **No gesture is the only way.** Home has a custom accessibility action "Open app list", which scrolls the column to the first section. Every row has custom actions "Open", "App options" (the long-press) and "Notifications and shortcuts" (the row swipe). Returning to the favourites has Back, Home and the home entry on the rail.
- **Switch Access** reaches the same actions. Rows and the rail are focusable and have 48 dp or larger targets (the strip is at least 40 dp wide and as tall as the rail).
- **Large text.** At 200 % font scale, rows wrap labels, headers wrap, the bubble grows with the text, and no label is cut. Rail glyphs stop growing at 1.3 times (rule 22) so the rail still fits, which is acceptable because the bubble and the accessibility state carry the full-size text.
- **Reduced motion.** When the system's animation scale is 0 (or "remove animations" is on), the wave, spring and fades are replaced by immediate changes. The bubble appears without a scale. The mask applies and lifts at once. The selected glyph is still bold, still raised in opacity and still ticks.
- **Colour.** The selected entry is never shown by colour alone: it is bold and offset. Contrast of glyphs and rows on the wallpaper follows the on-wallpaper roles of the plan. Rail glyphs also carry a subtle drop shadow (maintainer polish, 2026-12-13) so they stay legible where a bright area of the wallpaper crosses the strip; the strip itself keeps no background.
- **Right to left.** The thumb side is physical; text inside rows follows script direction; the rail's position does not move with layout direction.
- **Keyboard and D-pad.** The rail is focusable. Up and Down move the selection by one entry, Page Up and Page Down by five, Home and End to the ends; Escape or Back returns the column to rest. Arrow keys move between rows; Enter opens; the context-menu key or Shift+F10 asks for the App sheet, and Shift+Enter asks for the Row popup.
- **Back.** Predictive back is supported while the column is away from rest: dragging back previews the column at rest.

## 6. Platform notes

| Need | Public API | API level |
|---|---|---|
| Launch an app with a source rectangle | `LauncherApps.startMainActivity(ComponentName, UserHandle, Rect, Bundle)` | 21 |
| Open the app's settings page | `LauncherApps.startAppDetailsActivity` | 21 |
| Keep the strip out of the back gesture | `View.setSystemGestureExclusionRects`, in Compose `Modifier.systemGestureExclusion` | 29 |
| Where the system gestures live | `WindowInsets.Type.systemGestures()`, `mandatorySystemGestures()` (home and recents gestures at the bottom, which cannot be excluded) | 29 |
| Haptic tick per section | `View.performHapticFeedback` with `HapticFeedbackConstants.SEGMENT_TICK` and `SEGMENT_FREQUENT_TICK`; `CLOCK_TICK` (letters) and `CONTEXT_CLICK` (ends) below 34 | 34, 21 |
| Animation scale | `Settings.Global.ANIMATOR_DURATION_SCALE` | 17 |
| Touch slop and long-press time | `ViewConfiguration` | 1 |
| Spring motion | `MaterialTheme.motionScheme` (`fastSpatialSpec`, `fastEffectsSpec`) in Material 3 1.5.0 | n/a |
| Back | `BackHandler` / predictive back, registered only while the column is away from rest | 33 |

**The gesture-exclusion limit.** The API reference for `View.setSystemGestureExclusionRects` says the system limits the vertical extent of exclusion rectangles it takes into account to **200 dp**, and that "the limit does not apply while the navigation bar is stickily hidden, nor to the input method and home activity". The reference page for gesture navigation says the back gesture is an inward swipe from either edge and that the home and quick-switch gestures at the bottom cannot be excluded. Consequences:

- **What the system source does** (read in the AOSP `DisplayContent.calculateSystemGestureExclusion` on 2026-12-12; the public reference states only the 200 dp figure, so this is not a documented guarantee): the limit is counted separately for the left and the right edge, in the window order from top to bottom, so every window above us spends from the same 200 dp; the rectangles of a window are consumed from the bottom up, and a rectangle that does not fit is cut so that its **bottom** part survives. A window is exempt when the system has typed its activity as a home activity, which `ActivityRecord.setActivityType` does when the activity is created from an intent whose action is MAIN with the single category HOME and the start is the system's. An activity created by a launcher-icon intent, or started by DastLauncher with an explicit component, is not typed as home. That is why the home activity carries no launcher category (settings spec rule 69).
- **Decision:** the rail registers one exclusion band per edge, at most 200 dp tall and anchored to the bottom of the strip where the thumb reaches (the system may drop any excess from the top), and none while the rail is hidden or the system-gesture inset on the thumb side is zero (three-button navigation); a touch that starts outside the excluded band may be taken by the system, which the arbiter handles as a cancel (rule 44).
- Exclusion rectangles are registered only for the strip on the thumb side and never for the other edge. No rectangle is registered while the rail is faded out (rule 37).
- The rail's bottom stays above the bottom system-gesture inset, because exclusion cannot protect that area.
- Gesture and three-button navigation are both supported. With three-button navigation the rectangles do nothing.

**Not confirmed in official documentation** (to check on the maintainer's phone, PixelOS on Android 14 with gesture navigation, and on the Android 17 emulator):
- That the "home activity" exemption applies on the maintainer's PixelOS build and on the Android 17 emulator. The source says it depends on the activity's type, not on holding the role (see above); the type is visible in `dumpsys activity activities`.
- How a vendor's back-gesture sensitivity setting changes the width the system treats as the back region, and whether our default strip width of 48 dp always covers it.
- That `SEGMENT_TICK` feels distinct from `SEGMENT_FREQUENT_TICK` on the Poco X3 Pro's vibration motor.

## 7. Data

- **Memory only:** the column's scroll position, the rail's selection and the arbiter's state. Nothing is restored after the process dies; Home starts with the column at rest.
- **Settings:** the five settings in section 4. Thumb side and strip width are included in a backup export (settings spec rule 44).
- **Database:** nothing in this spec. Favourite order, folders and renames belong to the favourites storage and the app index.

## 8. Acceptance criteria

State machines (unit tests, no device):

1. Rail state machine: touch-down on any entry selects it and emits one tick; moving within an entry emits nothing; crossing a boundary by less than 20 % of a pitch does not change the selection and crossing it by more does, in both directions; a jump over several entries changes the selection once; above the first and below the last entry the selection stays on that entry.
2. Rail state machine: ticks on the first and last entry are the stronger kind; with ticks turned off none are emitted but selection changes still are.
3. Rail state machine with "lifting over an app opens it" on: moving 72 dp or more inward starts choosing an app, moving back to under 48 dp stops it, 60 dp does neither (hysteresis); lifting while choosing reports "launch the highlighted row"; with the setting off it never starts choosing.
4. Rail state machine: cancel returns to idle and reports a cancel, never a release; a second finger changes nothing.
5. Touch arbiter: a touch that lands in the strip is owned by the rail at once; movement in any direction leaves the owner as it was; moving out of the strip leaves the owner as it was.
6. Touch arbiter: on a row, a vertical movement beyond the slop makes the column the owner and nothing else, except a downward movement with the column at rest, which has no owner here and passes to the gestures spec; a horizontal movement beyond the slop in a direction whose row-swipe binding is not Nothing makes the row the owner of a swipe in that direction, with either thumb side; a horizontal movement in a direction bound to Nothing, and any horizontal movement on empty space, has no owner here; 1.4:1 horizontal-to-vertical is vertical and 1.6:1 is horizontal.
7. Touch arbiter: lifting before the slop and before the long-press time is a tap and emits nothing; the long-press time passing on a row emits one long-press request and a later movement does not make the list the owner. On a favourite row the long-press time arms a drag instead (rule 43a): lifting within the slop emits the long-press request then, a vertical move beyond the slop follows the finger and commits once on lift, a sideways move starts nothing, and a cancel commits nothing.
8. Touch arbiter: a row swipe emits armed at 72 dp, disarmed when moving back below it, and on lifting emits a commit when armed and a cancel when not; a cancel from the system emits cancel only.
9. Touch arbiter: a cancel from any owner returns to idle without commit, launch or open; a second finger is ignored; the first finger lifting ends the gesture; a reset cancels the owner.
10. Column positioning state machine: touch-down on a letter with the column at rest goes to scrubbing; release goes to parked; the favourites entry goes to at rest; cancel returns to the state before touch-down (including from rest); Back and Home return to at rest; opening the list from the accessibility action parks at the first section.
11. Gesture exclusion planner: with no limit the strip is returned whole; with a 200 dp limit a taller strip is cut to its lowest 200 dp (rule 55) and never leaves the strip; a strip shorter than the limit is returned whole; the thumb side picks the left or the right edge.
12. Wave and bubble: the wave offset function peaks at the finger, is symmetric, falls to under 1 % at five pitches, is capped at 56 dp and is zero while no finger is down; the bubble stays inside the window and the rail span for the first and the last entry, on both thumb sides, and never overlaps a 48 dp circle around the finger.
13. Rail layout: the rail spans from the top line to the bottom margin and the pitch is within 14–40 dp; 5 entries get 40 dp and sit at the top line; 20 entries on a 700 dp tall window give an even pitch that ends at the bottom margin; 33 entries on a small window give the 14 dp minimum, grow upward from the bottom and use the thinned glyph rule.
13a. Rail entries: only letter sections that exist have a letter entry; the first entry is the favourites star; "#" is the circle when that section exists (and is absent when it does not); the last entry is always the Settings gear. Jumping to the Settings entry lands the Settings heading on the landing line; tapping the Settings row opens launcher settings.
13b. Haptic tick: one tick per change of selection and none for repeated reports of the same entry; the dedupe is cleared when the finger lifts.
13c. Home metrics: the top line is a third of the usable height below the status bar, lower when the header and its 32 dp margins are taller than the space above it; at rest the column holds no list.

Compose tests (JVM, Robolectric):

14. The rail exposes one node with a range from 0 to the last entry, a state description naming the current entry, a set-progress action that moves the selection, and the custom actions in section 5.
15. Setting progress to an entry reports a selection and a release; setting it to the favourites entry reports a release on the favourites entry.
16. The list shows a header node marked as a heading for every section, and each row has "Open", "App options" and "Notifications and shortcuts" actions.
17. With thumb side Left the rail strip is at the left edge and the rail's exclusion rectangle is on the left; with Right, on the right. Rows, headers and the glance header are left-aligned with the same start margin in both (with Left, after the strip).
18. A simulated touch-down on a letter moves the column to that section before the touch is lifted; a lift keeps it; lifting on the favourites entry leaves the column at rest.
19. With mask on, a simulated scrub leaves only the selected section's rows with non-zero opacity.
20. Previews exist for every composable.

Scripted scenario on a phone or emulator (maintainer checks, not automated in this change):

21. Set as home. Touch "C": the list is at C in the first frame; each letter change ticks; lift and the list stays; Back returns to home.
22. With gesture navigation on (the phone is switched to it first, PLAN M3), scrub from the top to the bottom of the rail along the thumb edge: no back navigation happens with the home role held. Check `adb shell dumpsys activity activities` shows the home activity typed as home. On a build without the home role, a scrub that starts in the lower part of the rail may be taken by the system and ends cleanly, with the list as it was.
23. Swipe a row toward the thumb edge past 72 dp and lift: the row springs back and the Row popup grows out of it. Swipe it 40 dp: it springs back and nothing opens.
24. Long-press a row: the App sheet opens; lifting does not scroll the list.
25. Launch an app from the favourites and from the list part of the column: the launch animates from the row, and the column does not move while it runs.
26. Set thumb side Left: the rail, the bubble and the wave mirror, the rows stay left-aligned after the strip, and the list position is kept.
27. TalkBack: the rail is announced as an adjustable control; swiping up moves one section and opens the list; heading navigation steps letter by letter; "Open app list" is offered on Home.
28. 200 % font scale, dark theme, RTL language: no label is cut, the rail still fits with 33 Czech entries, the rail stays on the thumb edge.
29. System animation scale 0: no wave and no fade; every gesture still works.
30. With the rail covering a 33-entry Czech alphabet, scrubbing from the top to the bottom is one gesture and every section can be selected.
31. Layout: with 20 favourites and 100 apps, the column's top line is a third of the usable height; the first favourite sits on it at rest, with the header above it; no section header or list row is visible at rest, and the rail glyphs are visible at rest by default; touching the rail opens the list behind the scrim, and back, Home or scrolling it back to the start closes it. With the header taller than the space above the top line (200 % font), the column starts below it and nothing overlaps. Rows show a 40 dp icon at the left, the label right of it in title medium, on a 56 dp pitch; a letter heading in the list is 40 dp high.
32. On a phone: with the column scrolled deep into the list, Home and Back each return it to rest; with it at rest they do not; a launched app does not make the column jump before the launch animation ends.

## 9. Out of scope for 1.0

Free movement of the rail past its ends; arming a close action by dragging off the ends; hold-to-walk through a letter's apps; a recentring rail; a colour ribbon sort; a rail on both edges; a user-set landing line; wave and bubble styles; a setting for the rail's height; ordering within a letter by usage; a favourites pseudo-section in the list; the double-tap or swipe actions on empty space (gestures spec); folders in the first implementation (rule 12); the wave drawn for the work and private entries.

## 10. Open questions

1. **200 dp limit and the home activity.** The documentation exempts the home activity from the 200 dp limit but we cannot confirm it for a launcher that has just become the home app. Recommended: ship rule "home role held means the whole strip is excluded", check it on the maintainer's phone in M3, and fall back to the 200 dp band in the same code path if the phone shows the cap.
2. **The landing line at the column's top line.** A third of the height (design brief section 1) is a guess for a one-handed reach, taken from the reference phone: a section header lands there. Recommended: ship it fixed and revisit after the maintainer has used it for a week; turn it into a setting only if the maintainer asks.
3. **Row swipe direction (settled).** The swipe runs toward the thumb edge, matching [app-popup.md](app-popup.md) and [gestures.md](gestures.md); since 2026-12-14 the swipe toward the middle opens the Row popup too, by default. The back gesture cannot take it: a row's touch cannot start inside the strip (rule 6), and the strip is the exclusion rectangle (section 6). Kept here so the earlier objection to this direction stays on record.
4. **Choosing an app by lifting over it.** Off by default. Recommended: keep it off in the first release and decide on a default after the maintainer's trial.
5. **Rail thinning at 33 entries.** Drawing only every second glyph on small screens may feel unfinished. Recommended: ship it, and revisit if the maintainer's phone shows overlap.
6. **Row swipe numbers (settled).** The numbers are rules 41 and 42 here — 1.5:1 horizontal bias, 1:1 following, armed at 72 dp — and [gestures.md](gestures.md) rule 8 now defers to them, so the earlier 2:1, 24 dp and 56 dp figures are gone. They are `ArbiterConfig` values (`horizontalBias`, `swipeArmDistance`, `thumbSide`), so a later change touches the defaults only.
