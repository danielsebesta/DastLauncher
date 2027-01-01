# Settings, backup and onboarding

Covers milestones M3 (onboarding, settings shell), M7 (settings search, lock-out detection, backup) and M9 (Play disclosures). Source: the official documentation named in section 6.

## 1. Purpose

The user installs DastLauncher and goes through one short guide. It covers:

- what the launcher can do;
- where the user comes from;
- making DastLauncher the home screen;
- a clear yes or no to each access it can use.

After that, nothing is asked until a feature needs it. Every option is in one settings area. The area can be searched by any word the user is likely to type, changes take effect at once, and no configuration can hide settings or search. The whole setup fits in one file that the user owns. It restores on another phone, and it carries no device-specific IDs and nothing from Private Space.

## 2. Behavior

### The setup guide

The guide replaces the old Welcome, Ready and picker screens and the rule that onboarding never asks for access (maintainer decision, 2026-12-22). Its rules are numbered S1–S14.

S1. DastLauncher declares a second entry point labeled "DastLauncher" that appears in other launchers' app lists. Opening it shows the guide while the guide is unfinished, and settings afterwards. Without it, a newly installed home app has nothing to open.
S2. The guide shows one step per screen, with a segmented progress bar and Back at the top and one filled button at the bottom. The steps are, in order:

| Step | What it does | Continue is enabled |
|---|---|---|
| Welcome | A live demo of home and the alphabet rail; says that there is no account, no ads and no internet access | Always |
| Origin | "Start fresh", "From another launcher", "Restore a DastLauncher backup" | After a choice |
| Gestures | A looped demo of tap, swipe, hold and reorder; each can be chosen | Always |
| Look | The icon shape on the wallpaper's own colors; the choice is saved at once | Always |
| Home app | Makes DastLauncher the home app, or lets the user try it first | With the home role, or after "Try it first" |
| Access | Notifications, app usage, calendar, Bluetooth | After every one is settled |
| Favorites | The app picker with suggestions | With at least one favorite |

S3. **Demos are the real thing.** The home demo draws the real rail and bubble with the phone's own personal, visible apps, and responds to the user's finger. The look demo shows the real icons. Work, hidden and Private Space apps never appear. Each demo is one TalkBack stop with a sentence that says what it shows.
S4. **Coming from another launcher.** The step offers a quick way to rebuild the list. The favorites step lists the default apps, already ticked, and the most used apps first, and tells the user to tick what was on their previous home screen. No text in the app names another launcher (maintainer decision, 2026-12-24).
S5. **Restoring a backup** uses the import flow (rules 51–62) without leaving the guide. The report is shown as in Settings. After the report is closed, the Look and Favorites steps are left out, because the backup already decided them. If the restore is canceled, or changed nothing, the guide stays on the step.
S6. **The home app step can be put off.** "Try it first" moves on without the home role, and the guide then ends on a home that works as rules 9 and 10 say (maintainer decision, 2026-12-31; it replaces a step that could not be skipped). The main button opens the system's home-role dialog. If the role is unavailable, or was declined twice in a row, the button opens the system's default-home-app screen, because the system may stop showing the dialog. After a decline, a card explains what to choose and where. If the role is lost before the guide ends, the user is brought back to this step, unless they chose to try first.
S7. **Access.** Each access has a card that says what it is for and offers two answers, "Allow" and "Don't use now".

- "Allow" opens the system dialog or page.
- The answer can be changed until access is granted. A granted access is taken back in Android or in the settings of its feature.
- An access is settled when it is granted or put off. It is never settled by itself. The line above the button counts what is left.
- Putting off the calendar or Bluetooth turns its line in the header off, and granting it turns the line on.
- Notifications and app usage have no switch: what needs them stays hidden until access is granted.
- Access that Android already granted is shown as allowed.

S8. The state is read again on every resume, so a card changes as soon as the user comes back from a system page. For a runtime permission that Android no longer asks about, "Try again" opens App info.
S9. Android can block access for apps installed outside a store: notification access on Android 13+, and usage access on Android 15+.

- When the install source says so, the notification card opens the guide of rules 21–23 after the first failed attempt.
- In the same case, the usage card says the same in one sentence with a link to App info.
- Otherwise either card offers "Is Android blocking it?".

S10. **Favorites.** The phone, messages, camera and browser apps are ticked at the top.

- They are the apps that the system itself uses for a call, a text message, a photo and a web link, read without any permission.
- Where the system would ask which app to use, an app that came with the phone goes first.
- An app that serves two of these uses is listed once.
- With usage access, the most used apps of the last 28 days follow, unticked, up to eight suggestions in all. Other launchers are left out.
- Search finds every other app.

S11. The guide keeps its place and answers through a rotation, a restart and a visit to Settings. Ticked favorites are kept until the guide is closed from Recents. Pressing Home before the guide ends opens it again, because home would be empty.
S12. Finishing marks the guide as done, dismisses the setup tips and opens home. Home appears finished and holds the chosen favorites. Android covers a starting home screen with a plain window and does not allow a transparent one, so on Android 12+ that window has a dark tone of the wallpaper instead of white. No further hint follows: the live demo replaces the rail hint that home used to show. The guide never comes back by itself; resetting settings does not bring it back.
S13. "Setup guide" in the Backup and guide group of the settings root opens the guide again as a tour. The tour can be closed at any time, the home app step can be passed, and the favorites step appears only for "From another launcher".
S14. **Moving between steps:** a step slides a quarter of the width and fades, forward toward the end edge, and the other way when going back. With reduced motion, or with the system's animations off, steps change at once and each demo is a still picture.

### What's new after an update

W1. The text is the Fastlane changelog of the version, `fastlane/metadata/android/<locale>/changelogs/<versionCode>.txt`. The build packs these files into the APK, the stores show them, and the release workflow puts the English one on GitHub. So there is one source and no request at run time.
W2. The app reads a small part of Markdown: headings, list entries and bold text. Anything else is shown as it is written. Compose draws it, never a web view, and links are not active.
W3. The language is the app's language, then the user's next languages, then English. A version without a file, or with an empty file, shows nothing and counts as seen.
W4. The sheet opens at the first idle moment on home after an update: home is resumed, focused and at rest, no widget is being resized, and nothing has been touched for a second and a half. The check starts only then, so a cold start does no extra work.
W5. The title names the installed version. When versions were skipped, their notes follow under "Earlier changes", newest first.
W6. The cross, "Got it", Back, a tap outside, a swipe down and the Home button close the sheet. The Home button only closes it and runs no Home action. Closing stores the version code, and the same version never opens the sheet again.
W7. A clean install stores its version code when the setup guide ends, so the guide is not followed by news. A user who installed before this feature existed sees the notes of the installed version once.
W8. "What's new" on the About page opens the same sheet with every version that the APK contains.

### Without the home role

