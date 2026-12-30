# Notifications and media

Functional spec for milestone M5. It follows the template and vocabulary in [README.md](README.md). Sources: the plan sections 1–5, the notes on Grace, Kvaesitso, openLauncher, Victoria and Niagara in research/, and official Android documentation (section 6 and Platform references).

## 1. Purpose

The user can:

- see the newest notification for each app directly under its row on Home;
- read and act on all of an app's notifications inside its Row popup;
- check unread counts and active progress rings on icons;
- control active media playback from Home without opening another app.

Everything stays in process memory. Nothing is written to disk, and no network access is used.

## 2. Behavior

### 2.1 Notification access and listener lifecycle

1. All features in this spec depend on Android's `NotificationListenerService`. DastLauncher declares no `POST_NOTIFICATIONS` or privileged `MEDIA_CONTENT_CONTROL` permission.
2. Notification access is never requested on Home start. It is requested only:
   - in the setup guide, where the user can say no;
   - later, when the user turns on Previews, notification badges, or Media controls in settings;
   - or when the user taps `"Allow"` on the notification card inside a Row popup.
3. Each request starts with the explanation bottom sheet (`settings-backup-onboarding.md` rule 15). The sheet states that notification content stays in memory only and cannot leave the phone. `"Continue"` opens `ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS` for DastLauncher on Android 11+ (or `ACTION_NOTIFICATION_LISTENER_SETTINGS` on Android 10).
4. **Restricted settings (Android 13+):** when DastLauncher was installed from a local or downloaded file, the explanation sheet shows the three-step guide (`settings-backup-onboarding.md` rules 21–23). Store installs show the normal flow with a `"Blocked by 'Restricted setting'?"` link to the same guide.
5. **While access is off:**
   - Previews, icon badges, progress rings, Row popup notification cards, and Media controls are hidden cleanly and take no space.
   - Tapping a Favorite row launches the app normally.
   - Inside any Row popup, an inline outlined card states `"Turn on notification access to see notifications here"` with `"Allow"` and `"Not now"`.
6. **Sync on connect:** when `onListenerConnected()` fires, DastLauncher replaces its in-memory state with a full snapshot from `getActiveNotifications()` and `currentRanking`.
7. **Disconnected listener:** `onListenerDisconnected()` can fire, for example, when device battery management stops the listener.
   - DastLauncher then calls `NotificationListenerService.requestRebind()` when Home next starts or resumes.
   - Access may remain granted in system settings while the listener stays unbound. If this lasts more than 5 seconds while Home is in the foreground, DastLauncher clears stale in-memory notifications. It also adds `"Notification access disconnected"` to Settings > Needs attention, with a link to troubleshooting guidance.

### 2.2 Filtering and routing

When a notification arrives or updates, it passes through these rules in order:

8. **Ignored everywhere** (dropped on arrival, and removed if an update makes it match):
   - DastLauncher's own package notifications, if any.
   - Group summary notifications (`FLAG_GROUP_SUMMARY`), when at least one non-summary child notification with the same group key (`getGroupKey()`) is active for that package and profile. If a summary has no active children, it is kept.
   - Empty notifications (no non-blank title, body text, big text, messaging lines, or progress metadata).
   - Notifications that belong to a suspended app, a paused work profile, or a locked Private Space.
9. **Media-session notifications** (carrying `Notification.EXTRA_MEDIA_SESSION`): sent only to Media controls (2.6). They are excluded from Home Previews, icon badges, and Row popup notification cards.
10. **Home vs Row popup visibility:**
    - **Normal** (`Ranking.importance >= IMPORTANCE_DEFAULT` and not ongoing): shown as Home Preview, counted in icon badges, and listed in the Row popup.
    - **Silent** (`Ranking.importance <= IMPORTANCE_LOW`): hidden from Home Previews and icon badges by default. In the Row popup, silent notifications appear below normal ones under a `"Silent"` divider. When `"Show silent notifications on home"` is On, `IMPORTANCE_LOW` notifications appear on Home and in badges. `IMPORTANCE_MIN` stays popup-only.
    - **Ongoing** (`FLAG_ONGOING_EVENT` or `!sbn.isClearable()`, excluding media sessions): hidden from Home Previews and unread counts by default, and shown in the Row popup.
      - Active progress notifications (`EXTRA_PROGRESS_MAX > 0`, `EXTRA_PROGRESS_INDETERMINATE`, or Android 16+ `Notification.ProgressStyle`) always drive the icon progress ring, even when ongoing.
      - They show in Home Previews while `"Show ongoing notifications on home"` is On.
    - **Secret visibility** (`Notification.VISIBILITY_SECRET`): excluded from Home Previews, counted in icon dots/badges, and visible inside the Row popup once it is open.
    - **System-redacted sensitive notifications (Android 15+):** the system may deliver a notification whose text the OS redacted (for example, when DastLauncher does not hold the Home role). In this case:
      - DastLauncher shows the system-provided placeholder text in the Row popup.
      - It omits the body from Home Previews, so that boilerplate `"Hidden"` text does not appear under Favorite rows. A chat without any names becomes plain text with the app's name and no avatar.
    - **No badge:** an app or channel whose badge is turned off in the system (`Ranking.canShowBadge()`) is not counted in icon badges. Its Previews and cards stay.
11. **Do Not Disturb:** this applies when `"Respect Do Not Disturb"` is On (default) and the system interruption filter is `PRIORITY`, `ALARMS`, or `NONE`. Notifications suppressed by DND (`!ranking.matchesInterruptionFilter()`) are hidden from Home Previews and icon badges. They remain visible inside the Row popup.

### 2.3 Home Preview under app rows

