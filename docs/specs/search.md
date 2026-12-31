# Search

Functional spec for milestone M4. It follows the template and vocabulary in [README.md](README.md). Sources:

- the plan, sections 1–5;
- the notes on Kvaesitso, openLauncher, Olauncher, Victoria and ARK in research/;
- official Android documentation (section 6 says what was confirmed).

## 1. Purpose

One field finds everything on the phone: apps, app shortcuts, contacts, calendar events, device settings and media files. It also:

- calculates and converts units;
- acts on a typed phone number, email address or URL;
- sends a web search to the browser.

The user types a few letters and presses Enter, and the right thing opens. Nothing that the user types leaves the device unless the user sends it to another app.

## 2. Behavior

Words used in this spec:

- The **text** is what is in the field.
- A **block** is the group of result rows from one source.
- **Leading sources** (commands, apps, calculator, unit converter, typed values, web search) decide what is nearest the field.
- **Following sources** (shortcuts, settings, contacts, calendar, files) come behind them.
- All of them answer from memory.
- The **best match** is the one result that Enter opens.

### 2.1 Opening, closing and empty text

1. Search opens from:
    - the home gesture bound to "Open search" (default: swipe up on home; the gestures spec owns the binding);
    - Home pressed while home on a settled home (the gestures spec's "Home pressed while home" binding, default Open search);
    - the search button in the glance header;
    - a hardware keyboard: any printable key pressed on home opens search with that character typed, and the Search key or Ctrl+F opens it empty;
    - the "Search" accessibility action on home.
2. When search opens, the field has focus, the on-screen keyboard is requested (setting) and the empty-text view shows. Keys pressed during the opening transition are not lost.
3. The field is at the bottom of the screen, directly above the keyboard (setting: top). Results start next to the field with the best first and grow away from it. A row of action chips is between the field and the results. A row of filter chips is at the far end of the results.
4. Search closes on:
    - Back (the system hides the keyboard first; the next Back closes search);
    - the back arrow in the field;
    - Esc when the field is empty (Esc with text clears the text);
    - a pull down of 72 dp (or a flick from 24 dp at 800 dp/s) that starts on the field, or on results already scrolled to their start; this is decided when the finger lifts;
    - the Home button or gesture;
    - opening a result.

    After a result is opened:
    - Search stays on screen while the app opens.
    - Once home is stopped (the app covers it), the text is cleared, the keyboard goes away and search closes without animation.
    - So the way back from the app, by Back or Home, goes to home at rest and never to search.

    Turning the screen off closes search in the same way, without animation.

    Appearance:
    - Search opens over the live wallpaper. Home content fades away, and a tonal surface scrim keeps results readable.
    - On API 31 and later, use native background blur when cross-window blur is enabled. Otherwise use the stronger scrim.
    - Predictive back fades search and its scrim to show the wallpaper.
    - Home and search are never readable on top of each other. When search opens, home is gone by 45 % of the opening and search starts to appear at 30 %. Closing works the same way in reverse (maintainer request, 2026-12-24).
5. Closing without opening a result keeps the text and the filter in memory for 30 seconds. Reopening within that time restores them with the whole text selected, so typing replaces it. After 30 seconds search opens empty. Restored text never triggers auto-launch.
6. Opening a result closes search and discards the text. If the result cannot be opened, search stays open and a snackbar says why. Copying a calculator or converter result keeps search open.
7. Scrolling the results hides the keyboard. Tapping the field shows it again. Each change of the text scrolls the results back to the best match.
8. With empty text, the view shows up to three sections: **Recently opened**, **Recently installed** and **Suggested apps** (maintainer decision, 2026-12-31).
    - All three leave out hidden apps of either hidden level, apps that a mode hides, Private Space apps, and apps that are suspended or in a paused work profile. Work apps stay, with their badge.
    - No app is shown twice. An app takes its place in the first section that lists it.
    - In every section a tap opens the app and a long press opens the app sheet.
    - The first typed character replaces the view with results in one frame, and clearing the text brings it back the same way. The two are never drawn over each other (8b).

    **Recently opened** is one row of icons with names.
    - It shows the 5 apps opened last from DastLauncher, newest first. With text at 150 % or larger it shows 4 in two lines, so that the names have room. A name of one word stays on one line and never breaks inside the word.
    - It uses the launch history of rule 23, so it needs no permission. It does not know about apps opened from links, notifications in the shade or Recents.
    - Favorites are included, because the row answers "what did I just use".
    - The order does not change while search is open.

    **Recently installed** helps the user find a new app once.
    - It lists up to 3 apps whose package was first installed (`PackageInfo.firstInstallTime`, never the update time) in the last 7 days, newest first.
    - An app leaves the section after it was opened from DastLauncher for the first time.
    - Preinstalled apps are excluded by the system flag, not by comparison with DastLauncher's first run. The reason: that first-run mark is kept in memory and resets whenever the launcher process restarts.
    - It excludes DastLauncher itself and system apps (updated ones included).
    - The section follows the app index, so an app appears as soon as it is installed and disappears when it is uninstalled.
    - Its rows have the `recent_install:` key prefix, so they never collide with results.
    - The constants are in `RecentlyInstalledApps`.

    **Suggested apps** lists up to 5 apps, highest usage level first (2.5), then most recently used. It leaves out favorites, because they are on Home.

    A section with nothing to show has no heading. If no section has anything to show, or if suggestions are turned off (which hides all three), the view shows a one-line hint instead. The empty-text view never shows permission cards, chips or a highlight, and Enter does nothing.

### 2.2 Sources

| Source | Matches on | A row shows | Tapping | Needs | Without it |
|---|---|---|---|---|---|
| Apps | Shown name; original name of a renamed app; last part of the package name | Icon, name, badges (work, private, hidden, paused); the original name beneath when it produced the match | Launches the app. Long-press opens the app sheet | Nothing | n/a |
| App shortcuts | Short label; long label; a listed shortcut's custom label | Shortcut icon, label, owning app's name | Starts the shortcut | Home role | Card: "Set as home app" or "Turn off" |
| Contacts | Display name in both orders (given-first and family-first); phone number when the text is 3 or more digits | Photo or monogram, name, main number; Call and Message buttons | Opens the contact in the contacts app. Call opens the dialer with the number filled in and never dials. Message opens the messaging app | `READ_CONTACTS` | Card: "Allow" or "Turn off" |
| Calendar | Title; location | Calendar color dot, title, day and time, location | Opens that occurrence in the calendar app | `READ_CALENDAR` | Card: "Allow" or "Turn off" |
| Device settings | Screen title in the UI language; English and Czech synonyms | Icon, title, "Settings" | Opens that system settings screen | Nothing | n/a (a page this device does not answer is not listed) |
| Files | File name or media title of images, videos and audio | Thumbnail or type icon, name, folder, date | Opens the file in its default app. A last row, "Browse files", opens the system picker and then opens the chosen document | Media read permission (section 6) | Card: "Allow" or "Turn off"; "Browse files" still works |
| Calculator | The whole text, when it is a valid expression (2.10) | Expression, "=", result | Copies the result | Nothing | n/a |
| Unit converter | The whole text, when it is a quantity (2.10) | One line per target unit | Copies that line's number; long-press copies number and unit | Nothing | n/a |
| Typed value | The whole text, when it is a phone number, email address or URL (2.10) | Action chips | Runs the action | Nothing | n/a |
| Web search | Any non-empty text | One chip per enabled engine | Opens the browser with that engine's results | A browser | Snackbar: no app can open this |

8a. **One keystroke, one change** (maintainer request, 2026-12-25). There is no debounce.
- The index of names is ready before the first letter. Names are split into words and folded only when the apps, their labels or the settings change. Opening search reads the shortcuts, settings and contacts; typing never does.
- All sources answer for the same text and reach the screen as one state.
- The rows of the previous text stay until then, so the list is never empty between two letters.
- A following source may still be reading its data 50 ms after the keystroke. This happens at most right after search opened. Then the leading sources are shown and the following source is added behind them. An app never moves because of it.

8b. **Nothing moves under the finger.** Rows are replaced at once, without fades or sliding. The first row is in its place in the first frame of a new text, and the action chips take their height at once. Only a list that the user has dragged stays where it is, until the next letter.

9. Blocks appear in a fixed order, nearest the field first:
    1. Tools (calculator or converter), when the text asks for the answer
    2. Apps
    3. Tools, when the text does not ask for the answer
    4. Shortcuts
    5. Settings
    6. Contacts
    7. Calendar
    8. Files

    Typed-value chips and web chips are in the action chip row, typed-value chips first. Every tool answer counts as asked for, except a quantity without a target unit: "3d" may be the start of "3D Viewer", so its conversions wait below the apps. The tool block has no heading; its card names itself with the expression. An empty block takes no space.

    Minimum text length: apps 1 character; shortcuts, settings, contacts and calendar 2; files 3.
10. A block shows at most: apps 6, shortcuts 3, settings 2, contacts 3, calendar 3, files 3 plus "Browse files". A "Show all (n)" row at the end of a capped block selects that block's filter chip. The filter chips are "All" plus one per block that has results. Selecting one shows only that block, uncapped. The filter resets when the text is cleared.
11. Device settings is a fixed list that ships with the app. It has at least: Wi-Fi, Bluetooth, mobile network, data usage, airplane mode, NFC, display, sound, battery, storage, apps, default apps, notifications, location, security, privacy, accessibility, date and time, languages, keyboard, developer options, about phone, and DastLauncher's own settings. An entry whose screen does not exist on the device is left out.
12. Calendar covers occurrences from the start of today to 180 days ahead, in calendars that the user has set visible. Canceled events are left out, and a repeating event shows only its next occurrence.

### 2.3 Normalization

Names are normalized when they are indexed. The text is normalized the same way on every keystroke.

13. Case is ignored, using locale-independent rules.
14. Accents are ignored in both directions: "sachy", "šachy" and "SACHY" all match "Šachy", and "č" in the text also matches a plain "c" in a name.
    - Letters that do not decompose are mapped: ß to ss, ø to o, ł to l, đ to d, æ to ae, œ to oe, ı to i.
    - Only Latin letters fold. In Devanagari, Thai, Arabic and the kana, a mark is part of the letter (the dakuten in "が", the vowel signs in "हिन्दी"). There the mark is kept, and a name is still found by its own script as it is written.
15. Separators (spaces, punctuation, symbols) are ignored for matching: "google maps", "google-maps" and "googlemaps" are the same text. The result of rules 13–15 is the **compact form**. Digits are kept. Text whose compact form is empty matches no name.
16. Word boundaries are remembered before separators are dropped. A new word starts:
    - after a separator;
    - at a lower-to-upper case change ("WhatsApp" is Whats + App);
    - at a letter-to-digit or digit-to-letter change;
    - at the last capital of a run of capitals that is followed by a lower-case letter ("PDFReader" is PDF + Reader; "ČSOB" is one word).
17. Names in non-Latin scripts are indexed twice: as written, and transliterated to Latin letters and then folded by rules 13–15. Text is treated the same way, so "telegram" and "теле" both find "Телеграм". Chinese, Japanese and Korean names are matched as written; their transliteration is best effort.
18. Czech "ch":
    - For matching it is the two letters c and h, so "c" and then "ch" both keep "Chrome" in the results.
    - As an initial (tier T4), a word that starts with "ch" offers both "c" and "ch".
    - Where ties fall back to alphabetical order, the system locale's collation applies, so in Czech "ch" sorts after "h".
19. A renamed app is matched on its shown name and on its original name. It takes the better tier of the two.

### 2.4 Match tiers

An item takes the best tier that any of its fields reaches. T1 to T4 are **strong**; T5 to T7 are **weak**.

| Tier | Name | Rule (on compact forms) | Example |
|---|---|---|---|
| T1 | Exact | The text equals the name | "maps" and Maps |
| T2 | Prefix | The name starts with the text | "chr" and Chrome |
| T3 | Word start | The text starts at the beginning of a word other than the first, and may run on into the following words | "maps" and Google Maps |
| T4 | Initials | The text is 2 or more characters and its characters are, in order, the initials of consecutive words. The run may start at any word and need not reach the last one | "gm" and Google Maps |
| T5 | Substring | The text is 3 or more characters and occurs somewhere else in the name | "book" and Facebook |
| T6 | Letters in order | Apps only. The text is 3 or more characters, its first character is the name's first character, and all its characters occur in the name in that order within a stretch, counted from the first character, of at most twice the text's length | "cmr" and Camera |
| T7 | Package name | Apps only. The text is 3 or more characters and is a prefix of the last dot-separated part of the package name | "camera" and an app labeled Fotoaparát |
| T8 | Typo | The text is 4 or more characters and the name, or one of its words, is within the typo distance of rules 21a and 21b | "whtasapp" and WhatsApp |

20. A one-character text uses T1 to T3 only.
21. T8 is the last resort, for a name that the user only half remembers. Its distance is the Damerau-Levenshtein distance of the optimal string alignment variant: one insertion, deletion, substitution or swap of two neighboring characters. A typo match never ranks above any other match: exact, prefix, word start and initials always come first, then every other weak tier, then T8, whatever the usage. Among typo matches the fewest edits come first (rule 21b).
21a. Tolerance grows with the length of the text: fewer than 4 characters allow no edits, 4 to 7 characters allow one edit, 8 or more allow two. The name as a whole and each of its words are compared, so "blutooth" still finds Bluetooth, "nvak" finds Novák and "bnaka" finds both Banka and MojeBanka.
21b. The typo tier is bounded so that a keystroke stays cheap. Names whose length differs from the text length by more than the tolerance are skipped without a comparison. Only the names that no other tier matched are compared at all. Scanning and ranking run off the main thread. T6 still accepts skipped letters before this tier is tried.
22. Shortcuts, settings, contacts, calendar and files use T1 to T5 and then T8. Files are first filtered by the media index, so for files accent folding is best effort (section 6).

22a. **Wildcards.** A text with a letter and `*` (any run of characters, also none) or `?` (exactly one character) is a pattern for the whole name:
- "mo*" finds names that start with "mo", "*pass*" finds names that contain "pass", "w?f?" finds Wi-Fi.
- It works for apps, shortcuts, settings and contacts, on every name that a source matches on. It ignores case, accents and separators as rules 13 to 15 do.
- A match is strong and ranks after T4.
- Without `*` and `?` nothing changes, and a text of digits only ("2*3") stays a calculation.

### 2.5 Ranking inside a block

23. **Usage score.** An app counts every launch from the launcher, wherever it was opened: Home, the list, a folder, a notification or search. Each launch adds 1, and the score halves every 7 days. So it shows how often and how recently the app is used. It is the same launch history that Home's suggestions use, and it is kept only on the phone. Shortcuts, settings and contacts count what was opened from search, with a half-life of 14 days. Private Space items always have the score 0.
24. **Usage level.** The suggestions for the empty text (rule 8) group the score of rule 23 for what was opened from search:
    - level 0: score below 1
    - level 1: 1 to below 3
    - level 2: 3 to below 7
    - level 3: 7 to below 15
    - level 4: 15 to below 31
    - level 5: 31 and above
25. **The match decides; habits only break ties** (maintainer decision, 2026-12-25). A better tier always comes first, no matter how much a worse match is used. The order is: exact, prefix, word start, initials, wildcard, substring, letters in order, package name, typo.
26. Rows in the apps block are ordered by these keys, in this order:
    - (a) better tier;
    - (b) fewer typo edits;
    - (c) a match on the shown name before a match on the original name or package name;
    - (d) higher usage score;
    - (e) a favorite, on Home or in a folder, before an app that is not one;
    - (f) the alphabet of the system language;
    - (g) available before suspended or paused;
    - (h) personal, then work, then private;
    - then the component name.
27. Shortcuts, settings and contacts use the same keys with their own usage records. Calendar and file rows are ordered by tier and then by time: calendar rows soonest first, files most recently modified first.
28. Invariants, which hold for any usage data:
    - I1. Usage changes order only. It never adds or removes a result.
    - I2. An exact match is first in its block.
    - I3. A weak match never ranks above a strong match in the same block.
    - I4. The better tier ranks first, no matter what the usage is.
    - I5. While an app's name is typed letter by letter, an app that is first stays first as long as no better match appears.
    - I6. Block order never depends on usage.
    - I7. An app is the best match over any shortcut, setting, contact, event or file, and is shown nearer the field than all of them, unless only a typo found it.
    - I8. With no usage data and no favorites, the order is by tier, then alphabet.
    - I9. The same text, items, usage scores and states always give the same order.

### 2.6 Best match and Enter

29. The best match is the item that is first:
    - (a) an exact command, or a tool answer that was asked for (rule 9), so "20*4" is 80 also when the app 2048 is installed;
    - (b) the first shown app, with any tier except a typo.

    If neither exists, it is the first of these that exists:
    - (c) a conversion that nobody asked for;
    - (d) the first shortcut, then setting, with a strong match;
    - (e) the first typed-value chip;
    - (f) the first contact, event, then file with a strong match;
    - (g) an app found through a typo;
    - (h) the first weak match in shortcuts, settings, contacts, calendar, files, in that order;
    - (i) the default web engine's chip.
30. Candidates (a) and (b) come from leading sources. So Enter opens the first shown app at once, and the best match does not change for that text. Otherwise the decision waits until every source has answered, or until 300 ms after the keystroke, whichever comes first. The decision is then final for that text. If Enter is pressed before the answer for the last letter is ready, it acts as soon as the answer is there. It always acts for the text in the field.
31. The best match is highlighted with a tonal container and an Enter-key icon. Enter, or the keyboard's action key, opens it: an app launches; a tool result is copied; a typed-value chip runs; a web chip opens the browser.
32. Arrow keys or a D-pad move the focus from the field to the rows and chips; Enter then opens the focused one. Typing goes on in the field, where Enter opens the best match again.

### 2.7 Ranking examples

If no usage is given, no item was used. "No match" means that the apps block is empty and, if nothing else matches, the best match is the default web engine's chip.

| # | Text | Candidates | Expected order | Reason |
|---|---|---|---|---|
| 1 | `c` | Chrome, ČT sport, Google Chat, Slack | ČT sport, Chrome, Google Chat | One letter uses T1–T3: two prefixes in Czech alphabetical order ("ch" after "h"), then a word start. Slack has only a substring |
| 2 | `ch` | Chrome, ČHMÚ, Chess, Šachy | ČHMÚ, Chess, Chrome | "ČHMÚ" folds to "chmu". All T2, by the alphabet. Šachy has "ch" only inside a word and two letters are too few for T5 |
| 3 | `sachy`, `šachy`, `SACHY` | Šachy, Chess | Šachy | T1 after case and accent folding, whichever way it is typed |
| 4 | `zpravy` | Seznam Zprávy, Zprávy iDNES, Zprávy | Zprávy, Zprávy iDNES, Seznam Zprávy | T1, T2, T3 |
| 5 | `wa` | WhatsApp, Wallet, Waze | Wallet, Waze, WhatsApp | Two prefixes, then initials W-A |
| 6 | `wa` | WhatsApp, used most; Waze, used a little; Wallet | Waze, Wallet, WhatsApp | Usage orders the two prefixes and never moves the initials match above them |
| 7 | `wa` | Waze (favorite), Wallet, WhatsApp, none used | Waze, Wallet, WhatsApp | With equal usage the favorite comes first |
| 8 | `maps` | Organic Maps, used most; Maps; Mapy.cz | Maps, Organic Maps, Mapy.cz | I2: exact is first whatever the usage. Mapy.cz is one edit away, so it is found last (T8) |
| 9 | `mapy` | Mapy.cz, Maps | Mapy.cz, Maps | T2, then T8: a wrong letter is accepted only in the last tier |
| 10 | `yt` | YouTube, used most; YouTube Music, used a little; YT Kids | YT Kids, YouTube, YouTube Music | T2, then two T4 by usage |
| 11 | `gm` | Google Meet, Google Maps, Gmail | Gmail, Google Maps, Google Meet | T2, then two T4 equal down to the alphabet |
| 12 | `cd` | Chytrá domácnost, CD přehrávač | CD přehrávač, Chytrá domácnost | T2; then T4 with "Ch" giving the initial "c" |
| 13 | `chd` | Chytrá domácnost, CD přehrávač | Chytrá domácnost | T4 with "Ch" as one initial. CD přehrávač has no "d" after its "h" |
| 14 | `book` | Facebook, used most; Play Books; Booking | Booking, Play Books, Facebook | T2, T3, then T5. I3: heavy use does not move a weak match above a strong one |
| 15 | `gogle` | Google | Google | T6: a skipped letter; 5 letters found within 6 |
| 16 | `googel` | Google | Google | T8: two swapped letters are one edit |
| 17 | `whtasapp` | WhatsApp | WhatsApp | T8: eight letters tolerate one edit, a swap here |
| 18 | `cmr` | Camera, Chrome | Camera | T6 within 5 letters. Chrome has no "r" after its "m" |
| 19 | `tgm` | Telegram | No match | The letters are in order but need 8 letters, more than twice 3 |
| 20 | `sig` | Chat (renamed from Signal), Sigma Calc | Sigma Calc, Chat | Both T2; key (e) puts the shown-name match first. The Chat row shows "Signal" beneath |
| 21 | `geo` | Geocaching, George (hidden: search only) | Geocaching, George | A search-only app ranks like any other and carries the hidden badge |
| 22 | `tinder` | Tinder (hidden: never) | No match | A never-shown app is not found even by its exact name |
| 23 | `outl` | Outlook (work, paused), Outlook (personal) | Outlook personal, Outlook work | Equal until key (g); the paused row is dimmed |
| 24 | `camera` | Fotoaparát (package ends in `camera`), Open Camera | Open Camera, Fotoaparát | T3 is strong; T7 is weak |
| 25 | `petr` | App Petrol; contact Petr Novák | Apps: Petrol. Contacts: Petr Novák. Best match: Petrol | I7 |
| 26 | `eva` | App ReVanced; contact Eva Malá | Apps: ReVanced. Contacts: Eva Malá. Best match: ReVanced | Enter opens the first shown app |
| 27 | `novak` | Contacts Petra Nováková, Jan Novák, Petr Novotný | Jan Novák, Petra Nováková | Both T2 through the family-first form, by the alphabet. Novotný does not match |
| 28 | `777123456` | Contact Jan Novák with that number | Chips: Call, Message, Add contact. Contacts: Jan Novák. Best match: Call | Candidate (e) comes before (f) of rule 29 |
| 29 | `3d` | App 3D Viewer | Apps: 3D Viewer. Tools: 3 d = 72 h. Best match: 3D Viewer | Candidate (b) comes before (c) of rule 29 |
| 30 | `banka` | MojeBanka, Srubanka | MojeBanka, Srubanka | T3: a word starts at the capital letter; then T5 |
| 31 | `mb` | MojeBanka | MojeBanka | T4 |
| 32 | `bnaka` | Banka, MojeBanka | Banka, MojeBanka | T8 on the whole name and on its second word |

### 2.8 While typing

33. Every change of the text, composing text included, starts a new run and cancels the previous one. A canceled run never shows results.
34. All sources of a text are drawn as one state in the next frame, within the limits of rule 8a. Until then the list keeps the rows of the previous text and never flashes empty.
35. Each source runs on its own. A source that fails, or takes longer than 1.5 seconds, adds nothing to that run and shows no error. The other blocks are not affected, and the next run tries again.
36. A following source that is still working shows nothing until it answers. There are no per-block spinners.
37. Following blocks come after the leading ones (rule 9), so a late answer never moves an app or a tool.
38. While a finger is on the results, no change is applied to the list. Changes are applied when the finger is lifted.
39. A tap is ignored if a late answer changed which row is under the touch point less than 300 ms before the finger came down.
40. Auto-launch (setting, off by default) launches an app without Enter when all of these are true:
    - the last edit added characters;
    - the text is 2 or more characters;
    - exactly one app matches at any tier;
    - that match is strong;
    - the app is available and not hidden;
    - the keyboard is not composing.

    It fires at most once per text, and a screen reader says "Opening" and the app's name.
41. The field asks the keyboard for no auto-correction and no auto-capitalization. While auto-launch is on, it also asks for no suggestions, so that Latin keyboards commit each letter instead of composing a word.

### 2.9 Hidden apps

42. **Shown everywhere** (not hidden): normal.
43. **Search only**: not in the app list, the rail or the suggestions of rule 8. In search it matches and ranks like any other app, its shortcuts are searchable, its usage is recorded, and its row has a hidden badge. It is never auto-launched.
44. **Never**: no text finds it, not even its exact name. Its shortcuts are not searchable, it is never suggested, and search has no chip or control that shows it. It can be reached only from the hidden-apps screen in settings.

### 2.10 Calculator, unit converter, typed values and web search

The parser is our own. The text is a calculation only if all of it parses and it contains at least one operator, function or bracket. A bare number is not a calculation, except a number written with a base prefix (rule 54a). The implied multiplication of a number before a constant counts as an operator ("2pi"). Two constants side by side do not count, so a word spelled from constant names ("pie", "ee") stays a name for the apps.

45. The parser supports:
    - Operators: `+`, `-`, `*`, `/`, `^` or `**` for a power, and the signs ×, ÷, −, ·; brackets; unary minus; postfix `!` (whole numbers 0 to 170); `%` and `mod` (rule 47); the bitwise operators of rule 54b.
    - Comparisons: `<`, `<=`, `>`, `>=`, `==`, `!=`. They give a boolean that the screen shows as a localized word ("true"/"false", "pravda"/"nepravda" in Czech); tapping the word copies it.
    - Boolean operators: `and`/`&&`, `or`/`||` and `not`/`!` over the literals `true` and `false`.
    - These cannot be evaluated: an arithmetic operation on a boolean; a boolean operation on a number; a comparison of a number with a boolean (other than `==` and `!=` between two booleans).
    - Functions: sqrt, cbrt (also of negative numbers), abs, ln, log (base 10), sin, cos, tan, asin, acos, atan, with angles in degrees (setting: radians); rad(x), the angle of x radians, so "sin(rad(pi/2))" is 1 with either setting; max and min (one or more arguments); round(x) and round(x, digits) (digits is a whole number from −15 to 15; halves round away from zero; with a single argument it rounds to a whole number); floor; ceil (also spelled ceiling). Function arguments are separated as in rule 48.
    - Constants: pi (π) and e.
    - A number, bracket or constant directly before a bracket, function or constant multiplies it ("2(3+4)", "2pi").
46. Precedence, highest first:
    1. brackets and functions
    2. `!` and `%`
    3. `^` (right to left)
    4. unary minus
    5. `*`, `/`, the remainder and "of"
    6. `+` and `-`
    7. `<<` and `>>`
    8. `&`
    9. `xor`
    10. `|`
    11. comparisons
    12. `not`
    13. `and`
    14. `or`

    So "-2^2" is −4, "2^3^2" is 512, "not 1<2" is false and "true or false and false" is true.
    - A single `=` is never a comparison (it belongs to the unit converter, rule 51).
    - `!=` is one comparison, not a factorial followed by `=`.
    - The sign `!` before an operand negates it; after an operand it is the factorial.
    - `and` and `or` stop at the first operand that decides the result, so "false and (1/0>0)" is false.
47. The meaning of `%`:
    - After `+` or `-`, it means that percentage of the left operand ("200 + 15%" is 230).
    - Anywhere else it divides by 100.
    - "of" (in Czech "z" or "ze") after a percentage takes the percentage from what follows ("20% of 150" is 30, "20 % z 150 + 5" is 35).
    - When a number, a bracket, a function or a constant follows directly, `%` is the remainder instead ("10 % 3" is 1), the same as `mod`. The remainder has the sign of the dividend ("-7 % 3" is −1).
48. Decimal separators:
    - The locale's separator is always read as decimal.
    - The other of "." and "," is read as a grouping mark only if the locale groups with it and each one is followed by exactly three digits. Otherwise it is also read as decimal.
    - Spaces between groups of three digits are ignored.
    - A number with two decimal separators makes the text invalid.
    - Function arguments are separated by `;` when the locale's decimal separator is a comma (so in Czech "max(1,5;2,25)" is 2,25 and "round(2,5;0)" rounds 2,5), and by `,` otherwise.
    - In a comma locale, a comma inside a call still groups when it is followed by exactly three digits and then a non-digit, so "max(1,000,2)" takes 1000 and 2. Any other comma in a call separates, so "max(1,5,2)" takes three arguments.
49. Results are exact for `+`, `-` and `*` on decimals ("0.1 + 0.2" is 0.3). They show at most 12 significant digits without trailing zeros or grouping, use the locale's decimal separator, and switch to scientific notation below 10⁻⁹ and from 10¹⁵.
50. A complete expression that cannot be evaluated shows a short message in place of the result, and Enter does nothing. Examples: division by zero, a result too large, a value outside a function's domain, or the wrong number or kind of arguments (such as "max()" or "round(1,2,3)"). An incomplete expression ("2+") shows nothing.
51. A quantity is a number followed by a unit, with an optional target unit after "to", "in", "na", "do", `>`, `→` or `=`. Spaces are optional ("5km").
    - With a target, one line shows.
    - Without a target, up to four lines show the other common units of that dimension, the units of the locale's measurement system first.
    - Converted values show at most 6 significant digits, but never fewer than the digits of their whole part ("1 TiB to B" is 1099511627776).
    - Currencies are not converted: their rates would need the network (rule 65).
52. Units in 1.0. Length: mm, cm, m, km, in, ft, yd, mi, nmi. Mass: mg, g, kg, t, oz, lb. Temperature: °C, °F, K. Volume: ml, dl, l, m³, tsp, tbsp, fl oz, cup, pt, gal (US measures). Area: cm², m², km², ha, acre, ft², mi². Speed: m/s, km/h, mph, kn. Time: ms, s, min, h, d, wk. Data: bit, B, kB, MB, GB, TB (powers of 1000) and KiB, MiB, GiB, TiB (powers of 1024).
53. Units are recognized by symbol and by English and Czech names in their singular and plural forms, ignoring case and accents. The exception is a single letter for data: "b" is bit and "B" is byte. The multiples are bytes in any case ("512 kb", "512 KB"); a kilobit is "kbit". The degree sign is optional ("20 c").
54. The answer is one card: the expression, then the answer in large type, then more lines if there are any.
    - Tapping a line copies its value. Long-pressing copies it with its unit or prefix.
    - A tap gives a light haptic, and a check mark replaces the Enter icon for a moment.
    - On Android 13 and later the system's own confirmation also shows. On older versions a snackbar says "Copied".
    - The copied number uses the locale's decimal separator and no grouping.

54a. **Number bases.**
- `0x`, `0b` and `0o`, in either case, start a hexadecimal, binary or octal whole number. It can be anywhere a number can be.
- "to", "in", "as", "na", "do", "v", `>`, `→` or `=` converts the whole number before it when followed by one of: hex, bin, oct, dec (or hexadecimal, binary, octal, decimal), or "base n" with n from 2 to 36. Czech also accepts "šestnáctkově", "binárně", "osmičkově" and "soustava n".
- When such a conversion, a prefixed number or a bitwise operator is present and the answer is a whole number, the card shows it as DEC, HEX, BIN and OCT at once, with the requested base first.
- Binary digits show in groups of four and are copied without gaps.

54b. **Bitwise operators**: `&`, `|`, `xor`, `~`, `<<` and `>>` (keeps the sign) on whole numbers.
- `^` is always a power and `xor` is always the bitwise operation, no matter what the numbers look like.
- `&&`, `||` and `!` stay boolean.
- Numbers have 64 bits: from −2⁶³ to 2⁶⁴−1. A negative number shows in HEX, BIN and OCT as its two's complement.
- A result outside that range is too large. A fraction, or a shift by less than 0 or more than 63, is an invalid argument.

| Text | Locale | Result |
|---|---|---|
| `1,5 + 2,25` | cs-CZ | 3,75 |
| `1,000 + 1` | en-US, then cs-CZ | 1001, then 2 |
| `3.14 * 2` | cs-CZ | 6,28 |
| `200 + 15%`, `200 * 15%` | any | 230, 30 |
| `sqrt(16) + 2pi` | en-US | 10.2831853072 |
| `max(1,9,3)`, `round(1.25,1)`, `floor(-2.1)` | en-US | 9, 1.3, −3 |
| `max(1,5;2,25)`, `round(2,5;0)` | cs-CZ | 2,25, 3 |
| `1<2 and 2<3`, `not (1<2)` | any | true, false (shown "pravda"/"nepravda" in Czech) |
| `2 ** 10`, `10 % 3`, `cbrt(27)` | any | 1024, 1, 3 |
| `20% of 150`, `20 % z 150` | any | 30 |
| `0xFF`, `0xF0 \| 0x0F` | any | DEC 255, HEX FF, BIN 1111 1111, OCT 377 |
| `42 base 2`, `0b10110 to dec` | any | BIN 101010, DEC 22 |
| `0xF ^ 2`, `5 xor 3` | any | 225, 6 |
| `5/0` | any | Message: cannot divide by zero |
| `max()`, `round(1,2,3)` | any | Message: invalid arguments for this operation |
| `5 km to mi`, `5km na míle`, `5 km > mi` | en-US | 3.10686 mi |
| `20 c` | en-US | 68 °F and 293.15 K |
| `1 GB to MiB` | en-US | 953.674 MiB |

55. **Phone number**: the text contains only digits, spaces, hyphens, brackets and an optional leading "+", with 3 to 15 digits.
    - With 7 or more digits, or a leading "+", it is a phone number and never a calculation ("777-123-456").
    - With fewer digits it is a calculation if it contains an operator ("100-50"), and a phone number otherwise ("112").
    - Chips: Call (opens the dialer, never dials), Message, Add contact.
56. **Email address**: one token of the form name@domain, the domain as in rule 57. Chips: Email, Add contact.
57. **URL**: the text starts with `http://` or `https://`; or it is one token without spaces, made of labels joined by dots, where the last label is 2 to 24 letters, with an optional path. Without a scheme, `https://` is added. Chip: Open. For every kind, the first chip listed is its primary action, which is the one that rule 29(e) means.
58. Web chips show for any non-empty text: one per enabled engine in the user's order, with the default first. Opening one puts the text, percent-encoded, into the engine's address and sends it to the browser. The engine "System web search" sends the text to the system's web-search action instead. Search stays inside the phone: DastLauncher never fetches or shows an engine's results or suggestions. So the field offers no web suggestions while the user types, only the chips.
59. Engines that ship with the app: DuckDuckGo (enabled, default), Startpage, Brave Search, Ecosia, Google, Bing, Seznam, and System web search ("browser default"). The user can enable, disable, reorder, pick the default, and add a custom engine: a name and an http or https address that contains the placeholder exactly once.
59a. Until the engines can be enabled one by one, the chosen engine is the only web chip. It is stored as the engine id; an unknown id is read as DuckDuckGo. If no app answers the system web search, the text opens in DuckDuckGo instead. One line says that the browser, not DastLauncher, sends the text to the engine. It appears where the engine is chosen and on the no-results hint.
59b. The last row of the results, after every block, reads "Search “text” in <store>" and opens `market://search?q=` with the text percent-encoded. It shows for any non-empty text, also when nothing was found. <store> is the app's name when exactly one app handles that address, and "an app store" when several do. With none, the row is hidden. It needs no permission and no network.

### 2.11 Profiles

60. Work apps and their shortcuts are searchable and have the work badge. While the work profile is paused:
    - its apps stay in the results, dimmed, and TalkBack says "paused" ([app-index-and-profiles.md](app-index-and-profiles.md) rule 39);
    - they sort last among equals;
    - tapping one opens the profiles spec's prompt to turn work apps on;
    - its shortcuts are left out.
61. Contacts, calendar and files come from the personal profile only in 1.0.
62. Private Space apps are searchable only on Android 15 or later, while DastLauncher holds the home role and the space is unlocked. They have the private badge, rank on text alone, and are never suggested. Their shortcuts are not searched in 1.0.
63. A locked Private Space shows nothing: no rows, no placeholder, no card, no count. If it locks while search is open, its rows disappear at once and the best match is decided again.
64. Usage records name the kind of profile (personal or work), not a device-specific identifier. Nothing about a Private Space item is recorded.

### 2.12 Privacy

65. The app has no `INTERNET` permission (maintainer decision, 2026-12-12: the ban stays). Typed text leaves DastLauncher only when the user opens a web chip, a typed-value chip or a result, and then it goes to the app that handles it.
66. No history of typed text exists. The only copy is the one that rule 5 keeps in memory for 30 seconds. Typed text is never written to a log.
67. The only stored trace of searching is the usage record of items that the user opened: an item key, a score and a last-used time. "Clear search usage" in settings deletes all of it. Setting "Ranking adapts" to Off stops recording and deletes it.
68. Contact and calendar data read for matching live in memory only, and are dropped when the permission is revoked, the source is turned off or the process ends.

### 2.13 Performance

69. Matching and ranking 500 apps takes less than 2 ms (a unit test checks the median). All sources together take at most 8 ms at the 95th percentile on the reference device. The rows are drawn in the next frame after the keystroke.
70. The search surface draws its first frame within 100 ms of the opening gesture ending.
71. Shortcuts, settings and contact names are read when search opens, not when the launcher starts and not while typing. Contacts are refreshed when their provider reports a change. The first read takes at most 500 ms for 2,000 contacts; after that, they answer together with the other sources. The file query starts 150 ms after the last keystroke and answers within 400 ms.

### 2.14 Choices made

| Choice | Instead of | Why |
|---|---|---|
| Swipe up opens search by default | Kvaesitso's swipe down | The keyboard comes from the bottom, and swipe down stays free for the notification shade |
| Restore the text for 30 s after closing | Kvaesitso's hold-to-close; openLauncher's two-step Back | Nothing to learn, and it also covers the Home button |
| No stored query history | openLauncher's frequent searches | Typed text can be a person's name; suggested apps cover the empty view |
| Tiers, with one typo tier that always ranks last | Kvaesitso's blended fuzzy score | Every result can still be explained and tested, and a correctly spelled name is never pushed down by a misspelled one |
| The match first, habits only for ties | A blended score; usage that moves a worse match up | The order can be explained, and the same text always gives the same first result (I1–I9) |
| Enter opens the first shown app | Waiting for contacts when the app matches only inside its name | What is first on the screen is what opens, at once (maintainer decision, 2026-12-25) |
| "Never" hidden apps cannot be shown from search | Kvaesitso's hidden chip; openLauncher's exact-name rule | A control that shows them would tell anyone holding the phone that something is hidden |
| Web and typed-value actions as chips by the field | Rows in the list | Late results cannot move them, and the thumb can still reach them |
| Contacts and events matched by our own matcher | The providers' filter queries | Their accent and case rules are not documented, and Czech names must match |

### 2.15 Images in results

72. Contact photos are read through the contacts provider into memory for the rows on screen, and released when the rows leave the screen. They are never given to a disk cache. Any image loader used for them is the shared factory with the disk cache off (notifications spec rule 35). The contact model overrides `toString()`, so that a name, number or email never appears in a log line, a crash report or a test-failure message (notifications spec rule 36).

## 3. States

| State | What shows | Way out |
|---|---|---|
| App index still loading | A loading row in the apps block; other blocks work | The typed text is applied as soon as the index is ready |
| No results | "No results" with the text; the default web chip is the best match | Enter searches the web; edit the text |
| Source failed or timed out | Its block is absent; no message | The next keystroke runs it again |
| Permission missing (contacts, calendar, files) | An outlined card in the block's place once the text is long enough for that source, but not beside a tool answer that was asked for (rule 9) | "Allow" asks for the permission, or opens the app's system settings page if the system no longer asks; "Turn off" disables the source |
| Not the home app | The same card in the shortcuts block; Private Space apps absent | "Set as home app" opens the system's home-app choice; "Turn off" |
| Work profile paused | Work apps dimmed; TalkBack reads "paused" | Tap to turn work apps on |
| Private Space locked | Nothing | Unlock it where the profiles spec says |
| App suspended | Row dimmed | Tapping lets the system show its explanation |
| Result gone or no app can open it | The row disappears if its item was removed; a tap that still lands shows a snackbar and search stays open | Install or choose a handler |
| Media access limited to chosen items (Android 14+) | Files searches only what was granted; no card | Change it in system settings |

## 4. Settings

| Setting | Default | Values |
|---|---|---|
| Search field position | Bottom | Bottom, Top |
| Open the keyboard with search | On | On, Off |
| Suggested apps on empty search | On | On, Off |
| Sources: shortcuts, contacts, calendar, device settings, files, calculator, unit converter, typed values, web search | Each on, except files off | On, Off (apps cannot be turned off) |
| Web search engines | DuckDuckGo enabled and default | Enable, disable, reorder, default, add, edit, delete |
| Launch when only one app matches | Off | On, Off |
| Ranking adapts | Normal | Off, Slowly, Normal, Quickly |
| Angle unit | Degrees | Degrees, Radians |
| Clear search usage | n/a | Action, confirmed in a dialog |

## 5. Accessibility

- **TalkBack.**
    - The field is labeled "Search".
    - The reading order is always: field, action chips, results (best first), filter chips, whatever the visual direction is.
    - A row announces its name, its kind (app, contact and so on) and its states (work, paused, private, hidden, best match).
    - After typing pauses for 500 ms, one polite announcement gives the number of results and the best match, at most once a second.
    - Call and Message on a contact row, and the app sheet on an app row, are custom actions.
    - A permission card is announced as a group with its two buttons.
- **Switch Access.** Search opens from the glance header button. Every row, chip and card button is a focus stop. Nothing needs a swipe: the back arrow closes, the clear button empties the field.
- **Large text.** At 200 % font scale, rows grow, names wrap to two lines and then truncate, chips scroll sideways, and tool results wrap. No row has a fixed height.
- **Reduced motion.** Opening and closing become a fade, rows do not animate into place, and the highlight changes without motion.
- **RTL.** The layout mirrors. Expressions, numbers and URLs are laid out left to right. The thumb side setting stays independent of text direction.
- **Keyboard.** Focus order is field, action chips, results, filter chips. Tab moves between these groups; arrow keys move the focus in the visual direction; Enter opens the focused item, or the best match while the field has focus; Esc clears the text and then closes.
- **Not color alone.** The best match has an Enter-key icon as well as its container color. Work, private, hidden and paused are icons with text alternatives. Every target is at least 48 dp.
- **Large screens.** At expanded width, search is a pane 480 to 640 dp wide on the thumb side, with home dimmed and inactive behind it. Tapping outside closes it and keeps the text as rule 5 says. The pane lies completely on one side of a hinge. With a hardware keyboard attached, the on-screen keyboard is not requested.

## 6. Platform notes

Checked against developer.android.com and source.android.com on 2026-12-12.

- **App shortcuts.** `LauncherApps.getShortcuts` and `startShortcut` (API 25) require `hasShortcutHostPermission()`. It is true for the current launcher and for the active voice interaction service. They throw `IllegalStateException` while the user is locked or not running. Confirmed.
- **App list and package visibility.** Search reads apps only from the launcher's app index. The `LauncherApps` reference says nothing about package-visibility filtering. So it is not confirmed that `getActivityList` returns every launchable app without `QUERY_ALL_PACKAGES`. Google Play's page on that permission lists "device search" as a permitted use and does not mention launchers. Verify on the emulator in M3.
- **Starting other apps and settings screens.**
    - Starting an activity with an intent needs no package visibility. The documented pattern is to start it and handle `ActivityNotFoundException`.
    - Knowing in advance whether a browser exists needs a `<queries>` entry for `VIEW` + `BROWSABLE` + `https`. Confirmed.
    - There is no public API to search the system Settings app, hence the fixed list. Each entry uses a public `Settings` action, from the API level where that action was added.
    - Whether the Settings app is visible for an advance check depends on the device, so entries are checked through `<queries>` entries or by trying them.
- **Contacts.** Reading needs `READ_CONTACTS`. `Contacts.CONTENT_FILTER_URI` gives type-to-filter by partial name. Confirmed. Its accent and case rules are not documented, so we use our own matcher. Work-profile contacts can be reached through `ENTERPRISE_CONTENT_FILTER_URI` (API 24), which needs a directory parameter and can be blocked by the IT admin. Confirmed; not used in 1.0. Not confirmed: whether the contacts provider is visible without a `<queries>` entry. The documentation names only "certain system packages, such as the media provider".
- **Calendar.** Reading needs `READ_CALENDAR`. `CalendarContract.Instances` returns occurrences in a time range, optionally with search terms. The reference warns that large ranges with many repeating events are slow, hence the 180-day window. An event opens with `ACTION_VIEW` on its `Events` URI with the begin and end time extras. The managed-profile URIs return nothing unless the profile owner allows the calling package. Confirmed.
- **Files.**
    - With scoped storage, other apps' files are readable only in `MediaStore.Images`, `Video` and `Audio`. That needs `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO` and `READ_MEDIA_AUDIO` on API 33 and later, and `READ_EXTERNAL_STORAGE` on API 29 to 32.
    - Other apps' downloads, and documents such as PDF or EPUB, need the Storage Access Framework (`ACTION_OPEN_DOCUMENT`). Confirmed.
    - So "files" in 1.0 means media plus the picker, and documents cannot be searched by name.
    - Google Play restricts the image and video permissions to apps whose core function needs broad access.
    - Not confirmed: whether a launcher's search qualifies; whether the audio permission is covered; whether search text can be passed to the system picker (no such option was found); whether a URI returned by the picker can be passed on to a viewer app with a read grant; and whether the media index ignores case for non-ASCII letters. Test the last three.
- **Private Space.** Needs the normal permission `ACCESS_HIDDEN_PROFILES` (API 35) together with the home role. When the space is locked, its user is stopped, and its apps must not appear on any surface. The state is read with `UserManager.isQuietModeEnabled`. Confirmed.
- **Dialing and clipboard.** `ACTION_DIAL` opens the dialer and needs no permission; `ACTION_CALL` needs `CALL_PHONE`. Android 13 (API 33) and later show a system confirmation on copy, and the documentation asks apps not to add their own. Older versions need app feedback. Confirmed.
- **Transliteration.** `android.icu.text.Transliterator` is available at our minSdk, but its reference does not promise which transliterator IDs a device ships. Check at start-up and fall back to accent folding alone. Not confirmed.
- **Keyboard composition.** We found no documentation that guarantees that keyboards follow the no-suggestions request and stop composing Latin words. If a keyboard keeps composing, auto-launch waits until the word is committed. Test with Gboard and one other keyboard. Not confirmed.

## 7. Data

- **Database:** usage records with item kind, item key (component name, shortcut ID, contact lookup key or settings key), profile kind, score and last-used time. No typed text, no names, nothing from Private Space.
- **Settings store:** everything in section 4, including custom engines.
- **Memory only:** normalized names, contact names and numbers, the calendar window, results, and the text kept for 30 seconds.
- **Backup:** the settings in section 4 are exported. Usage records are not exported: they describe behavior, contact keys do not survive a move to another phone, and ranking relearns within days.

## 8. Acceptance criteria

1. Every row of the table in 2.7 passes as a table-driven test of the ranking function, given names, usage scores and item states.
2. Invariants I1 to I9 hold in property tests over generated names, texts and usage scores.
3. Normalization tests cover rules 13 to 19, including "Šachy", "ČHMÚ", "Chytrá domácnost", "WhatsApp", "PDFReader", a Cyrillic name, and a device without transliteration.
4. Usage tests cover rules 23 to 25: level boundaries, halving at each speed, the favorite and starred floor, Off.
5. Every row of the table in 2.10 passes under the stated locale, and rules 45 to 53 each have at least one test.
6. Typed-value tests cover rules 55 to 57, including "777-123-456", "100-50", "112", "+420 777 123 456", "3.14" (not a URL) and "ahoj.cz".
7. With fake sources that throw, never answer or answer late, all other blocks render, no error appears, and results for an earlier text are never rendered after a later keystroke.
8. A late streaming answer does not change the position of any app, tool, shortcut or settings row. A tap within 300 ms of a row changing under it opens nothing.
9. Enter opens the right thing for each candidate kind in rule 29, and an Enter pressed during the wait of rule 30 acts once on the final best match.
10. Auto-launch is off by default. When on, it fires in the case of rule 40 and does not fire while composing, after a deletion, on restored text, for a hidden app, or when two apps match.
11. Close and reopen within 30 seconds restores the text selected; after 30 seconds, or after opening a result, the field is empty.
12. Each permission card grants or turns off its source, and the card does not return afterward.
13. A search-only app is found with its badge; a never-shown app is not found by its exact name; neither appears in suggestions.
14. With Private Space locked, no text returns one of its apps. After unlocking, searching and locking again, the database contains nothing about them, and locking while search is open removes their rows.
15. Paused work apps are dimmed, sort last among equals and open the turn-on prompt.
16. After a scripted search session, no file in the app's data directory contains the typed text, and the merged manifest has no `INTERNET` permission.
17. "Clear search usage" returns every item to level 0, and example 5 then passes on the device.
18. A web search for "žluťoučký kůň & co" opens the browser with the text correctly encoded; with no browser installed a snackbar appears and search stays open.
19. Screenshot tests pass for both field positions in light, dark, 200 % font scale and RTL; with animations disabled every state is reachable; at expanded width the pane is on the thumb side and does not cross a hinge.
20. With TalkBack, the reading order is field, chips, results best first; with Switch Access, a result can be opened from home without a gesture; with a hardware keyboard, typing on home, arrows, Enter and Esc work as specified.
21. The M4 benchmark records the targets of 2.13 and they are met on the reference emulator.
22. Switching the system language between Czech and English rebuilds the index, and the device-settings entries are found by their names and synonyms in both languages.

## 9. Out of scope for 1.0

The following are out of scope:

- online sources and in-app web suggestions (Wikipedia, places, website previews, currency rates, suggestions from a search engine), because the app has no network;
- learning which result was chosen for a given text;
- stored search history;
- tags;
- custom intents and in-app search;
- matching words in a different order ("maps google");
- pinyin initials and Japanese readings;
- work-profile contacts and events;
- Private Space shortcuts;
- direct calling;
- searching documents by name or any file by content;
- alarms, timers and events from a typed time or date;
- number bases;
- compound quantities ("5 ft 10 in");
- expressions inside a conversion;
- UK imperial volumes;
- voice search;
- search as an overlay above other apps.

## 10. Open questions

1. **Field at the bottom with results growing upward, by default?** Recommended: yes. Principle 1 asks for frequent actions in the lower two thirds of the screen. With the keyboard open, a field at the top puts the best results out of the thumb's reach. Top stays available as a setting.
2. **Files on Google Play.** The image and video permissions need a Play declaration that a launcher may not get. Recommended: keep files off by default; in the Play build search audio only and keep "Browse files"; the F-Droid and GitHub builds search all three.
3. **Default web engine.** Recommended: DuckDuckGo, in line with principle 5, with the full list one tap away in settings.
4. **Work-profile contacts and events.** The platform offers them through managed-profile URIs, if the IT admin allows it. Recommended: not in 1.0; revisit with real work-profile users.
5. **Package-name matching (T7).** It lets English words find apps on a Czech phone, at the cost of some weak matches. Recommended: keep it, and review it after the maintainer has used it on the Czech-language test phone.
6. **Remembering the choice per text** (typing "s" and picking Spotify makes Spotify first for "s" next time). It helps muscle memory more than anything else, but it needs typed prefixes stored on disk. Recommended: after 1.0, opt-in.