9. Without the role, these work: app list and rail, launching, favorites and folders, hiding and renaming, search (except app shortcuts), Previews and media controls, widgets, settings and backup.
10. These need the role and show this instead:
    - App shortcuts in the App sheet show one line saying they appear when DastLauncher is the home screen, with a "Set as home" text button.
    - The shortcut search category is left out.
    - Pin requests never arrive.
    - The work Profile shows its paused or running state but no pause control.
    - Private Space is not shown, and on Android 15+ Settings > Profiles and privacy says why.
    Without the role, the settings root starts with "Set as home app" and "Try DastLauncher". The second opens home in DastLauncher's own task. Back at rest then leaves DastLauncher, because it is not the screen that Home returns to.
11. The role is checked again on every start and resume. If it is lost, the user is moved to the state of rule 10 with no dialog.

### Leaving DastLauncher and reaching settings

12. Settings > Home screen starts with "Default home app", which states whether DastLauncher holds the role and opens the system's default-home-app screen. This is how the user returns to the system launcher; uninstalling DastLauncher also does it.
13. No setting can turn off these routes to settings:
    - the settings row at the end of the App list;
    - a "DastLauncher settings" search result;
    - the DastLauncher entry in another launcher (rule S1);
    - the DastLauncher entry in its own app list, which is never hidden, renamed or uninstalled from its sheet ([app-index-and-profiles.md](app-index-and-profiles.md) rule 62);
    - the app-preferences gear, where the system shows one.

    The home menu (by default, long-press on empty space) adds a "Settings" item.
14. Pressing Home while settings is open returns to home; before the guide has ended it returns to the guide (rule S11). Settings and the guide run in their own activity and task (rule 69), so they stay in Recents where the user left them and reopen at the same place. Leaving for a system screen (permission page, file picker) keeps the place the same way. Back from the root of settings returns to home.

### Permissions and special access

15. Outside the setup guide (rule S7), nothing is requested unless the user has just done something that needs it. Each such request starts with an explanation sheet: a modal bottom sheet with a title, why the access is needed, what stays private, a filled "Continue" and a text "Not now". "Continue" opens the system dialog or page.
16. When the user returns from a system page, DastLauncher reads the state again and updates the row or card in place. It never asks again on its own.
17. Every feature switch backed by a permission stores the user's intent separately from the grant. With the intent on and the grant missing, the row reads "Needs access" with a "Grant" button and the feature shows its missing state. Granting access later restores the feature without new configuration.
18. For a runtime permission that the system will no longer show a dialog for, "Continue" opens DastLauncher's App info page, with one line saying which switch to turn on.
19. The 1.0 scope needs exactly these:

| Access | Kind | Asked when | Explanation intent | Denied or later revoked |
|---|---|---|---|---|
| Home role | Role | Setup guide; "not home" card; Settings > Home screen | Become the screen Home opens; unlocks shortcuts, pin requests, profile controls | Rules S6, 10, 11 |
| Notification access | Special access, restricted | Setup guide; Settings > Notifications; the card in the Row popup's notification area | Show each app's newest notification and control playing media; content stays in memory, is never saved, and cannot leave the phone | Previews, Row popup notifications and media controls hide; the row shows Off |
| Contacts | Runtime | Turning on Contacts in Settings > Search; the card in search | Find people by name or number as you type | The card offers "Allow" or "Turn off" (search spec). Turning the Contacts switch on in Settings asks at once; a refusal turns the switch back off, and while access is missing the switch reads off with "Needs access to contacts" |
| Usage access | Special access, restricted since Android 15 | Setup guide; Settings > Search and Home, where a feature uses it | Suggest the most used apps and count screen time; read on the phone, never sent | Suggestions fall back to what was opened from DastLauncher; row shows "Needs access" |
| Bluetooth | Runtime since Android 12 | Setup guide; turning on the Bluetooth line | Show the battery of connected headphones or a watch | The line asks for access or stays off (glance spec) |
| Steps | Runtime, Android 14+ (Health Connect) | Turning on Steps in the home menu or in Settings > Clock and header | Show the steps of today next to the date | The switch stays off (glance spec) |
| Calendar | Runtime | Setup guide; turning on Calendar in the header's menu | Show the next event | The header offers "Show next event", which asks again (glance spec) |
| Notifications | Runtime since Android 13 | Turning on the scheduled summary | Post the summary, with counts only | The summary is not posted; a dialog leads to Android's settings |
| Accessibility service | Special access, restricted | Choosing "Lock screen" for a gesture or the Dast Button; Settings > Gestures > Lock screen service | Used only to lock the screen; reads nothing on screen. Shown as the prominent disclosure before the system page | Gesture stays bound; using it shows a snackbar (gestures spec) |
| Widget binding | System consent per provider | Adding a widget; setting up an imported widget | System dialog only, with its "always allow" option | Widget is not added; snackbar says so (widgets spec) |
| Uninstall | Install-time | Never; the system confirms each uninstall | None | Not applicable |
| Hidden profiles | Install-time | Never | None | Private Space handling (profiles spec) |
| Status bar | Install-time | Never | None | Opens the notification shade and the quick settings (gestures spec) |
| NFC | Install-time | Never | None | Reads the tag of a mode (rule 25d) |
| Wallpaper | Install-time | Never | None | Sets the wallpaper of a mode (rule 25e) |

20. DastLauncher declares no internet, all-files or all-packages permission.

### Restricted settings on Android 13+

21. On Android 13+, DastLauncher reads its own install source. When the source is a local or downloaded file, the explanation sheet for notification access becomes a three-step guide. Otherwise the sheet shows the plain flow plus a link "Blocked by 'Restricted setting'?" that opens the same guide.
22. The steps of the guide:
    - Step 1, "Open the setting": opens the system page, where the system shows its "Restricted setting" message.
    - Step 2, "Open App info": the guide says to open the menu, choose "Allow restricted settings" and confirm with the screen lock.
    - Step 3, "Try again": opens the system page again.

    Each step shows a tick once done, and the guide closes when access is granted.
23. The guide says plainly that Android does this to apps installed outside an app store and that DastLauncher cannot skip it.

### Settings structure