12. **Where Previews appear:** under app rows on Home, both favorites and the app list, and on folders (maintainer decision, 2026-12-19).
13. **Newest only:** each Favorite row shows at most **one** Preview: the newest eligible notification for `(package, profile)`, ordered by `postTime` descending. Previews never cycle or stack multiple cards on Home.
14. **Folder Previews:** a closed folder shows the newest eligible notification across its visible member apps, prefixed with that app's name (`"Signal · Alice: On my way"`).
15. **What a Preview says** (maintainer decision, 2026-12-23): a bold first line and up to two lines of text, never one run-together sentence.
    - **Chat of two** (`MessagingStyle`): the other person's name, then the newest message. The user's own message starts with `"You: "`. The name stays that of the other person, even when the app titles the notification with the user's name after a reply.
    - **Group chat** (`EXTRA_IS_GROUP_CONVERSATION`, or a conversation title that differs from the sender): the group's name, then `"Sender: message"`.
    - **Email** (`CATEGORY_EMAIL`): the sender, then the subject.
    - **Lone `InboxStyle` summary:** the first line, split into its emphasized start and the rest.
    - **Anything else:** the title, then the body. If the title matches the app row's shown label, the body stands alone in up to two lines. If the title equals the body, the title stands alone.
16. **Appearance and updates:**
    - The first line uses the semibold body style in `onWallpaper`, and the text uses `onWallpaperVariant`, over the adaptive wallpaper contrast scrim (`PLAN.md` §4).
    - A Preview whose notification carries a picture of the sender shows it as a 20 dp avatar before the name (rule 24a). The avatar scales with the font size. A Preview without a picture shows no placeholder.
    - The time is in the Row popup, not on Home.
    - An update of an existing notification key replaces the Preview in place, with no re-entry animation.
17. **Tap behavior:** a tap anywhere on the row, including the Preview text, opens the app. An arrow button at the end of a row with a Preview opens the Row popup with the app's notifications (maintainer decision, 2026-12-19).

### 2.4 Badges and progress indicators

18. **Badge style** (setting, default Count):
    - **Off:** no dot or count on icons. Previews can still remain On independently.
    - **Dot:** a pill-shaped marker on the top-end corner of the icon (or beside the label when icons are hidden). It uses shape as well as color (`PLAN.md` §4).
    - **Count:** the total count of eligible notifications for `(package, profile)`, capped at `"99+"`. Closed folders add up the counts of their visible member apps.
19. **Progress ring:**
    - An app may have an active notification with determinate progress (`0 <= progress <= max`, `max > 0`) or Android 16+ `ProgressStyle`. DastLauncher then draws a circular progress ring around the app icon (or a slim horizontal bar under the row when icons are hidden).
    - Indeterminate progress (`EXTRA_PROGRESS_INDETERMINATE`) shows a subtle accent arc while active.
    - If an app has multiple progress notifications, the newest one drives the ring.

### 2.5 Row popup notifications, actions, reply and dismiss

The Row popup is the popup that grows out of an app row on a row swipe ([app-popup.md](app-popup.md) rules 53 to 59). It, and not the long-press App sheet, holds an app's notifications.

20. Inside the Row popup (`feature:apppopup`), active notifications for `(package, profile)` appear newest-first above shortcuts. It shows up to 5 cards, with a `"Show all (n)"` expander when more exist.
21. Each card has:
    - the sender's avatar (rule 24a);
    - the title in one line, with a short localized age beside it (`"2m"`, `"1h"`; TalkBack reads the full form). The age is that of the newest message, else the time the app shows (`Notification.when`), else the post time. Cards are still ordered by post time.

    After these come:

    - **Account:** when the app says which of its accounts the notification belongs to (`EXTRA_SUB_TEXT`, as Instagram and Gmail do), one secondary line under the title. A text that only repeats the title or the app name is left out. Home leaves it out.
    - **Chat:** the last three messages.
      - They read from the oldest to the newest without ages of their own, because the age in the title is that of the newest one.
      - In a group, and in a chat of two that holds a message of the user, each run of messages starts with its writer, `"Petr: "` or `"You: "`.
      - A chat of two uses the given name, because the title has the full one.
      - The newest message has up to 4 lines, the older ones 2.
    - **Email:** the subject in the semibold body style, then the snippet up to 4 lines. The snippet is the big text without the subject it repeats.
    - **Lone `InboxStyle` summary:** up to five lines, each with its sender above it in the semibold body style.
    - **Anything else:** the body up to 4 lines.
    - **Picture** (`BigPictureStyle`, or an image sent with the newest message): a 64 dp rounded thumbnail at the end of the text. It never widens the card.
    - **Attachment without text:** a photo, a sticker or a voice message is named in words (`"Photo"`, `"Voice message"`, `"Attachment"`), on Home too.
    - **Call** (`CallStyle`, Android 12+): the caller's avatar and name, the verification text as the secondary line, and the chips `"Answer"`, `"Decline"` or `"Hang up"` first. The same intents repeated among the app's own actions are left out. A call stands above every other card.
    - **Status and time:** the short text of a live update (`Notification.getShortCriticalText()`, Android 16+) and a running stopwatch or timer (`setUsesChronometer`) take the place of the age beside the title. The time ticks once a second, and only while the popup is open.
    - **Progress:** a Material 3 bar. `ProgressStyle` (Android 16+) with more than one segment is drawn as separate parts, with its points inside them. A point on the border of two parts is left out, because the gap already marks it. Colors and icons of the app are not used.
    - **Own layout** (custom `RemoteViews`): never drawn. When the app gives no text beside it, the card has the app's name and the ticker text, and a tap opens the app.
    - **Actions:** they come as one row of chips that starts under the text column and scrolls sideways.
      - The order is: reactions, `"Reply"`, `"Mark as read"`, the app's other actions, then archive, delete and mute.
      - The order comes from the meaning the app gives an action, never from its label.
      - After them come at most two actions the system suggests (`Ranking.getSmartActions()`), such as opening a link. A suggestion with the label of an existing action is left out.
    - **No dismiss button** (maintainer decision, 2026-12-23): a card is dismissed by a swipe, by its TalkBack action `"Dismiss"`, or with `"Clear all"`.
22. **Tap card:** fires `notification.contentIntent`. On API 34+ it uses `ActivityOptions` with `MODE_BACKGROUND_ACTIVITY_START_ALLOWED`, so that target apps launch cleanly. The system cancels an auto-cancel notification only when its own shade opens it. So DastLauncher cancels it itself and removes it from memory at once.
23. **Inline reply** (maintainer decision, 2026-12-23): the first `Notification.Action` whose `getRemoteInputs()` takes free text gives the `"Reply"` chip. If there is none, the first action that offers choices gives only those choices.
    - **Field:**
      - The chip opens a text field under the text column, focused and with the keyboard up, and a `"Send"` icon button.
      - While the field is open, the action chips are folded away. The quick replies are also folded away once the user types, so the field sits right under the message.
      - Back closes the field and keeps the draft.
      - The field grows to 4 lines and stays clear of the keyboard.
      - On a physical keyboard, Enter sends and Shift+Enter starts a new line.
    - **Quick replies:** they stand in one row above the field. They are `remoteInput.getChoices()`, or, when the app has none, the replies the system suggests (`Ranking.getSmartReplies()`). A tap sends at once, unless the app asks to edit choices first. In that case the tap fills the field.
    - **Sending:** DastLauncher fills the intent through `RemoteInput.addResultsToIntent()`, says whether the text was typed or chosen, and fires `actionIntent` with the options Android 14+ needs. A blank reply is never sent.
    - **Result:** the card shows `"Sending…"`, then `"Sent"` with a haptic confirmation for a second and a half. The popup stays open, and the card follows whatever the app posts next. A refused or expired intent keeps the draft and says `"Couldn't send reply"`.
    - **Draft:** a draft belongs to its notification. It survives updates of the card and lives only in memory. It is not part of any saved state.
23a. **Actions:** a tap runs the action, shows a tick on its chip for a second and a half and gives a haptic confirmation. A second tap in that time does nothing. The popup stays open unless the action opens an activity (known from Android 12). An expired action says `"Couldn't do that. Try again."`.
23b. **A card that leaves** fades and folds away in its place while the cards below move up. Nothing empty stays behind. This is the same whether the app, an action, a swipe or `"Clear all"` took it. When the last card leaves a popup with no shortcuts, the popup closes.
24. **Dismiss and Clear all:**
    - A swipe of a clearable card past the dismiss threshold, or its TalkBack action, folds the card into one row of the same shape that offers Undo for one second. Then DastLauncher calls `cancelNotification(key)`.
    - The card follows the finger and fades, with a haptic tick at the threshold and nothing colored behind it.
    - Non-clearable (`!sbn.isClearable()`) cards offer no dismiss action and spring back from a swipe. `"Can't dismiss"` stands in the card for a second and a half.
    - When the last child of a group is removed this way, or by opening it, its clearable summary is removed with it, as in the system's shade.
    - When at least one clearable card is present, a `"Clear all"` text button cancels every clearable key for that app. With one card, this button is the way to clear it without a gesture.
24a. **Avatars** (maintainer decision, 2026-12-23):
    - The picture is, in this order: the `Person` icon of the newest message that is not the user's, or of the caller; then `getLargeIcon()`; then the icon of the conversation shortcut (`Ranking.getConversationShortcutInfo()`).
    - Without a picture, a chat or an email shows the initials of the name in a container tone picked from the name. Other notifications show no avatar, because the popup's header already carries the app's icon.
    - The avatar is always a circle, whatever icon shape is chosen.
24b. **Reading pictures:**
    - The inbox keeps only a reference, never the bitmap.
    - A card on screen asks the listener for the notification again. It decodes the picture off the main thread, two at a time, center-crops it to the size on screen and keeps it in a 4 MB in-memory cache.
    - The cache drops a picture with its notification, halves itself when the launcher is hidden and empties itself in the background.
    - Only bitmaps, resources and `content://` pictures are read. A refused, missing, broken or oversized picture falls back to the initials without a log line.
24c. **Snooze** in the notification menu sends an active, clearable item to Android for 15 minutes, one hour or until the next 18:00 in the local time zone. The last choice shows today or tomorrow and uses the system time format. The listener waits for system removal. The launcher never cancels the notification to simulate snoozing and never stores a copy. Items already moved into the quiet summary cannot be snoozed.
24d. **Channel exceptions** appear under the app in Notification rules. Search includes known channel names. Resetting one exception preserves the app rule and all other exceptions. Names come from the listener session. After a disconnect, unnamed channels are numbered until their names are available again.

### 2.6 Media controls on Home

25. **Binding:** DastLauncher queries `MediaSessionManager.getActiveSessions(listenerComponent)` and registers `addOnActiveSessionsChangedListener`, using the enabled `NotificationListenerService` component.
26. **Session selection:**
    - Ignore sessions that belong to a paused work profile or locked Private Space.
    - Prefer sessions in `STATE_PLAYING` or `STATE_BUFFERING` over `STATE_PAUSED`. Among equal states, pick the session that comes first in the list that `MediaSessionManager` returns.
    - Only the chosen session has a card. There is no player switcher. When the user hides it (rule 28), the next qualifying session takes the card (maintainer decision, 2026-12-20: stepping between players read as clutter and the 3/3 chip confused testers).