24. The settings root shows, from the top, the search bar, 8 dp below the title, and the six groups of rule 25.
25. The root lists the sections in six groups. Each group is one card without a heading. Every row has an icon and a second line of two to four words that says what is inside, never a current value (maintainer decision, 2026-12-23).
    - **Appearance:** Theme & wallpaper (theme, pure black, wallpaper dim, icon size and spacing); Icons (icon style, icon packs, icon shape, missing icons, contrast, invert colors); Text & language (font, font size, language).
    - **Home:** Home screen (default home app, favorite names, suggested apps, hidden apps, status bar, rotation); Alphabet rail (letter size, letter spacing, show the rail, letters on Home, thumb side, haptic feedback, sort by usage); Clock & header (clock style, clock and date taps, Bluetooth, steps, weather); Dast Button; Modes.
    - **Notifications:** Notifications (access, Do Not Disturb, scheduled summary and its times, group quiet notifications).
    - **Controls:** Gestures (actions, lock service); Search (web search engine, contacts, suggested apps, calculator).
    - **Backup:** Backup & reset; Setup guide; Profiles & privacy (Private Space), listed only where the phone supports Private Space.
    - **About:** About DastLauncher (version, What's new, Wallpapers, Restart launcher, app info, license, source; Wallpapers opens the official gallery in the browser). The logo on top is drawn in the theme's colors, so it follows the wallpaper.
25a. A setting is in one place only. A row that only runs an action (Setup guide on the root, What's new and Restart launcher on About) runs at once, also from settings search.
25b. "Restart launcher" ends the launcher's process and opens home in a new one. It writes and deletes nothing and needs no confirmation. It is an orderly exit, so the crash history that opens the recovery screen does not count it.
25c. **Wording and rhythm** (maintainer decision, 2026-12-23). Settings read like the system settings:
- a title of one to four words;
- under it, at most one line: either the value of that one setting or a short note.

A note that repeats the title is left out. A row has no values joined with dots, no sentences and no sample text. `SettingsRowRhythmTest` checks in every language that no text on a settings page takes more than one line at the default font size.

25d. **A mode's NFC tag.** "Bind tag…" in the mode editor opens a dialog that asks for the tag.
- The phone reads tags only while this dialog is open and in front. Nothing is written to the tag.
- The tag's number goes into the draft, so it is stored with "Save". A tag that belonged to another mode moves to the saved one.
- A tag with a random number (four bytes starting with 08, as phones and bank cards send) is refused in the same dialog, because it could never be recognized again.
- With NFC off, the dialog leads to the system's NFC settings and starts reading as soon as NFC is on.
- Once read, the tag is ignored until it is taken away, so no other app opens for it.
- Home reads tags only while a mode has one.

25e. **What a mode changes.** "Favorites in this mode" and "Hidden in this mode" open a list of the apps with a search field; ticks go into the draft at once, favorites in the order they were ticked. Private Space apps are never offered. A mode without favorites of its own keeps those of Home, so a mode that only hides apps or changes the wallpaper never empties Home. Choose the system wallpaper, pure black, the theme surface, slate, moss or clay. Solid backgrounds are drawn only on Home, with status bar icon contrast based on the background.
25f. **Introduction to modes** (maintainer request, 2026-12-24). While there is no mode, the Modes page explains them on four cards to swipe or to walk through with "Next": what a mode is, fewer distractions, the schedule, and the NFC tag (left out on a phone without NFC). Under them, "Detox" (no schedule), "Work" (weekdays 9–17) and "Evening" (every day 20–23) open the editor with a name, a schedule and hidden apps (rule 25f.3) filled in, and "Add mode" an empty one; nothing is stored before "Save". The cards and their dots move with the expressive scheme, an exception to rule 30 (maintainer request, 2026-12-24). With the first mode saved the cards give way to the list. It is the one settings page with text longer than a line (rule 25c).
25f.1. **Mode previews** are available from the mode list and Home switcher. Preview the visible app favourites, app list, wallpaper and dimming without changing the active mode. A preview omits Private Space, hidden apps and paused profiles. It never launches an app or sets a wallpaper.
25f.2. **Focus timer.** Pin a mode indefinitely or start it for one or two hours from the Home mode switcher. When the timer ends, reevaluate automatic activation. A manual pin or timer takes priority over NFC, then Do Not Disturb, then a time schedule. Apps hidden by the active mode stay out of app and shortcut results. New eligible notifications from those apps go to the quiet summary. Urgent alerts, conversations and app exceptions that keep notifications in the shade retain their original delivery.
    While a mode with a known end is on, Home shows it under the date, for example "Detox until 2:00 PM" ([glance-header.md](glance-header.md) rule 3). The end is known for a timer and for a schedule that stops within a day; a later end would need a date too. A mode higher in the list ends the one below it when its own schedule starts. A pinned mode, an NFC tag and Do Not Disturb have none, so they show no line. The mode switcher also says when a timer ends, and calls only a mode without a timer pinned.

    **No mode** (maintainer decision, 2027-01-01). The first choice in the Home mode switcher and in Settings shows the normal Home with all apps.
    - It holds against a running schedule and Do Not Disturb. It ends when the next schedule starts, or when Do Not Disturb turns on again and a mode follows it. Tapping the NFC tag of a mode also ends it and starts that mode.
    - Saving or deleting a mode while "No mode" is chosen counts the next start again.
    - The last choice, "Follow schedule", hands the modes back to the schedule, Do Not Disturb and NFC tags. It shows only when a mode has a schedule or follows Do Not Disturb. With Do Not Disturb alone it is called "Follow Do Not Disturb".
    - Without such modes, "No mode" only removes the pin.
    - The end of "No mode" and of a focus timer is checked against the clock at least once a minute while the phone is awake, so sleep does not delay it.

    **Leaving a mode.** On Home and in Settings, a choice that ends a mode that hides apps first shows the breathing pause of the "Pause before opening" setting, for as long as that setting says. The pause cannot be skipped: "Leave mode" works only when it ends. "Stay in mode", Back and Home keep the mode. If the mode ends or changes during the pause, the pause closes and the choice is dropped. This includes a mode pinned without a timer (maintainer decision, 2027-01-01). There is no pause for a mode that hides no apps, for picking the same mode again, or for "Follow schedule" while the schedule of the mode is running, because the mode stays on.

    **The breathing pause** (maintainer decision, 2027-01-01) is the same before a flagged app and before leaving a mode.
    - It lasts whole breaths of about 5 s. A breath opens for 44 % of its time, holds for 6 % and closes for 50 %.
    - Three Material shapes (soft burst, flower, cookie) grow out of circles and turn against each other. The outer ones follow the inner one 140 ms and 280 ms later. At the end the flower springs half open.
    - Short taps come faster and stronger with the inhale, and fade with the exhale. A confirming tap ends the pause. They follow the haptics setting and need no permission.
    - "Open app" or "Leave mode" fills as the time passes. Until it is full it is disabled, and TalkBack reads how long is left.
    - There is no "Skip pause". "Not now" or "Stay in mode" is always available.
    - With reduced motion the flower stands still; the words, the taps and the button go on.
25f.3. **Distracting apps** (maintainer decision, 2026-12-31). Android has no category for most of these apps, so the app has its own list of package names (`DistractingApps`). It works offline and is written for DastLauncher, not copied from another project.
    - The templates start with the installed ones hidden: social networks, short videos, video streaming, and open-source clients of the same services. The template says how many, for example "Hides 6 apps". Nothing is stored before "Save".
    - "Hidden in this mode" shows them first, under "Often distracting", for every mode. WhatsApp, Messenger, Telegram and Discord are there too, but no template hides them, because people need them to reach each other. A search shows one list without headings.
    - Games are not on the list yet: Android knows their category, so they can become a choice of their own.
    - Next to saved modes, the "Detox" template stays on offer in its own group, "Start with", until a mode has that name.
    - A mode puts apps out of sight. It cannot stop a link or a notification from opening one, so no text says "blocked".
25g. **Illustrations** are compact, decorative drawings in `:core:designsystem`. Each scene has one subject on a soft scalloped background. Only the NFC guide shows a phone, to explain where to hold the tag. Use the wallpaper theme’s `primaryContainer`, `primary`, `tertiary` and `onTertiary` roles, including in dark and pure black themes. The 128 × 88 drawing uses a width of 112 dp in empty states, sheets and settings, and 144 dp in setup and mode guides. TalkBack skips the artwork. The background turns once a minute while at least half the picture is visible and stays still with animations disabled. The dialog that asks for a tag (rule 25d) shows the one with the back of the phone, or only an NFC icon in a window lower than 480 dp or with a font scale of 1.5 or more, so the instructions keep their room. Others stand on the origin, home app, and access steps of the setup guide, the guide to restricted settings, What's new, Backup, the steps privacy page, the notification summary without notifications, a folder without visible apps, and a search without results. The origin, home app and access steps of the setup guide leave their picture out under the same conditions as the tag dialog, so the choices stay in reach. The first step of the setup guide keeps its live demo (maintainer request, 2026-12-24).
25h. **A mode and Do Not Disturb** (maintainer request, 2026-12-25). "When Do Not Disturb is on" in the mode editor turns the mode on with the phone's Do Not Disturb, whoever turned that on: the user, a schedule of the system or a system mode. Nothing is changed in the phone, only read, and that needs no permission; while no mode uses it, it is not read at all. The order is: a mode pinned by hand, then the tag, then Do Not Disturb, then the schedule; Do Not Disturb turning on or off ends the mode of a tag, as the start or end of a schedule does. One mode at a time follows it, and the switch moves to the mode saved last. The schedule and this switch share the group "Automatic".
26. Every change takes effect immediately and is saved; there is no Save button. A value that fails to save reverts and a snackbar says so.
27. Controls: a switch row for on/off (the whole row toggles); a slider with its value shown for ranges, where whatever the page or sheet shows of the change follows the thumb at every step and never waits for the finger to lift; a connected button group for two to four short exclusive choices; a list picker (row showing the value, opening a dialog of radio buttons that applies on tap) for longer choices; a reorderable list with drag handles and move actions for ordered choices; the app picker for app targets. Destructive actions are error-coloured text buttons with a confirmation dialog.
28. Alphabet rail opens with a card that shows the upper part of the rail in its real size, with the letters the user has, on the chosen side. The card follows the "Letter size" and "Letter spacing" sliders while they move, and the choice is saved when the finger lifts.
29. **Post-1.0** (1.0 settings are one pane at every width). On windows 840 dp and wider, settings use list-detail: sections on the start side, the open section beside them; neither pane spans a hinge. Narrower windows show one pane at a time. Settings follow the layout direction and are not mirrored by thumb side, because they are read, not thumbed.
30. Settings stay calm: standard motion only, no expressive shapes. There are two exceptions. The rail in the Alphabet rail preview spreads on the expressive spring as the rail on Home does, and at once with animations off. The cards of the introduction to modes move with the expressive scheme (rule 25f).

### Settings search

31. One search bar covers every row of every section. It matches row titles, summaries, section names and hidden synonyms, ignoring case and accents, in the current UI language and also in English, so "dark" works in Czech.
32. Synonyms cover the words that people know from other launchers: left-handed, drawer, dock, badges, dots, night mode, wallpaper, lock, double tap, export, restore, language, jazyk and similar.
33. Results show the row title and its section path. Choosing one opens the section, scrolls to the row and highlights it for a moment. A row of the mode editor opens the editor of the active mode, or else of the first mode, and highlights the row there; with no mode yet it highlights "Add mode". If nothing matches, the page shows "No settings match" and the query.
34. The same index provides the launcher's own settings results in global search (search spec).

### Lock-out detection

35. The App list cannot become unreachable: with the rail hidden, the column still scrolls, and home has "Open app list" as an accessibility action.
36. Search stays reachable with every gesture binding set to Nothing: the open app list always has the Search button ([gestures.md](gestures.md) rule 47).
37. Icons always show on favorite rows. Only the names can be turned off.
38. If a file to import would hide both the icons and the names of favorites, DastLauncher turns the names back on, and the report says so.

### Hidden apps

38a. Home screen > "Hidden apps" shows how many entries are hidden ("None hidden" when none) and opens a page with every hidden personal and work entry that is installed.
- The entries are in A–Z order, with icon, name, work badge and level ("Hidden from app list, found by search" or "Hidden everywhere").
- Tapping an entry offers the three levels in the words of the app sheet. The eye button returns it to the app list with one tap.
- Every change is announced in a snackbar with Undo.
- Private Space entries and DastLauncher's own entry never appear.
- With nothing hidden, the page shows an illustration and how to hide an app.
- Back from the page returns to Home screen, and the settings search finds the row.

### Thumb side, language, reset

39. The alphabet's "Position" (thumb side in these specs) is a physical edge. It is Right by default in every locale, because handedness does not change with script direction.
    - Left mirrors the rail and what is attached to it: rail, letter bubble, search results, App sheet actions, Row popup placement and widget placement. The favorites and the list stay left-aligned, after the strip.
    - It changes live.
    - The row swipes are named by their direction, "Swipe row right" and "Swipe row left", and keep their actions when the position changes.
    - No setting names the thumb (maintainer decision, 2026-12-23).
40. Text and language > Language opens the system's per-app language page on Android 13+, which offers the languages DastLauncher is translated into. On Android 10–12 the row is disabled and says that DastLauncher follows the system language.
41. Backup and reset > "Reset all settings" restores every default in section 4. Favorites, folders, renames, hidden apps, icon choices, widgets and usage history stay; the confirmation dialog says so. A snackbar offers Undo for the rest of the session.
42. Settings > Gestures has its own "Reset gestures" with a confirmation. A reset for every other section is not built yet (section 9).

### Export

43. Backup & reset > "Export backup" opens the system's create-document picker with a suggested name made of DastLauncher, the word backup and the date. The file is written, and a snackbar names it.
44. Included: settings, favorites and their order, folders, renames, hidden apps with their level, icon choices, widget placements by provider, size and position, listed shortcuts with their favorite, folder and rename placements, modes, and the web search choice. In detail:
    - **Settings:** every value of section 4 that is the user's choice, among them the alphabet rail (thumb side, show the rail, letter size, letter spacing, "Show letters on Home", tick per letter), Home (labels, suggestions, sorting by use, dim, block offset, status bar, rotation), the Dast Button, gestures, the clock and header (style, the dot clock's brightness, dot size, seconds and date, taps, next event, alarm, timer, weather, battery, the Bluetooth line switch), search (Enter opens a single match, contacts, calculator, suggestions in the empty field, the web search engine), notifications (Do Not Disturb, the summary and its times), music apps, the usage breaker's apps and pause, theme, font, font size, icon shape, icon packs and the global icon adjustments.
    - **Icon choices:** per app, the chosen icon (app icon, icon from a pack, symbol or letters) and its adjustments (invert, size, thickness, background, original colors), written in the icon-choice notation of rule 50c. A picture picked from the gallery is not included: it is a file on this phone.
    - **Widgets:** provider, profile kind, surface, host app, height, full width, in place of the clock, filling the screen, order, and the stacks with the order of their pages.
    - **Modes:** name, order, favorites and hidden apps in their order, the schedule, following Do Not Disturb, and, only in a password-protected file, the NFC tag (rule 50b).
45. Never included:
    - notification content;
    - anything about Private Space apps (also the switch that hides it when locked);
    - permission grants and the home role;
    - widget IDs and profile IDs;
    - caches and crash data;
    - a mode's wallpaper (a picture permission granted on this phone only);
    - a mode's NFC tag number, unless the file is password-protected (rule 50b);
    - Bluetooth device addresses with the names and icons given to them;
    - an imported font file;
    - the icon picker's history;
    - the open page of a widget stack;
    - a pinned mode;
    - the state of this installation (install ID, setup guide progress, What's new, the Undo copy).

    The search usage store is left out together with the usage history of rule 46. Exported records are filtered by Profile even though Private Space data is never stored, so a bug cannot leak it.
46. Usage history is not exported, because it shows habits, and ranking relearns within days.
47. The backup page says in one line that backups are plain text unless an export is protected with a password.
    - After the save picker returns a document, an optional password step asks twice for a password. If both fields are empty, the plain file is written. A mismatch is refused in place.
    - The confirmed password is passed as a char array that the page wipes after the write.
    - The encrypted file is the versioned header plus AES-256-GCM ciphertext (PBKDF2-HMAC-SHA256, 600k iterations). It is still one file that the same pickers handle.
    - Building, encrypting, decrypting and reading the file never run on the main thread, so the page keeps showing its progress line.
    - A confirmed export is finished even if the user leaves the page.

### Format guarantees

48. The file is one UTF-8 JSON document with a format name, an integer format version, the app version that wrote it and the date written. It contains no device identifiers.
49. Every DastLauncher version reads every format version since 1.0. Each format version has a committed sample file and a test. A field keeps its meaning forever; a changed meaning gets a new field.
50. Readers ignore unknown fields and use the default for an unknown value. A file from a newer format version is read on a best-effort basis. Apps are stored by package, activity and Profile kind (personal or work); shortcuts by package, shortcut ID and Profile kind; settings by stable names that do not depend on the storage layout. Files over 5 MB are refused.
50a. **New fields for new meanings.** Up to 0.1.7, the writer filled some setting names (for example `search_contacts`) with their default instead of the user's value, so a reader cannot trust them.
- The values carried since 0.1.8 therefore have their own names: `rail_shown`, `rail_letters_on_home`, `home_suggestions`, `home_sort_by_usage`, `search_source_contacts`, `search_source_calculator`, `search_empty_field_suggestions`, `clock_dots_brightness_percent`, `clock_dots_size_percent`, `clock_dots_seconds`, `clock_dots_date`, `glance_bluetooth`, `usage_breaker_apps` (entries `package/activity/personal|work`) and, since weather arrived, `glance_weather_unit` (auto, celsius, fahrenheit).
- If a file lacks one of these fields, that value on this phone stays as it is. So a backup from 0.1.7 or older never resets what it did not contain.
- A file without `glance_weather_unit` is older than the weather feature: its `glance_weather` off and empty `glance_weather_package` are writer defaults and are ignored.
- The shared weather token and the last update are never exported.
- The older rail size (`rail_size`: compact, default, large) is converted to the letter size slider as the running app does it: Compact and Large as 15 and 23 sp across the whole height, Default as the current default.
- "Rail moves with your finger" was never in a backup.

50b. **NFC tags.** A tag is a physical object and also works with a new phone, so a mode keeps it in a password-protected export (maintainer decision, 2026-12-25).
- The tag number is a hardware identifier that a plain-text file would expose. So an export without a password leaves it out, and the password step says so.
- A mode restored from such a file has no tag, and the editor shows "Bind tag…" again.
- The copy of rule 59 stays inside the app and contains the number, so "Undo last import" brings the tags back.
- A number that is not a tag number is ignored, and the mode is restored without it.

50c. **Icon-choice notation.** Icon choices are written in the section `appIcons`. Each one is stored as `notation`, the same versioned text that the launcher keeps for it (for example `3|mono|W|T|c=size=120`), which every later version can still read. A choice from a pack also has `packPackage` and `iconName`.
- Up to 0.1.7 the writer always wrote an empty `iconChoices` list, whatever the phone had. So an empty `iconChoices` without `appIcons` means "not in this file": the icon choices on this phone stay as they are and no warning is shown. A non-empty `iconChoices` list is still read.
- A choice that needs an icon pack the phone does not have is skipped and named (rule 57).
- Gallery pictures already on this phone are kept when the icon section is replaced, also for an app for which the file has a different icon.
- When a notation cannot be read, the whole section is skipped and named, so an unreadable icon never clears the icons on this phone.

### Import

51. Entry points: Backup & reset > "Import backup", and "Restore a DastLauncher backup" in the setup guide. The system open-document picker is used.
52. An unreadable file, a file of another format, or a file that is too large is refused with a reason before anything changes. A file whose header marks it encrypted (rule 47) asks for its password before anything is parsed. A wrong password keeps the dialog open with an error and changes nothing. An encryption version that this build cannot open is refused like any other unreadable file.
53. If the app index is empty or not yet loaded, import is refused with "Your app list hasn't loaded yet. Try again in a moment." Otherwise a temporarily empty list would wipe the layout.
54. Otherwise an import summary lists, per section, what will change: settings values changed, favorites and folders, renames, hidden apps, icon choices, widgets, usage history, listed shortcuts.
    - It also counts references to apps that are not installed, icon packs that are not installed, work-Profile items when this phone has no work Profile, and listed shortcuts that their app no longer offers.
    - A file without a listed-shortcuts section leaves the listed shortcuts on this phone unchanged and does not warn about a missing section.
    - An unreadable listed-shortcuts section is skipped and named, and also leaves them unchanged.
    - A file from a newer version adds "Some settings from a newer version will be skipped".
55. If fewer than half of the apps the file mentions are installed, the summary warns that apps may still be installing and that importing again later is safe.
56. Each section has a checkbox, and all are checked. The buttons are "Replace" (filled) and "Cancel". Import replaces the checked sections. It never merges, because merging ordered favorites has no predictable result, and Undo covers mistakes.
57. Some items are skipped and listed in the report: items for missing apps, missing work Profiles or missing icon packs, and listed shortcuts that their app no longer offers.
    - A widget is kept also when its app is missing or has no launcher icon, because its card says what is missing and offers to set it up ([widgets.md](widgets.md) rule 27). Only a widget of a missing work Profile is skipped.
    - A listed shortcut is judged missing only when the phone could be asked. Without the home role, or with a locked Profile, it is kept.
    - Importing the same file again later adds what has been installed since.
58. Failures:
    - A section that fails validation is skipped and named in the report; the rest is applied.
    - A section missing from the file is named the same way ("Not restored") in the summary of rule 54 and in the report. What this phone has for it stays unchanged; a missing section is never read as an empty list.
    - A failure while writing rolls everything back to the state before the import, section by section, icon choices and modes included.
    - If the process dies in the middle, the copy of rule 59 has already been written before the first change, so "Undo last import" brings back the state before the import.
    - Damaged files never reach the writing stage: a truncated or broken file, a wrong type in a section, an unknown value, a duplicate, a huge number or string, deep nesting, an empty or foreign file and a wrong password are refused or skipped before anything changes. A randomized test with a fixed seed checks this.
59. Before writing, DastLauncher keeps a local copy of the current state.
    - The report has "Undo", and Backup and reset shows "Undo last import" until the next import or reset, also after a restart in the middle of an import.
    - Both open the summary of rule 54 with what would change, because the page may be opened weeks later. "Replace" brings the copy back. The state before that becomes the new copy, so the undo can be undone.
    - The copy contains what a backup contains.
    - An export and this copy wait until every store has been read, so a value that is still loading is never written as a default. They also wait for the app list, without which icons and paused apps cannot be written. If it never loads, the export fails instead of writing an incomplete file.
    - The format has no place for apps of a clone profile beside a work Profile: they are left out and stay as they are on this phone.
60. Imported widgets appear as placeholders with "Set up". It runs the binding and configuration flow one widget at a time instead of opening many system dialogs at once.
61. After import, any switch whose permission is missing shows that it needs access (rule 17).
62. Rule 38 runs on the imported settings.

### Android backup and device transfer

63. Android cloud backup and device-to-device transfer are both off: backup is disallowed, and the data-extraction rules exclude everything from both. Reason: restored data would carry widget and Profile IDs from another device, would arrive before apps are reinstalled (the empty-list case of rule 53), and would send launcher data to a cloud account, which DastLauncher rules out. The export file is the one supported path.
64. Some manufacturers do not let apps disable device transfer. DastLauncher keeps an install ID (rules 66–68). Stored data whose install ID does not match the ID that the platform keeps out of backups is treated as transferred and discarded, and the setup guide offers "Restore a DastLauncher backup".
65. Private Space is safe in both cases: DastLauncher stores nothing about it (rule 45), so no backup channel can carry it.

### Install ID and discarding transferred data

66. **The ID.** On the first start after install, before any database or settings file is opened, DastLauncher creates a random 128-bit ID (a random UUID from a cryptographically secure source). It writes the ID twice: to one small file in the app's no-backup directory, and as a value in the settings store. The no-backup copy is the reference, because the platform excludes that directory from automatic backup. The settings copy travels with the rest of the data, because it is stored with it.
67. **The check.** On every process start, before any other storage is opened, the two IDs are compared.
    - Both missing: a fresh install; create them.
    - Both present and equal: normal.
    - The no-backup ID missing while data exists, or the two IDs present and different: the data came from somewhere else.
    - The settings ID missing while the no-backup ID is present: only the settings file was lost. This follows the "Settings partly unreadable" state, and nothing else is discarded.
68. **The discard.** Transferred data is deleted before any store is opened (the graph is built first and opens none). Every store registered with the install-reset registry is reset: the database, the settings store, picked icon images and every other file DastLauncher wrote to its data directory. Then a new install ID is created (rule 66), and the "Transferred data found" state shows the setup guide. Nothing is merged and nothing is kept "just in case", because the stored widget and Profile IDs belong to another device. The check reads two small files and needs no network, permission or user action.

### Entry points and activities

69. Home and settings are two activities.
    - The home activity is started only by the system's home intent, and by DastLauncher itself when the setup guide ends. It has no launcher category.
    - The settings activity contains onboarding and settings, has its own task, shows in Recents like any app, and uses an opaque theme (not the wallpaper window). It is the target of the "DastLauncher" entry that other launchers show (rule S1).
    - System pages for permissions, restricted settings and pickers are opened only from the settings activity.
70. The settings activity saves what the user has typed or chosen before it can be stopped (rule 26), because the system may end it while the user is on a system page. It never asks the system to skip saving its state.
71. DastLauncher's own entry stays in the A–Z list as an ordinary app, labeled "DastLauncher", and opens the settings activity. Its app sheet offers no "Hide", no custom label and no "Uninstall", so one of the routes in rule 13 can never be removed by accident. "App info" stays.

## 3. States

| State | What shows | Way out |
|---|---|---|
| Not home | Setup guide (first run), card on home | "Set as home app" |
| Role dialog unavailable | System default-home-app screen opens instead | Pick DastLauncher there |
| Settings loading | Rows visible but disabled, no values, until the first read | Loads; read failure goes to the next state |
| Settings partly unreadable | Readable values kept, the rest reset to defaults | Set them again |
| Save failed | Value reverts, snackbar | Try again |
| Permission missing | Row "Needs access", "Grant" | Grant, or turn the feature off |
| Restricted setting | Three-step guide (rules 21–23) | Complete the steps |
| No search match | "No settings match" | Edit the query |
| Exporting / importing | Linear progress indicator; Back is disabled while writing | Finishes |
| Export failed | Dialog with the reason (picker canceled shows nothing) | Retry |
| Import refused | Reason (invalid, too large, empty app list) | Choose another file, Retry |
| Import summary | Rules 54–56 | Replace or Cancel |
| Import done | Report with counts, skipped items and Undo | Close or Undo |
| Import failed while writing | "Nothing was changed" | Close |
| Transferred data found | Setup guide | Restore from file or start |

## 4. Settings

"Owner" names the spec that has the details; its default takes priority over the one given here. The owner specs exist: [home-and-rail.md](home-and-rail.md), [search.md](search.md), [glance-header.md](glance-header.md), [notifications-and-media.md](notifications-and-media.md), [widgets.md](widgets.md), [gestures.md](gestures.md), [customisation.md](customisation.md), [icon-packs.md](icon-packs.md) and [app-index-and-profiles.md](app-index-and-profiles.md).

| Section | Setting | Control | Default | Owner |
|---|---|---|---|---|
| Theme & wallpaper | Theme | Button group: System, Light, Dark | System | customization |
| Theme & wallpaper | Pure black | Switch | Off | customization |
| Theme & wallpaper | Wallpaper dim | Slider, 0–80 % | 25 % | customization |
| Icons | Icon style, or an icon pack | One choice from two lists | Material You | icon packs |
| Icons | Icon shape | Dialog with a preview | System shape | customization |
| Icons | Contrast | Slider | 0 % | customization |
| Icons | Invert colors | Switch | Off | customization |
| Text & language | Font | List picker | Allo | customization |
| Text & language | Font size | List picker: Small, Default, Large, Larger | Default | customization |
| Text & language | Language | Opens system page | Current app language | this spec |
| Home screen | Default home app | Opens system page | Not applicable | this spec |
| Home screen | Show favorite names | Switch | On | home |
| Home screen | Suggested apps | Switch | On | home |
| Home screen | Hidden apps | Opens list with levels | None hidden | app index |
| Home screen | Hide status bar | Switch | Off | home |
| Home screen | Rotation | Follow system, Portrait only | Follow system | home |
| Alphabet rail | Show alphabet rail | Switch (rule 35) | On | rail |
| Alphabet rail | Show letters on Home | Switch | On | rail |
| Alphabet rail | Position | Left, Right | Right | rail |
| Alphabet rail | Letter size | Slider, 10–24 sp | 14 sp | rail rule 22 |
| Alphabet rail | Letter spacing | Slider, 0–100 % | 15 % | rail rule 21 |
| Alphabet rail | Haptic feedback | Switch | On | rail |
| Alphabet rail | Sort by usage | Switch | Off | app index rule 27a |
| Clock & header | Clock style; Clock tap opens; Date tap opens | Style grid; app pickers | Default; Clock app; Calendar app | glance |
| Clock & header | Bluetooth device; Steps; Weather | Switches with their options | Off, Off, Off | glance |
| Dast Button | Show Dast Button; Show Dast logo | Switches | On; Off | home |
| Dast Button | Tap; Swipe up | Action pickers | Search; Camera | home |
| Modes | Modes | List and editor (rules 25d to 25h) | None | this spec |
| Notifications | Notification access; Respect Do Not Disturb; Scheduled summary; Summary times; Group quiet notifications | System page; switch; switch; time list; switch | Off; On; Off; 8:00, 13:00 and 19:00; Off | notifications |
| Gestures | Swipe up on home, Swipe down on home, Double-tap on empty space, Touch & hold empty space, Home button on home screen | List picker each | Open search, Notification shade, Nothing, Open home menu, Open search | gestures |
| Gestures | Swipe row right, Swipe row left | List picker each | Notifications and shortcuts | gestures |
| Gestures | Lock screen service | Row with the disclosure (rule 19) | Off | gestures |
| Gestures | Reset gestures | Action with confirmation | Not applicable | gestures |
| Search | Web search engine; Contacts; Suggested apps; Calculator | List picker; switches | DuckDuckGo; On; On; On | search |
| Profiles & privacy | Private space: Hide when locked | Switch, on Android 15 | Off | app index |
| Backup & reset | Export backup; Import backup; Undo last import; Reset all settings | Actions | Not applicable | this spec |

## 5. Accessibility

- **TalkBack:**
    - Each row is one focus stop that reads title, value and state.
    - Switches, sliders (value and unit), connected button groups (as a radio group) and list pickers use their standard roles. Color swatches have names.
    - Reordering has "Move up" and "Move down" actions.
    - The search result count and import completion are announced politely.
    - A slider is one focus stop that reads its name and the value shown beside it, so the title is not read twice.
    - The rail preview card (rule 28) is silent.
    - On the introduction to modes (rule 25f), the dots read "Card 2 of 4" and politely announce the new card when "Next" or a swipe changes it. The pictures are silent.
    - The import summary uses headings per section.
- **Switch Access:** every action is reachable without dragging; reordering uses the move actions.
- **Large text:** at 200 %:
    - rows wrap instead of truncating;
    - a connected button group whose words do not fit, and every connected button group from 130 % font scale up, wraps into rows of two;
    - a step of the setup guide scrolls above its button, which stays on screen, and its demo keeps its height so the text below it stays readable.
- **Reduced motion:** the search-result highlight is a static tint; the setup guide has no animation.
- **RTL:** settings and onboarding follow the layout direction; thumb side stays physical (rule 39).
- **Keyboard:** focus order is search bar, then sections; Enter activates; Escape clears search, then goes back. In list-detail, arrow keys move between panes.

## 6. Platform notes

- **Home role:** `RoleManager` (API 29) with `isRoleAvailable`, `isRoleHeld` and `createRequestRoleIntent` for `ROLE_HOME`; fallback `Settings.ACTION_HOME_SETTINGS`. Confirmed in the API reference.
- **Per-app language:** `Settings.ACTION_APP_LOCALE_SETTINGS` (API 33) with the package as data, and a declared locale configuration listing the app's 15 languages. Confirmed.
- **Notification access:** `ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS` (API 30) opens our component's page; API 29 uses the general listener list. Confirmed.
- **Locking:** an accessibility service performing `GLOBAL_ACTION_LOCK_SCREEN`, opened through `ACTION_ACCESSIBILITY_SETTINGS`. Confirmed.
- **Restricted settings:** the Android Help page "Learn about restricted settings" documents App info > More > Allow restricted settings. The Android 15 and 17 CDDs (section 2.2.5) require it for notification listener and accessibility when the install source is a local or downloaded file. `InstallSourceInfo.getPackageSource` (API 33) reports that source. Confirmed.
- **Runtime permissions:** `READ_CONTACTS`, `READ_CALENDAR`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO` and `READ_MEDIA_AUDIO` (API 33), `READ_MEDIA_VISUAL_USER_SELECTED` (API 34), `READ_EXTERNAL_STORAGE` up to API 32. The media-store guide confirms that other apps' non-media files, Downloads included, need the system picker: file search can only cover photos, video and audio.
- **Install-time:** `REQUEST_DELETE_PACKAGES` and `ACCESS_HIDDEN_PROFILES` are both normal protection level. Confirmed.
- **Widgets:** `bindAppWidgetIdIfAllowed`, then `ACTION_APPWIDGET_BIND` if it fails; the user can allow a host always. Confirmed.
- **Settings gear:** `Intent.ACTION_APPLICATION_PREFERENCES` (API 24) is documented as recommended. Confirmed.
- **Files:** the create-document and open-document pickers need no permission.
- **Backup:** `allowBackup="false"` plus `dataExtractionRules` (API 31+), which exclude everything from cloud backup and device transfer. The Android 12 behavior changes and the `<application>` reference confirm that some manufacturers do not let apps disable device transfer, hence rule 64.
    - `Context.getNoBackupFilesDir()` is documented as excluded from "automatic backup to remote storage". The reference does not promise that a manufacturer's phone-to-phone tool leaves it out.
    - So rules 66–68 catch a restore that skips the directory, which is what the platform's own transfer does. They cannot catch a tool that copies the whole data directory including it.
    - That remaining case is harmless by design: stale widget IDs are recovered by the widgets spec (rules 24–25) and nothing private is stored (rule 65).
    - Confirmed from the reference; the remaining case has not been tried on a device.
- **Activities and tasks:** confirmed in the `<activity>` reference:
    - `android:excludeFromRecents` is documented as applying to the task of which the activity is the root, so any activity that shares the home task is also kept out of Recents.
    - `android:stateNotNeeded` tells the system that the activity may be restarted without its state, which settings must not claim.
    - `android:taskAffinity` decides which task a new-task launch goes to.

    The claim that these flags break the restricted-settings round trip is not in any documentation that we read; the documented problem is Recents (platform review, point 1).
- **Not confirmed in official documentation:**
    - whether the system stops showing the home-role dialog after repeated declines (rule S6 assumes it may);
    - whether "Allow restricted settings" appears only after a blocked attempt, as third-party reports say (rule 22 orders the steps so it works either way);
    - whether installs through the F-Droid client count as app-store installs (the CDD implies yes);
    - where Settings shows the app-preferences gear;
    - whether the home role allows binding widgets silently;
    - any Android 17 change to restricted settings beyond the CDD text.

## 7. Data

- **What's new (DataStore `whats_new`):** the last version code whose notes were closed.
- **Settings (DataStore):** every value in section 4, the onboarding-finished flag, the thumb side and the second copy of the install ID. Read failures are salvaged value by value.
- **Room (owned by other specs):** favorites, folders, renames, hidden levels, icon choices, widget placements, usage counts.
- **No-backup storage:** the install ID file (rules 66–68) and the pre-import copy (rule 59), deleted on the next import or reset.
- **Memory only:** permission and role state (re-read on resume), the settings search index (built from string resources), the reset Undo copy.
- **Exported:** rules 44–46. Nothing in this area is sent anywhere; the app has no network access.

## 8. Acceptance criteria

1. A fresh install shows a "DastLauncher" entry in the system launcher; opening it shows the setup guide.
2. On the reference emulator, "Set as home app" shows the system role dialog; accepting lets the guide continue, and declining explains what to do.
3. Declining twice makes the button open the system default-home-app screen.
4. When DastLauncher loses the home role after the guide, home shows the "not home" card; the app list, launching and search work; the App sheet's shortcut area shows the home-role line.
5. The guide cannot end while an access has no answer, or while it is not the home app and the user did not choose "Try it first"; every "Don't use now" and every grant enables Continue without a restart.
6. Settings > Home screen > "Default home app" opens the system default-home-app screen; choosing another launcher there makes Home open it.
7. Each route in rule 13 opens settings, including with every gesture set to nothing and every optional switch off.
8. Opening Notification access in Settings shows the explanation sheet, then the listener page for DastLauncher; after granting, Previews appear without further steps.
9. Revoking notification access in system settings and returning makes Previews and media controls disappear and the row read Off, with no crash and no dialog.
10. On Android 13+ with the APK installed from a file, the notification-access sheet shows the three-step guide, and completing it grants access.
11. Denying contacts permanently routes "Continue" to the App info page.
12. Every change in section 4 takes effect without leaving the screen.
13. Searching settings for "left-handed", "dark", "drawer", "export" and "jazyk" finds Position, Theme, Show alphabet rail, Export backup and Language.
14. Post-1.0 (rule 29): at 840 dp and wider, settings show two panes; at 600 dp, one. In 1.0 settings show one pane at every width.
15. With every gesture binding set to Nothing, search opens from the Search button of the open app list.
16. Importing a file that hides both the icons and the names of favorites turns the names on and says so in the report.
17. Switching to Left mirrors rail, favorites, results, App sheet and Row popup; screenshot tests cover both sides, in LTR and RTL.
18. "Reset all settings" restores section 4 defaults, keeps favorites and widgets, and Undo restores the previous values.
19. A backup exported on one emulator and imported on a fresh one restores settings, favorites, folders, renames, hidden apps and icon choices, and widgets as "Set up" placeholders.
20. An export never contains a Private Space record, notification text, widget ID or Profile ID, checked by a test with all four present in storage.
21. Usage history is absent from every export.
22. Committed sample files for every format version import successfully; a file with an unknown field and an unknown value imports, and the rest applies. Backups written by 0.1.5, 0.1.6 and 0.1.7 (generated from the code of those releases, without personal data) restore fully, the compact rail of 0.1.7 as letter size 15.
22a. A test lists every stored value (every DataStore key, every table column and every registered store) with its backup decision; a new value without a decision fails it. A round trip of a document with every setting at a value that is not its default, and every layout field set, loses nothing.
23. With the app index empty, import is refused and storage is unchanged.
24. Importing a file that names five apps that are not installed reports them as skipped; installing one and importing again adds it.
25. A write failure injected during import leaves storage byte-identical to before; "Undo last import" after a successful import restores the previous state.
26. A transfer of the app's data from a device without the install ID in its no-backup directory (simulated by copying the data directory except that file) leads to the setup guide with no imported state, a new install ID and no database or settings file from the old data.
27. Backup and device-transfer rules exclude every domain, checked by a manifest and resources test.
28. Install ID (rules 66–68), unit tests with a fake file system: both missing creates both; both equal changes nothing; no-backup ID missing with data present discards; the two IDs different discards; settings ID missing alone discards nothing and reports the settings state; a discard leaves no file of the old data and the next start is "both equal".
29. Manifest test: the home activity has the home category and no launcher category; the settings activity has the launcher alias, its own task affinity, no `excludeFromRecents` and no `stateNotNeeded`.
30. Scripted scenario: from settings open the app-info page and return with Back, and return through Recents; press Home from settings, then open Recents and find settings with its place kept; the home activity is absent from Recents.

## 9. Out of scope

The following are out of scope: scheduled or automatic exports, merging imports, an in-app language picker on Android 10–12, settings deep links, multiple home layouts, sharing theme files, downloadable theme or font catalogs, and anything else that needs a network (the app declares no `INTERNET` permission). Password-protected export is in scope (rules 47 and 52). What stays out of scope is anything beyond the optional per-file password.

### Not built yet

- A live sample of home above the controls of Theme & wallpaper, Icons, Text & language and Home screen. Only Wallpaper dim has a small one.
- A "Needs attention" group at the top of the settings root.
- "Reset this section" for every section.
- A switch that adds the usage history to an export.
- File search in the global search.

## 10. Open questions

1. **Files search scope.** Open until file search is built. Without all-files access, search could reach only photos, video and audio; documents in Downloads are unreachable.
2. **Encrypted exports.** *Resolved:* optional password protection shipped (rules 47 and 52); key-chain or biometric wrapping stays out of scope.
3. **Missing apps on import.** Skipping and re-importing (rule 57) is simpler than keeping pending entries for apps not yet installed. *Recommended:* keep skipping for 1.0.
4. **Play build and the lock service.** The prominent disclosure is specified here; dropping the service in the Play build is an M9 decision. *Recommended:* keep the service, with the disclosure.