27. **Card layout and motion:**
    - **Position:** the card is an item at the head of the home column, directly above the first favorite and below the inline widget when there is one. It scrolls with the column (under the Glance header on compact/medium widths; in the supporting pane on expanded widths 840 dp+).
    - **Motion:** it uses Material 3 Expressive `MotionScheme.expressive()` (`PLAN.md` §4) when it appears, changes track state, or collapses.
    - **Controls:**
      - They sit at the trailing end of the card's single row, as 48 dp Material 3 icon buttons: `Play/Pause` (filled) and `Next`. `Stop` is added only if neither `Previous` nor `Next` is supported in `PlaybackState.actions`. Unsupported buttons are disabled or omitted according to `PlaybackState.getActions()`.
      - `Previous` is not a button. It is an accessibility action on the track, so the row stays wide enough for the title.
      - A button press sends a light wave across the card from that button's center: on Android 13 and newer a sparkling ring drawn by a runtime shader, on Android 10–12 a soft radial gradient. The wave spreads to the far corner on the slow effects spring while it fades. It is skipped under reduced motion (maintainer decision, 2026-12-21).
    - **Content:**
      - Track title and artist.
      - Optional local album artwork. It is read only from `METADATA_KEY_ART`, `METADATA_KEY_ALBUM_ART`, `METADATA_KEY_DISPLAY_ICON`, or local `content://` URIs. DastLauncher never fetches `http://` or `https://` URIs, because it has no `INTERNET` permission.
      - Black bars around a video still are cut off when both opposite sides have one, they are about the same size and the picture starts with a straight edge. So a dark cover or a mark on black stays whole.
      - A read-only 2 dp progress hairline when `METADATA_KEY_DURATION > 0`.
    - **Surface and layout:**
      - The card is solid `secondaryContainer` with `onSecondaryContainer` content. The top corners are large and the bottom corners are extra-small. The other Home cards use solid `surfaceContainer`.
      - It is about 72 dp tall. One row holds a 48 dp rounded cover at the start, one line each for the title and artist, and the controls at the end.
    - **Cover color:**
      - The color near the cover uses its hue and limited chroma in OKLab (at most 0.075), with the lightness of the container. It fades into plain `secondaryContainer` toward the controls. Black-and-white artwork leaves the container color unchanged.
      - A copy no larger than 6 px on its longest side provides the color without showing the shape of the artwork. It is generated once per artwork and theme, uses a 12 dp blur, and crossfades with the track. Android 10 and 11 and hidden artwork omit the effect.
    - **Progress line:** a straight 2 dp hairline along the card's whole bottom edge, from side to side, which the small bottom corners leave uncut. It has no wave, thumb or seeking (maintainer decision, 2026-12-20, replacing the wave and the seekable line of 2026-12-19).
    - **Tap and swipe:**
      - A tap anywhere on the card except its buttons opens the playing app. First it uses `controller.sessionActivity`, sent with the options that let a visible launcher start it on Android 14+. When there is none or it was canceled, it uses `LauncherApps.startMainActivity` for `controller.packageName`. Both open from the card.
      - The ripple fills the card's own shape.
      - Play, pause and next belong to the buttons only.
      - A horizontal swipe started anywhere on the card hides it (rule 28).
      - The track offers `"Open <app>"`, `"Previous track"` (when supported) and `"Pause and hide"` as accessibility actions.
    - **Track change:**
      - It is one interruptible spring transition on the expressive motion scheme, never linear.
      - The cover, title and artist slide gently in the skip's direction (next rightwards, previous leftwards, whether the skip came from a transport button or the player itself). They crossfade and scale together. The progress hairline springs back to the new track's position instead of jumping.
      - Rapid skipping retargets the running transition to the last track without queueing the ones between.
      - The new cover opens over the old one as a growing circle from the side the track comes from, and settles from a slight zoom while the old one drifts away beneath it (maintainer decision, 2026-12-21).
      - The old cover, and its color, stays up to 600 ms while the next track's artwork is still loading. The same picture sent again starts no transition.
      - A track without artwork morphs to a glyph in the same cover slot, so the card never flashes empty or changes width. Hiding artwork in settings still omits the slot.
      - Under reduced motion the swap is instant with no movement.
      - TalkBack announces the new title and artist politely, and only once the track has stopped changing. So skipping through a queue reads out only the track the user lands on. The outgoing track leaves the semantics tree while it animates away.
    - **Seeking** (maintainer request, 2026-12-28):
      - It works when the player supports it (`ACTION_SEEK_TO`) and reports a duration. A tap on the progress line moves playback to that place. A horizontal drag along the line follows the finger and seeks on release.
      - The touch area is the bottom 16 dp of the card, clear of the transport buttons.
      - A drag that starts there seeks and never hides the card (rule 28).
      - TalkBack sets the position through the progress bar's own action.
      - Without support, the line only shows progress.
28. **Swipe to hide:**
    - **Gesture:** a horizontal swipe in either direction moves the card with the finger 1:1 and fades it. Released past 35 % of the card's width, it flies off on the expressive fast spatial spring, with a haptic tick when the finger crosses that point. Released earlier, it springs back on the same spring.
    - **What hiding does:** a hidden card pauses its player (stops it only when the player cannot pause) and stays hidden for that track. A track is identified by the player's package with the media ID, or with the title and artist when the player gives no ID.
    - **What brings the card back:** the player plays another track, or it ends its session, starts a new one and plays in it.
    - **What does not bring it back:**
      - a pause, buffering, or a position update;
      - playing the same track on;
      - the same details sent again or later;
      - a session that the system lists again (maintainer decision, 2026-12-24, after a dismissed YouTube video returned at once);
      - a player that returns paused;
      - a restart of the launcher. After a restart the track is not known, so the card returns as soon as the player plays. Only the package name of a dismissed player is stored, and only when the app list shows it outside Private Space.
    - The favorites below close the gap as the card collapses.
    - With reduced motion the card still follows the finger, and the spring-back and the fly-off are instant.
    - A horizontal swipe never skips (maintainer decision, 2026-12-20: people swiped to clear the card and changed the song instead).
    - The card has no menu. The header toggle hides and shows it.
    - A card that takes room is never invisible. When its player brings it back while it closes, or it could not be hidden, it returns to its place.
29. **When a session pauses or ends:**
    - **Paused (`STATE_PAUSED`):** while `"Keep paused player briefly"` is On (default), the card stays visible for 15 minutes from the time it entered `STATE_PAUSED`, so the user can resume with one tap. Then it collapses automatically. When the setting is Off, pausing collapses the card immediately.
    - **Ended (`STATE_STOPPED`, `STATE_NONE`, `STATE_ERROR`, or controller removed from `getActiveSessions`):** the card collapses immediately (with expressive collapse motion, or instant removal under reduced motion). It releases its space, so the favorites move back up to the column's top line. No phantom `"last played"` card remains after a session ends.

### 2.7 Work profile and Private Space

30. Notifications carry their profile `UserHandle` from `StatusBarNotification.getUser()`.
31. **Work profile (and clone profiles):** work notifications appear under work Favorite rows (icons already show the work badge) and in that app's Row popup. When the work profile is paused (`UserManager.isQuietModeEnabled`), all cached work notifications and work media sessions are cleared from memory within 1 second of the unavailable broadcast.
32. **Private Space (Android 15+):**
    - While it is locked, the system delivers no Private Space notifications. DastLauncher clears any private-profile notifications or media sessions from memory within 1 second of lock / `ACTION_PROFILE_UNAVAILABLE`.
    - While it is unlocked (with `ROLE_HOME` held), private notifications appear **only** inside the Private Space section's app rows (badges) and those apps' Row popups. They never appear in Home Favorites, folders, Search, or any persistent store.

### 2.8 Memory-only privacy rule

33. Notification keys, titles, body text, sender names, actions, `PendingIntent`s, `RemoteInput`s, reply drafts, `MediaController` tokens, and album-art bitmaps live strictly in RAM (`StateFlow`s inside `data:notifications` and `data:media`).
34. None of this data is ever written to Room, DataStore, SharedPreferences, internal/external files, Coil disk caches, or `Log` output.
35. **No disk cache for any image from a notification.**
    - Large icons, sender avatars (`Person` icons), message images and album art are decoded from the platform's `Icon` or `Bitmap` straight into memory.
    - They are never given to an image loader that has a disk cache.
    - Any loader used for them is built by the one shared factory that sets the disk cache to none and the disk cache policy to disabled (the app-icon loader in `data:icons` already does). The notification and media code has no other way to make a loader.
    - A test lists the app's cache and files directories after a scripted session with avatars and album art and finds them empty of image files.
36. **Models do not print their content.**
    - Every type that holds notification content (the notification record, its actions, a message, a person, a media session's metadata and a reply draft) overrides `toString()`.
    - It prints only its type name and a short non-reversible tag, such as the count of fields or a hash of the key. It never prints a title, text, sender, URI or key.
    - Kotlin's `data class` generates `toString()` from every property unless the class body declares one ([Kotlin data classes](https://kotlinlang.org/docs/data-classes.html)), so the override is required, not optional.
    - The reason is that an object's text form ends up in log lines, exception messages, crash reports and test-failure output, all of which leave memory.
    - A unit test for each type asserts that its `toString()` contains none of its sentinel strings.

### 2.9 Notification summary

The summary answers "what is waiting for me?" in one list, on request. It is not a scheduled digest. Nothing is batched, delayed or held back, and it lists only what the listener holds in memory at that moment (parity item N5, narrowed for 1.0).

37. **Entry:** the glance / home menu (the header's long-press sheet, [glance-header.md](glance-header.md) and parity G2) has a `"Notification summary"` row at the top of its quick actions. A tap closes the menu and opens the summary as a modal bottom sheet. The menu is reached without a gesture through the header's labelled long-press accessibility action, so the summary never depends on a gesture. Home itself gains no new control: the summary is on demand, never shown by itself.
38. **Access:** while notification access is off, the sheet lists nothing and shows an inline banner, `"Turn on notification access to see a summary of your notifications here"`, with `"Allow"` and `"Not now"`. `"Allow"` replaces the banner with the explanation of rule 3 (and the restricted-settings guide of rule 4); `"Not now"` closes the sheet. Returning to Home re-reads the grant, so the list appears at once.
39. **Grouping:** one row per app, keyed by `(package, profile)`, built from the Row popup's normal (non-silent) notifications after rules 8–10 — silent notifications normally stay in the Row popup. Rule 39a describes the explicit exception. Private Space notifications never appear (rule 32); a work app is its own row with the work badge and is announced as `"Work"`. An app with no launcher entry (for example the Android system) and DastLauncher itself are left out, because the summary has no name, icon or app to open for them.
39a. **Group quiet notifications** is a separate, local opt-in under Notifications. With access and posting enabled, new standalone, clearable low or minimum importance notifications from visible personal apps can move into one silent notification with counts only. Skip calls, alarms, conversations, ongoing, app-grouped, foreground, sensitive, hidden, system, work and private notices. Android automatic grouping alone does not disqualify an individual item. A system card opens only its own set of notifications. The Home menu opens the combined list. Process only plain uncategorized, promotional and recommendation notices without actions. Fail open if ranking, the app index or delivery is unavailable. Android sends the listener an event after posting, so the original can appear briefly. Only dismiss originals once the corresponding summary is visible in the listener snapshot. Keep up to 100 compact previews and original opening intents in memory, separate from Home and popup projections. Once full, leave new items in Android. Opening or dismissing a collected row removes only its retained copy. Disconnecting or stopping the process loses this list. The option never travels in backups. Scheduled counts continue to cover ordinary unread notifications.
39b. Long press a notification in the app popup or the summary, or use its menu, to choose a rule for the channel or the app. Settings also lists eligible apps, with customized apps first. The default follows the app rule and then automatic grouping. Keeping the whole app in the shade overrides any channel choice. Otherwise channel rules take precedence. Hide on Home removes previews, badges and progress from Home while leaving the original in Android and the app popup. A summary rule additionally admits ordinary default-importance notifications when collection is enabled, with all other safeguards in 39a. Rules do not move previously posted items. Open the corresponding Android notification settings from the same dialog. Store only personal app package names, rules and package-scoped channel fingerprints locally, outside backups.
39c. Show a sender picture in the summary when available and space allows. Clear quiet notifications affects only the collected items displayed in the current summary, including collapsed rows. Undo restores those items until the snackbar expires, a second clear starts or the sheet closes. Preserve ordinary notifications and later arrivals.
40. **Group header.** Each group shows the app icon, name and a count badge next to the name with the same cap as rule 18. The newest item determines group order, with ties sorted by name. Show up to five entries initially. Users can expand a longer group or collapse it again. Each entry has a title and a quieter trailing time. At large font sizes the time moves below the title.
41. **Contents:** each line shows what the Home Preview shows for that notification: the title or the chat, and the newest text on one line (at most 240 characters), with the sender in a group, `"You: "` before an own reply and the kind of a message that is only a photo, a voice message or a file. `VISIBILITY_PRIVATE` and `VISIBILITY_SECRET` hide a notification from a locked screen; the summary opens only on request on an unlocked phone, like the Row popup, so they change nothing here. Text that the system itself hid (rule 10) stays the system's placeholder. The scheduled summary's own notification can appear on a locked screen and carries counts only. **Reason:** private is the platform default, so nearly every chat read `"Contents hidden"` and the summary said nothing (maintainer feedback, 2026-12-24).
42. **Actions.** Tapping a group header opens the app. Tapping an entry opens its notification or falls back to opening the app. If both attempts fail, keep the sheet open and show the error. A clearable entry has a separate 48 dp dismiss button and a matching accessibility action. Each dismiss affects only that entry.
43. **Empty:** with access on and nothing waiting, the sheet shows `"No notifications"` and `"You're all caught up."`.
44. **Privacy:** the summary is computed from the in-memory snapshot each time it changes and held only in memory; nothing about it is stored, exported or logged. Its group model overrides `toString()` per rule 36, printing counts and flags only.

## 3. States

| State | What shows | Way out |
|---|---|---|
| Notification access missing | Previews, badges, progress rings and Media card absent; the Row popup shows inline outlined card `"Turn on notification access"` | Tap `"Allow"` -> explanation sheet -> system listener settings |
| Restricted settings blocked (Android 13+ sideload) | Three-step guide in the explanation sheet (`settings-backup-onboarding.md` rules 21–23) | Complete `"Allow restricted settings"` in App info, then enable listener |
| Listener granted but disconnected | Stale notifications cleared; Settings > Needs attention shows `"Notification access disconnected"` | Automatic `requestRebind()` on resume, or user opens troubleshooting / toggles access |
| Zero eligible notifications | No Previews or badges on Home; the Row popup leaves out its Notifications block | Normal state |
| Silent notifications only | Hidden on Home by default; Row popup shows them under `"Silent"` | Open Row popup, or turn on `"Show silent notifications on home"` |
| System-redacted sensitive notification (Android 15+) | Row popup shows system placeholder text; Home Preview omits body | Grant `ROLE_HOME`, or open the notification directly |
| Non-clearable notification | No dismiss action in Row popup; swipe snaps back with `"Can't be dismissed"` | Handle in owning app |
| Media paused | Card stays for 15 minutes (when `"Keep paused player briefly"` is On) | Tap Play, swipe it away (hides it until the player plays another track), or wait 15 minutes |
| Media session ended | Card collapses and space is freed | Normal state |
| Work paused / Private Space locked | Work and private notifications and sessions purged from memory within 1 second | Turn work profile on / unlock Private Space |
| Summary without access | Summary sheet shows the access banner, no rows | `"Allow"` -> explanation -> system page, or `"Not now"` |
| Summary with nothing waiting | Summary sheet shows `"No notifications"` | Normal state |

## 4. Settings

All rows are in **Settings > Notifications and media**. Every switch takes effect immediately. Permission-backed features store user intent separately (`settings-backup-onboarding.md` rule 17).

| Setting | Control | Default |
|---|---|---|
| Previews under favorites | Switch (requires notification access) | On |
| Notification badge style | Connected button group: Off, Dot, Count | Count |
| Show progress ring on icons | Switch (requires notification access) | On |
| Show silent notifications on home | Switch | Off |
| Show ongoing notifications on home | Switch | Off |
| Respect Do Not Disturb | Switch | On |
| Media controls on home | Switch (requires notification access) | On |
| Keep paused player briefly (15 min) | Switch | On |
| Show album artwork on media card | Switch | On |

## 5. Accessibility

- **TalkBack:**
  - A Favorite row announces app name, badge state (`"3 unread notifications"` or `"downloading 45 percent"`), and Preview (`"Notification from Signal: Alice, On my way"`).
  - Custom actions on the row: `"Open notification"` and (when clearable) `"Dismiss preview"`.
  - Row popup notification cards group title and body in reading order and offer `"Dismiss"` as a custom action. The action chips and `"Reply"` follow.
  - Media card buttons have explicit content descriptions (`"Previous track"`, `"Play"` / `"Pause"`, `"Next track"`, `"Open Spotify"`).
- **Switch Access:** the arrow button is a separate focus stop from the app row launch target. Every Row popup action, `"Reply"`, `"Send"`, `"Clear all"`, and every media button is a `>= 48 dp` focus stop with no swipe required.
- **Large text (200 %):** Previews wrap cleanly to 2 lines without horizontal clipping. Badge shapes scale cleanly without covering row labels. Media card artwork and `ButtonGroup` stack vertically if buttons do not fit on one row.
- **Reduced motion:** Preview appearances, badge updates, swipe-to-dismiss snap-backs, and media card appearance/collapse snap or crossfade without spring overshoot.
- **RTL:** Previews, badges, relative timestamps, and Row popup actions mirror for RTL layout direction. Playback transport buttons (`Previous`, `Play/Pause`, `Next`) remain left-to-right per Android media convention.
- **Summary:**
  - Each row reads as one stop (`"Chat, 3 notifications, Alice, 2 min. ago"`) with `"Open"` as its click label.
  - The dismiss button is a separate 48 dp stop and a custom action on the row.
  - At 200 %, the title line is cut with an ellipsis and the time stays readable. The sheet scrolls.
- **Keyboard:** Tab and arrow keys move focus between Favorite rows, Previews, Row popup notification actions, and media buttons. Enter activates.

## 6. Platform notes

Checked against `developer.android.com` for API 29–37 on 2026-12-12.

- **Listener service:** `NotificationListenerService` (`BIND_NOTIFICATION_LISTENER_SERVICE`), `onListenerConnected()`, `onListenerDisconnected()`, `getActiveNotifications()`, `getCurrentRanking()`, `cancelNotification(String key)` (API 21+), `getCurrentInterruptionFilter()` (API 21+), and static `requestRebind(ComponentName)` (API 24+). Confirmed.
- **Settings intents:** `Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS` with `EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME` (API 30+), falling back to `ACTION_NOTIFICATION_LISTENER_SETTINGS` (API 22+) on API 29. Restricted settings on Android 13+ (API 33+) checked via `PackageManager.getInstallSourceInfo()` / `InstallSourceInfo.getPackageSource()`. Confirmed.
- **Notification properties and styles:** `StatusBarNotification.getUser()`, `isClearable()`, `isOngoing()`, `getPostTime()`, `getGroupKey()`; `Notification.FLAG_GROUP_SUMMARY`, `FLAG_ONGOING_EVENT`, `FLAG_AUTO_CANCEL`, `VISIBILITY_SECRET`, `MessagingStyle`, `EXTRA_MESSAGES`, `EXTRA_PROGRESS`, `EXTRA_PROGRESS_MAX`, `EXTRA_PROGRESS_INDETERMINATE`, `EXTRA_MEDIA_SESSION`, `Notification.Action.getRemoteInputs()` + `RemoteInput.addResultsToIntent()`; `Ranking.getImportance()`, `Ranking.matchesInterruptionFilter()`. Android 16 (API 36) adds `Notification.ProgressStyle` and `FLAG_PROMOTED_ONGOING` for Live Updates (note: promoted Live Updates cannot carry `FLAG_GROUP_SUMMARY`). Confirmed. A `ProgressStyle` is read back with `Notification.Builder.recoverBuilder()`. `MetricStyle` and the system's AI summaries are not read.
- **Sensitive notification redaction (Android 15+):** Android 15 introduced `RECEIVE_SENSITIVE_NOTIFICATIONS` (`signature|role`, covering `ROLE_HOME`) to stop untrusted listeners from reading OTPs and sensitive content. **Verify on API 37 emulator in M5:** whether stock Android 17 grants `RECEIVE_SENSITIVE_NOTIFICATIONS` automatically to third-party launchers holding `ROLE_HOME`, or still redacts certain notifications without a user override.
- **Media sessions:** `MediaSessionManager.getActiveSessions(ComponentName)` and `addOnActiveSessionsChangedListener` (API 21+) authorize non-system apps via an enabled `NotificationListenerService` component. `MediaController`, `PlaybackState`, and `MediaMetadata` expose playback state, actions, artwork bitmaps, and `sessionActivity`. Confirmed.
- **Private Space (Android 15+):** `NotificationListenerService` receives private notifications only while the private user is unlocked, and `StatusBarNotification.getUser()` identifies the private `UserHandle` (matched via `LauncherApps.getLauncherUserInfo` / `USER_TYPE_PROFILE_PRIVATE`). **Verify on API 37 emulator in M5:** the exact delay between `ACTION_PROFILE_UNAVAILABLE` and `onNotificationRemoved` callbacks when Private Space locks, so our 1-second purge does not wait for individual removal callbacks.

## 7. Data

- **Memory only:** active notification snapshots, de-duplicated Preview strings, badge counts, progress state, inline reply drafts, active `MediaController` references, and decoded album-art bitmaps (Coil disk cache explicitly disabled for media/notification bitmaps).
- **Settings (DataStore):** all values in section 4 plus permission-intent flags (`Previews` and `Media controls` user intent).
- **Room:** nothing stored.
- **Backup:** section 4 settings are exported. No notification content, counts, reply drafts, or media history are ever exported.

## 8. Acceptance criteria

1. A fresh install with notification access off shows no Previews, no dots/counts, no Media card, and no permission prompt on Home. The Row popup shows the `"Turn on notification access"` outlined card.
2. Turning on `"Previews under favorites"` opens the explanation sheet. On Android 13+ sideloaded APKs, it shows the three-step Restricted settings guide.
3. Granting listener access fills in Previews, counts, and Media controls within 1 second via `onListenerConnected()`, without restarting the launcher.
4. Revoking listener access in system settings and returning to Home clears all Previews, counts, and Media controls, shows `"Needs access"` in Settings, and causes zero crashes.
5. A simulated `onListenerDisconnected()` while permission remains granted triggers `requestRebind()` on resume, and shows `"Notification access disconnected"` in Needs attention if still unbound after 5 seconds.
6. Posting a group summary with two child notifications shows count `2` (not `3`) and shows the newest child's Preview. Posting a lone summary shows `1`.
7. Posting a `MessagingStyle` notification where title and sender are both `"Alice"` shows `"Alice"` once, above the newest text. Posting a notification whose title equals the app label omits the duplicate title.
8. Tapping a Home Preview launches that notification's `contentIntent` (and clears auto-cancel notifications immediately), while tapping the app icon launches the app.
9. With `"Show silent notifications on home"` Off, an `IMPORTANCE_LOW` notification shows no Home Preview and `0` badge count, but appears under `"Silent"` inside the Row popup.
10. Submitting an inline reply via `RemoteInput` inside the Row popup delivers the typed text to the test receiver's `PendingIntent`, shows `"Sent"` and clears the field without closing the popup. A failing `PendingIntent` preserves the draft and shows a snackbar.
11. Swiping a clearable card, or its TalkBack action, removes it via `cancelNotification(key)`. An attempt to swipe a non-clearable card springs it back with `"Can't be dismissed"`.
12. Progress notifications (`EXTRA_PROGRESS_MAX = 100`) draw a progress ring around the app icon and update live as progress advances.
13. The Media card:
    - appears when a test `MediaSession` enters `STATE_PLAYING`;
    - updates on a track metadata change;
    - hides and pauses on a swipe, and comes back with that player's next track (rule 28);
    - stays 15 minutes when `STATE_PAUSED` (or hides immediately if the setting is Off);
    - collapses immediately on `STATE_STOPPED` or session release.
14. Locking Private Space or pausing the work profile clears all notifications and media sessions for that `UserHandle` from memory within 1 second.
15. After a scripted session that receives notifications with distinctive sentinel strings and plays media with album art, an inspection of the app's data directory (`Room`, `DataStore`, `cache/`, `files/`, `logcat`) finds zero occurrences of any notification text, sender, package notification key, or media title.
15a. Fixtures shaped like Gmail, Messenger, WhatsApp, Instagram and Discord notifications give the cards of rules 15 and 21: no summary beside its children; sender, subject and snippet apart; the right sender on each message; and a refused `content://` avatar falls back to initials.
16. `toString()` of every type in rule 36 contains none of its sentinel strings (one unit test each), and no image file exists in the cache or files directory after a session with avatars and album art (rule 35).
17. The home menu's `"Notification summary"` row opens the summary; with access off it shows the access banner and no rows; with access on and nothing waiting it shows the empty state.
18. Three notifications from one app and one from another give two rows, counts `3` and `1`, ordered by their newest notification; a Private Space notification adds no row and no count. Silent notifications stay out unless collected under rule 39a.
19. A notification marked `VISIBILITY_PRIVATE` or `VISIBILITY_SECRET` shows its own title and text in the summary, not its public version; the scheduled summary's notification prints counts only.
20. Tapping a row fires the newest notification's intent (or launches the app) and closes the sheet; its dismiss button cancels exactly the app's clearable notifications.

## 9. Out of scope for 1.0

Notification history persisted on disk; scheduled notification batching/digest (the on-demand summary of §2.9 is in scope; holding notifications back for a timed digest is not); inline reply directly on Home rows without opening the Row popup; fetching remote album art over the network; displaying a persistent `"last played"` media card after a session ends.

## 10. Open questions

1. **`ROLE_HOME` and sensitive notification redaction on Android 17.** Verify on the API 37 emulator whether `ROLE_HOME` receives OTP/sensitive notification content unredacted or requires special handling. *Recommended:* show whatever text the system delivers without any workaround; omit system-redacted bodies from Home Previews.
2. **Paused media card timeout.** *Recommended:* keep `STATE_PAUSED` visible for 15 minutes by default (with a setting to hide immediately on pause), then collapse cleanly.

## Platform references

- [NotificationListenerService (Android Developers)](https://developer.android.com/reference/android/service/notification/NotificationListenerService)
- [StatusBarNotification (Android Developers)](https://developer.android.com/reference/android/service/notification/StatusBarNotification)
- [Notification (Android Developers)](https://developer.android.com/reference/android/app/Notification)
- [MediaSessionManager (Android Developers)](https://developer.android.com/reference/android/media/session/MediaSessionManager)
- [MediaController (Android Developers)](https://developer.android.com/reference/android/media/session/MediaController)
- [Live Updates / Notification.ProgressStyle (Android Developers)](https://developer.android.com/develop/ui/views/notifications/live-update)
- [Private Space — Support in launcher apps (Android Developers)](https://developer.android.com/about/versions/15/behavior-changes-all#private-space)
- [Restricted settings (Android Help / CDD)](https://support.google.com/android/answer/12623953)
