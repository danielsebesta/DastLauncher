# Changelog

All notable changes to DastLauncher are documented in this file. The format follows
[Keep a Changelog](https://keepachangelog.com/).

## [Unreleased]

## [0.2.2] - 2027-01-01

### Added
- An app's quick action on Home and in folders shows a small icon of its app in the corner. TalkBack reads the app too.
- A Detox mode that starts with your distracting apps hidden, such as Instagram, TikTok and YouTube. Work and Evening suggest the same apps.
- The list of apps to hide in a mode puts often distracting apps first.
- Under the date, Home shows when the current mode ends, for example "Detox until 2:00 PM". Tap it to change the mode.
- Before you leave a mode that hides apps, DastLauncher pauses for a breath, on Home and in Settings.
- A mode can have a monochrome look: gray colors, plain icons and shortcuts, and gray widgets and album covers. Detox starts with it, on a black background.
- You can resize the widget in an app's popup or in a folder. Hold it and choose Resize.
- Settings > Clock & header has the Calendar and battery percentage switches, and settings search finds them.

### Changed
- The pause before an app opens is a real breathing exercise: a flower opens and closes, and you feel the breath as soft taps. It can no longer be skipped.
- An app's menu starts with "Add to favorites", or "Edit favorites" when the app is one.
- The Home menu is shorter: mode, widgets, favorites, wallpaper and settings.
- Modes have a "Normal" choice. It shows the normal Home until the next mode starts, even during a schedule.
- "Automatic" is now called "Follow schedule" or "Follow Do Not Disturb", and shows only when a mode uses one of them.
- The widget in an app's popup or in a folder fills the width of the card.
- Settings, menus and sheets have fewer captions that only repeat the title, and their rows look the same everywhere.
- The menu you open from the clock is called "Clock & header". "Go to favorites" is gone from it, because it did nothing there.
- A widget's options have one Configure row instead of two that opened the same screen.
- Search commands such as /settings run at once, without a question first.
- Search shows filter chips only when there is something to filter.
- While you edit favorites, one tap removes an app or a shortcut.
- The Dast Button's "Quick actions" opens the Home menu. Its own smaller menu is gone.
- Gone: the gesture practice in Settings, the light wave on the music card, the introduction cards on the Modes page, and pictures on pages that have other content.
- The setup guide is shorter, and the tip cards on Home are gone.
- Calmer motion: numbers in the header change in place, pictures stand still, and mode settings fade like the other pages.
- The keyboard comes up together with Search, and Search keeps the speed of your swipe.
- Taps on the clock, the lines under it and notification rules no longer vibrate.
- With animations set to half speed in the developer options, DastLauncher keeps its motion. Only 0 turns it off.

### Fixed
- Search no longer opens by itself when a mode with its own background starts or ends.
- A focus timer ends on time after the phone was asleep.
- The list of modes says when a focus timer ends. Before, it said the mode stays on until you change it.
- Quick actions and web apps in a folder show their own icon, not a letter.
- The Home button closes the pause before opening an app, like any other window on Home.
- The keyboard stays open while you type the name of a mode.
- While you reorder favorites, the other rows glide out of the way and the row you drop settles in its place.
- The music card and the headphones card open smoothly instead of pushing your favorites down at once.
- Sheets slide away when you tap a button in them, not only when you swipe them down.

## [0.2.1] - 2026-12-31

### Added
- On unfolded foldables and tablets, Home and the app list show two columns of apps.
- Search shows the five apps you opened last from DastLauncher before you type anything.
- Try DastLauncher without making it your default home app, from the setup guide or Settings.
- An app's popup can hold a widget from any app.

### Changed
- Recently installed apps show only until you open them from DastLauncher, for a week at most, and take less space.
- Suggested apps in search no longer include hidden apps or your favorites.
- Swiping an app without notifications or quick actions opens a small popup where you can add a widget, not the full app menu.
- The card that appears when headphones connect is clearer: one button opens your music app and the cross hides it.

### Fixed
- The star next to an app's quick actions shows the right state after you remove one, and a second tap no longer fails.
- Undo brings a removed quick action back to the same place, with its folder and name.
- The star works for web apps that are only in the app list.
- With a keyboard, Tab stays inside search and popups. Before, it moved to Home behind them, and Enter opened something you could not see.
- The arrow keys move from the search field to the results.
- Page Up and Page Down switch letters whichever item on Home has focus.
- TalkBack reads letters and group titles as headings, and the clock before the apps.
- Double-tap and hold in TalkBack opens the options of an app or shortcut on Home.
- TalkBack reads each day of a mode's schedule once.

## [0.2.0] - 2026-12-30

### Added
- Find apps missing an icon in your active packs, choose a replacement and undo it.
- Preview focus modes, choose a solid Home background, or set a one- or two-hour timer. Apps hidden by the active mode stay out of search, and eligible notifications go to the quiet summary.
- Try your Home gestures and Dast Button actions in Settings without launching them.
- Preview icon size and row spacing together and undo the last appearance change.
- Reset individual channel rules. Snooze an active notification for 15 minutes, an hour or until 6 PM.
- Group quiet notifications in one silent summary, with an option to clear them and undo.
- Choose which apps and channels stay in the notification shade, go to the summary or hide on Home.
- Three new clock styles: Segments, like a digital watch; Stripes; and Rings, which show how much of the hour has passed.
- Settings show the clock styles with a live preview, like the clock's menu. The options of the dot matrix are there too.
- Preview wallpaper dimming while moving the slider.
- Settings explain how to share weather from Breezy Weather, the recommended weather app.

### Changed
- The clock style that spelled the time out in words is gone. If you used it, the clock switches to the default style.
- The lines under the clock sit closer together, and Home starts lower on the screen, closer to your thumb. If you moved Home yourself, it stays where you put it. "Move clock and favorites" is now near the top of the clock's menu.
- Notification counts change smoothly. A check mark confirms successful actions and replies.
- A mode now gives Home a solid background instead of changing the phone's wallpaper, so a photo can no longer be chosen for a mode. DastLauncher no longer asks for the permission to set the wallpaper.
- The notification summary shows sender pictures when available.
- Switching pages in a widget stack gives one light tick when haptics are on.
- The Change icon sheet no longer lists Material symbols. A symbol you chose before stays until you pick something else.
- The clock header shows the temperature and the battery without a dot in front of the number.
- The media card is a solid card in the colors of your wallpaper, with a hint of the cover next to it. The wallpaper no longer shows through it. The other cards on Home are solid too.
- Apps on Home start closer to the left edge again. The slide from that edge starts within a narrower strip.
- A slide from the other edge of the screen now moves through the alphabet where it is, instead of carrying the letters across to your finger. When you start on an app there, a tap, a long press, or a sideways swipe still works on the app.
- Slide past the top or bottom of the alphabet and it follows your finger up or down the screen.
- The star and the gear in the letter bubble are a little smaller, and the star sits in the middle.

### Fixed
- Swipe down and long press on Home now do what you choose for them in Settings.
- A backup keeps the dot matrix clock. Restoring one used to switch to the default clock.
- The star next to an app shortcut adds it to your favorites again instead of saying "Couldn't update shortcut".
- An app's own themed symbol looks the same in the list, in menus and in the preview, and no longer comes out as an empty plate.
- Themed icon packs such as Lawnicons show their symbols instead of blank circles.
- Tapping the weather opens a weather app, also when the weather came from QuickWeather, Breezy Weather or another app that does not say who sent it.

## [0.1.10] - 2026-12-29

### Added
- Tap or drag the progress line of the media card to move to another place in the track, when the player supports it.
- The alphabet also works from the other edge of the screen: start your slide there and it moves to that side until you lift your finger. Apps on Home start a little further from the left edge to make room.

### Changed
- Sliding along the alphabet keeps the other apps visible, dimmed, so you see where in the list you are.
- The letters stay ahead of your finger across the whole screen.
- The widget no longer disappears for a moment while the app list opens or closes.
- Touching the alphabet on Home now fades Home into the app list, which slides up into place.
- An opening app grows out of its icon with its own icon inside, instead of an empty panel.
- The alphabet starts with smaller letters that stand closer together, near your thumb. Compact, Large and your own slider values stay.

### Fixed
- The next calendar event has its own line under the clock, so an alarm or the battery no longer hides it, and today's all-day events show too.
- Settings opens the wallpaper gallery at its new address, dastlauncher.app.

## [0.1.9] - 2026-12-26

### Added
- Home can show weather shared by another app, such as QuickWeather, Breezy Weather or any app that sends Gadgetbridge weather. DastLauncher itself still has no internet access.
- A web app or pinned shortcut can have an icon of its own, chosen like an app's.
- Live wallpapers that react to a tap now do so on Home too, when you tap an empty place.

### Changed
- Home and Search follow your finger as one move, and Home drops back in when you close the app list.
- The alphabet wave is narrower, resting letters are lighter, the letter bubble steps out from under your thumb and other rows hide while you scrub.
- Swipe up opens Search only once the list cannot scroll further.
- The sheet of a pinned shortcut looks and works like the app's: Edit, Folder, the app's menu and Favorite in one group, then Change icon and the removals.
- A maskable web app icon fills the whole icon shape, without shrinking its picture.
- "Reorder favorites" in the app sheet is now one of the action buttons.
- Adjusting an icon is live: size, thickness, background removal and contrast change the icon while you move the slider, not after you let go. The brightness and dot size of the dot clock work the same way.

### Fixed
- Text on Home stays readable on a dark wallpaper with a bright motif, such as Golden moth. The clock, the app names and the alphabet could turn dark there and disappear. The same goes for light text on a pale wallpaper with a small dark motif.
- An icon looks the same everywhere: in the app list, in the app card and in "Adjust icon". A symbol made from an app's icon could come out differently, or not at all, at another size.
- Thickness in "Adjust icon" grows evenly from the first step. Nothing changed below 70 % before.

## [0.1.8] - 2026-12-25

### Added
- A mode can turn on together with Do Not Disturb. The switch is next to the schedule and needs no permission.
- A backup protected with a password also keeps the NFC tags of your modes, so a new phone works with the same tags right away. A plain file never contains them.
- After restoring a backup or moving to a new phone, "Set up" brings each widget back to its old place, stack page, height and width. It asks for permission or settings only when the widget needs them.
- A widget that cannot show itself says why and what to do: set it up, install its app, replace it or load it again.
- Settings > Home screen > Hidden apps lists every hidden app. Change where an app appears or show it again with one tap; Undo takes it back. An app hidden everywhere could not be found again before.
- Swiping an app in an open folder opens its card with notifications and shortcuts under your finger, as on Home. Closing it returns to the folder as you left it. A shortcut in a folder opens its menu the same way, and TalkBack offers both as an action.
- "Undo last import" on the backup page: after restoring a backup you can go back, NFC tags of modes included. It shows what would change first.
- A backup carries everything you set up: icon choices and adjustments, the alphabet and Home switches, search sources, the dot clock, the Bluetooth line and the apps with a pause before opening.
- Search calculates more: powers with `**`, the remainder (`10 % 3`), `cbrt()`, angles in radians with `rad()`, and percentages in words (`20% of 150`, `20 % z 150`).
- Search is a programmer's calculator too: numbers with `0x`, `0b` and `0o`, the operators `&`, `|`, `xor`, `~`, `<<` and `>>`, and conversions such as `255 to hex` or `42 base 2`. One card shows the decimal, hexadecimal, binary and octal form, and a tap copies the one you want.
- Alphabet rail settings have two sliders, "Letter size" and "Letter spacing", from tight letters above the button to letters across the whole height. A preview at the top of the page follows them as you drag.

### Changed
- Search answers every letter in one step. The results replace each other at once, nothing slides or jumps, and the first app stays in its place under your finger.
- Search puts the better match first: the exact name, then names that begin with your text, then words inside a name (`banka` finds MojeBanka), initials (`mb`), other parts of a name, and a typo last. Between equal matches the apps you open most come first, then favorites, then the alphabet. Launches from Home now count too.
- Enter in Search opens the first app you see, without waiting for contacts.
- Answers in Search are a card right by the search field, above the apps. A tap copies the answer and confirms it with a check mark.
- Settings and sheets run to the bottom of the screen: what you scroll passes under the gesture bar instead of being cut off above it.
- "Reset gestures" and "Remove font file" ask first, and everything that deletes or resets looks like it.
- "Lock screen" can be chosen in every list of actions, also before its service is on, and then says what it needs.
- Vibrations follow one rule everywhere. A long press feels like a long press on Home too, sliders and widget stacks tick at every step, closing Search or a card by a swipe is felt once, and nothing vibrates twice for one gesture.
- Going home with the gesture, the window of the app turns into its icon: the icon grows out of the middle of the window, shrinks with it and settles in its place.
- Every letter of the alphabet rail stays at the same height: at rest, under your finger, in the app list and when you choose a widget. Under the finger the letters only bow sideways. The sliders replace the three sizes and "Rail moves with your finger"; your choice carries over.
- Choosing a widget shows the alphabet of your app list. Letters without a widget are dimmed.
- Every sheet uses the same raised surface, also with pure black, and sheet titles share one size.
- Messages at the bottom look the same everywhere, put a long Undo on its own line at large text and stay clear of the Dast Button on Home.
- The mode switcher lists modes like the rest of the launcher, and "nothing here" messages look alike.
- Editing a folder works like reordering favorites: one row per app with a cross and a handle, the row follows your finger and the others make room.
- "Add apps" in a folder is the same picker as for favorites: real icons, letters and a search field.

### Fixed
- Restoring a backup keeps every widget, also one of an app without an icon in the app list, such as Digital Wellbeing. It was dropped before.
- Canceling the password of a backup no longer leaves an empty backup file behind.
- Saving or opening a backup with a password no longer freezes the launcher; the page shows that it is working. Leaving the page right away does not cut the export short.
- While a backup is being saved or read, "Reset all settings" keeps its background instead of flashing dark.
- Restoring an older backup no longer resets your icon choices or anything else the file did not contain. Backups from 0.1.5 to 0.1.7 restore fully.
- `512 KB` in Search means kilobytes, not kilobits, and large conversions no longer round their whole digits (`1 TiB to B`).
- Words such as "pie" no longer turn into a calculation in Search.
- The first touch of the alphabet after a start is smoother: icons no longer look up the system icon shape one by one.
- Moving an app in a folder that also holds shortcuts moves it by one place, not over two.
- Reading an NFC tag for a mode vibrates only when vibrations are on.
- The music suggestion for headphones is a proper card on every wallpaper, and its buttons wrap at large text.
- The icon in the app sheet is easier to tap, "Delete folder" is red also while pressed, and the buttons for notification access wrap at large text.
- In the light theme the letters of the alphabet rail are sharp: no dark shadow under dark letters.
- Search asks for access to contacts, files and the calendar on a card with the color of the other Search surfaces, not on a white one.
- Editing an app shows its real icon instead of a letter.
- A folder counts its content the same way on Home and when it is open, and the hint after the setup names the place that exists.
- Trying another font no longer deletes the font file you imported.
- The arrow at the top of Settings does the same as Back: it leaves the editor of a mode, not the whole page, and waits while a backup runs.
- "Invert colors" works with Material You icons too.
- Settings: ticking parts of a backup no longer closes the dialog, search opens the row it found also for modes, the notification banner can be dismissed, Contacts is off while access is missing, and dialogs survive turning the phone.
- TalkBack reads each slider once, with its value and unit, and says which card of the introduction to Modes is shown.
- Clearer wording in Spanish, French, Hungarian, Hebrew and German; labels no longer break inside a word at large font sizes.
- Coming home with the gesture from an app opened in Search no longer leaves your home screen slightly smaller, with a strip along the edge that did not react to touch.
- When an app disappears while its sheet or card is open, a message says so instead of the sheet just closing.
- A widget whose app was uninstalled turns into "Widget unavailable" right away and offers a replacement.
- Turning the phone keeps the name you are typing for an app, a folder or a shortcut.
- Touching the alphabet opens the app list right at the letter. For an instant the favorites used to flash in the wrong place.
- Opening and closing Search no longer draws your home screen and the results over each other.
- Swiping an app opens its card without a jump: the icon and name stay under your finger while the card appears around them, and fold back into the row the same way. The alphabet fades away beside it instead of vanishing.
- Swiping back from the screen edge no longer scrolls the open app list under your finger, and a swipe that starts on a letter no longer makes the list jump. The list stays where it is and only fades; it also no longer flashes when you let go.
- Closing the app list no longer slides the favorites over the lines under the clock; they come in together.
- Menus and sheets slide away when you pick something in them, instead of vanishing at once.
- Resizing a widget is smooth: your home screen no longer jumps when you start or finish, the edge follows your finger exactly and then glides into place, and the new height no longer flashes back. It also works for a stack and for a widget in place of the clock.
- A player card you swipe away stays away for that song or video. It came back on its own when the player, YouTube for one, reported its pause. The next song or video shows it again.

## [0.1.7] - 2026-12-24

### Added
- Adjust the icon of a single app: invert it, change its size or thickness, remove more or less of its background, or keep its original colors. Long-press an app, then Edit.
- In the open app list the Dast Button turns into Search, even when the button is turned off on Home. Back on Home it is your button again.
- Choosing a widget has the same alphabet as Home, with the bow, the letter bubble and the dimmed neighbors. It sits on the side you chose for Home.
- Every widget you can add shows a larger preview, also widgets that only bring a live layout instead of a picture.
- "Rail moves with your finger" in the alphabet rail settings: a shorter rail that opens around your finger and goes up and down with it.
- Alphabet rail settings have "Show letters on Home". Turn it off for a clean home screen: the letters appear when you touch the edge and stay in the app list.
- A stack editor for widgets: see every page, change the order, add widgets from Home or new ones, and take pages out. A stack holds up to six widgets.
- A closed folder shows the newest notification of its apps, with the name of the app, and the sum of their counts.
- "Reorder favorites" can add apps too: tap "Add apps", tick the ones you want, and drag them into place.
- Four illustrated cards in the colors of your wallpaper explain Modes. "Work" and "Evening" are ready to start from.
- The same illustrations accompany the setup guide, What's new, Backup, the steps page, and empty screens such as a search without results.
- The alphabet rail comes in three sizes: Compact, Default and Large, with larger letters and a wider area to touch. When there are too many letters for the height, some turn into dots; touching a dot still picks its letter.
- Pulling down on Search closes it, from the field or when the results are at their start.
- "Wallpapers" in Settings > About opens the official wallpaper gallery in your browser. DastLauncher itself still never goes online.

### Changed
- When you come back straight from an app you opened from the app list, scrolled favorites or a folder, you are where you left off, no matter how long the app was open, unless the screen turned off. On phones that support it, the home gesture closes the app into the very icon you tapped. The next press of Home takes you to your favorites.
- Apps grow out of the icon you tapped, also when they are already running. A second tap while an app opens no longer interrupts it.
- The alphabet rail runs from the top of the screen down to the button instead of ending halfway.
- Widget stacks flip with a smooth transition and show small page dots below instead of arrows, so the widgets keep their full height.
- Sliding along the alphabet keeps the other apps visible, dimmed, so you see where in the list you are. They brighten again when you lift your finger.
- The search bar in Settings has a little space above it.
- The font picker in Settings shows every font in its own typeface.
- Rows on Home and in the app list light up under your finger right away, even on a quick tap, and the icon gives a little.
- The favorites sit closer to the clock and the lines under it.
- Swipe an app sideways and its notifications and shortcuts open right under your finger. Move back to fold them into the row. Your home screen no longer goes dark behind them.
- The logo in Settings > About takes the colors of your wallpaper.
- The setup guide and the backup page no longer name another launcher. The quick way to move your favorites over is still there.
- Tap the big icon at the top of an app's menu to change it.
- Swiping a suggested app away can be undone, and "Don't suggest this app" is the first choice in its menu.

### Fixed
- Choosing Edit in the menu of an app or a shortcut no longer crashes the launcher.
- In the open app list, a swipe from the screen edge at the height of the alphabet goes back to Home, on either side. Tapping and sliding along the letters works as before.
- A widget set to full width reaches both edges of the screen; a thin gap used to stay at the sides.
- Pulling the top edge of a widget no longer stretches it at the bottom. The bottom edge stays put while you drag.
- Going Home with a swipe from an app that has no icon on Home no longer leaves a stray icon on the wallpaper. The app just closes.
- The notification summary shows what your notifications say instead of "Contents hidden".
- Apps open sooner as long as none of your modes uses an NFC tag: Home then leaves the NFC reader off, so there is nothing to switch off first, and contactless payments keep working on Home.
- Dismissing the music card no longer leaves an empty space above your favorites when the player reports the same song again.
- Catching the edge of a widget again right after resizing it no longer makes it jump.
- Turning the phone while you set up a mode no longer throws away what you entered, and a wallpaper chosen meanwhile is kept. Work apps are labeled in the lists of a mode.
- The letter bubble of the alphabet has the shape of your icons again, and the star for the favorites is always an outline.
- "Bind tag" in a mode works now: hold an NFC tag to your phone and tapping it turns the mode on. The phone listens only while it asks for the tag.
- Modes can be set up now: choose the favorites and hidden apps of a mode from a list, and its wallpaper from your photos. A mode without favorites of its own keeps the ones on Home.
- The arrow that opens the notifications of a favorite is there also when app names are hidden.
- Web apps and other shortcuts pinned from a browser take the icon shape and style you chose, instead of a small shape inside another one.
- Settings > Gestures says what a swipe on an app row really opens: its notifications and shortcuts.

## [0.1.6] - 2026-12-23

### Added
- With gesture navigation on Pixel and other phones close to plain Android, a closing app shrinks back into its icon on Home.
- "What's new" in Settings > About shows the notes of this version and of the earlier ones.
- "Restart launcher" in Settings > About starts the launcher again without touching your data.
- Notifications show who wrote: the profile picture of the sender, or the initials when there is none.
- Notifications show calls with their answer and hang-up buttons, running timers, the steps of a delivery or a ride, and whether a message is a photo or a voice message.
- Reply to a message right in its card, or send one of the suggested replies with one tap. Reactions, "Mark as read", "Archive" and the other actions of the app are there too, and the cards stay open.

### Changed
- Apps open out of their icon, also from folders and from search. The icon answers the tap with a short dip.
- Coming back from an app you opened, Home settles gently and the icon bounces once. This no longer plays after a visit to Settings.
- A connected Bluetooth device gets its icon from its name too, so a car, a band, or earbuds are recognized even when they report themselves as something else. The pencil next to a device sets your own name and icon.
- A band or watch connected through Gadgetbridge shows its battery under the clock. It needs access to notifications.
- Notifications are easier to read. Chats show the last messages and who sent them, emails keep the sender, the subject and the text apart, and a sent photo appears as a small picture. Apps with several accounts, such as Instagram, show which one it is about.
- Today's steps have a shoe icon instead of a walking figure.
- The lines under the clock share one look: icons of one size close to their text, and even gaps between the items. The battery icon fills with the charge.
- Every item under the clock opens its own app. Steps open the app that counted them, the battery percentage opens the battery settings, the moon opens Do Not Disturb, and a date in dots opens the calendar.
- Settings are shorter and easier to read: clear groups, plain names, one line under each item and no repeated values. Built-in icon styles and installed icon packs have their own lists.
- Icons can be shown as the apps made them again: choose "Default" in Settings > Icons. "Material Symbols" is gone; a single app can still get a symbol of its own.
- "Pure black" is a switch of its own. It works with the system theme too, and no longer keeps the launcher dark all day.
- Search opens only after a clear swipe up: a long pull, or a short quick flick. A small pull just stretches Home a little, and search no longer shows through.
- Swiping up or down on Home vibrates once, when search or the notifications open. Pulling and letting go is silent.
- The alphabet stays in its place when you touch it. The letters bow out in a smaller, rounder wave, and app names stay readable next to it.
- The alphabet, the app list and search now share one background, so nothing changes color or flickers between them.

### Fixed
- The dot matrix clock and date draw their digits in languages with Arabic numerals too.
- Replies sent from the launcher now reach the app on Android 14 and newer.
- An opened notification no longer comes back after a moment.
- Dismissing the last notification of a group no longer leaves its summary behind.
- A notification stays in the launcher after a reply as long as the app keeps it.
- The launcher no longer crashes when an icon pack is installed or chosen.
- Large icon packs such as Whicons apply at once: the pack is read one time instead of again for every app.
- Icons made from an app's own picture have the same size as the others, sit in the middle and stay inside the chosen shape. Leftovers of the old background are gone, and closed letters keep their holes.
- Opening the icon pack settings no longer redraws every icon on Home.

## [0.1.5] - 2026-12-23

### Added
- A new setup guide with live demos of the alphabet rail, the gestures and the icon shapes. It makes DastLauncher the home app, asks for a clear yes or no to notifications, app usage, the calendar and Bluetooth, and ends on a home screen that is ready to use. It can be opened again in Settings > Home.
- A quick way to move from another launcher: its encrypted backup cannot be read, so the guide suggests the default and most used apps to tick instead.
- "What's new" after an update and in Settings > About, from the same text as the release notes, without internet access.
- Today's steps from Health Connect next to the date, on Android 14 and newer. Off until you turn them on in the home menu or in Settings > Home; the number stays in memory.
- A recovery screen after two crashes within a minute: try again, copy a technical log without personal text, or reset the app. It works offline and without the rest of the launcher.
- The phone, messages, camera and browser apps are ticked in advance when favorites are chosen.

### Changed
- Every icon now matches the colors of your wallpaper. Icons without a themed version get one made from their own picture, so the two switches for it are gone. Icon packs and per-app choices stay as you set them.
- The alphabet rail opens in a round bow and follows the finger across the screen, and its letter bubble sits closer to the letters.
- A tap on the media card opens the app that is playing.
- Black bars around a video picture are cut off in the player, so the cover fills its place.
- All 15 languages were read through and rewritten where a text sounded translated, was too long or named an Android screen wrongly.
- Times in modes and in the time zone search follow the 12- or 24-hour clock of the device.

### Fixed
- One faulty app or icon no longer crashes the whole launcher; it is skipped or gets a fallback icon.
- Damaged glance, Bluetooth or suggestion settings are replaced by the defaults instead of crashing the launcher.
- Escape closes sheets and menus, or goes one page back inside them, like the Back button.
- A tall menu ends below the status bar, so the time and the battery stay readable.
- A widget on Home ends before the alphabet rail, like the rows and the player. Only "Full width" lets it reach the edges of the screen.
- Bluetooth devices that are already connected are found, and a blocked access says how to allow it.
- A dismissed player card stays hidden until something plays again, even when the launcher restarts.

## [0.1.4] - 2026-12-22

### Added
- Favorites are reordered in their own mode, opened with "Reorder favorites" in an app's sheet or in the home menu. Rows get a handle and move at once; Done, Back or Home ends the mode.
- Icon and symbol names are translated into all 15 languages.

### Changed
- A drag on Home no longer picks up a favorite, so it only scrolls, pulls Home or opens search.
- The first-run steps slide from one to the next, and Home shows one tip at a time instead of three.

### Fixed
- The launcher no longer crashes when Android disconnects its notification access while notifications are being read.
- Search no longer opens by itself after the screen rotates or the theme changes. The Lock screen gesture had the same flaw.
- Reopening search within 30 seconds shows the results again, not only the text.
- Pressing Back on Home no longer closes Home and builds it again.
- The title in the player no longer disappears for a moment when the track changes.
- In landscape the whole alphabet rail stays below the status bar.
- The Arabic notification summary shows the right number of apps.

### Performance
- The alphabet rail and the list are smoother, because the list is drawn through one layer instead of several.
- Album covers are read only when the track changes and are kept small, which saves work and memory while music plays.
- Notifications are read less often during bursts of changes.
- Search, app sheets and the player are compiled ahead of time after an install or update.

## [0.1.3] - 2026-12-21

### Added
- Icons are evened out to the chosen icon shape, so a drawing does not touch the edge or have a large margin around it.
- Pressing a media button sends a soft wave of light across the player card. It stays off with reduced motion.
- The next album cover opens over the old one as a growing circle, and the old cover stays until the new artwork has loaded.
- Home can be pulled up and down even when everything fits on the screen, and it springs back.

### Changed
- The alphabet rail has larger letters, and its wave stays ahead of the thumb.
- App rows no longer carry the "New" and "Paused" tags. A paused app is recognized by its dimmed or desaturated icon, and TalkBack still says so.
- Search follows the finger as it is pulled in.
- Haptics follow the vibration setting everywhere, and every press ripple follows the shape of its element.

### Fixed
- Icons that draw their own plate inside the foreground layer, such as RapidRAW, show their logo at the right size.
- Closing the app list no longer shows a bare frame before Home.

### Performance
- Icons on screen load before the rest, and those of the first screen survive ordinary memory trimming.
- An icon pack is parsed once and read from a cache on later starts.
- The clock does no work while Home is not visible, and the album glow is blurred from a small copy of the cover.

## [0.1.2] - 2026-12-21

### Added
- Recently installed apps appear in the empty search view, beside eight suggestions, and follow the active mode.
- Turning on a feature asks for the permission it needs: the next event asks for the calendar, contact search for contacts, and the notification summary shows the access card when notification access is missing. The Dast Button's Lock screen action opens the accessibility disclosure instead of sitting disabled.

### Changed
- The alphabet rail has larger letters set closer together, a rounded pyramid wave under the thumb that dims letters away from it, and a bubble that moves aside only when the thumb reaches the edge. The digits and symbols section is drawn as "#".
- Back from an app opened from the app list or a folder returns to the same place within 6 s; the Home button or gesture, the screen turning off and later returns always land on Home at rest.
- Home no longer lists recently installed apps; they live in search.
- The Modes page uses the shared settings design.

### Fixed
- Home draws its finished state, icons included, as the first frame after a cold start instead of a loading spinner or letter placeholders.
- An app's name never falls back to its package or class name.

## [0.1.1] - 2026-12-21

### Added
- Home moves as a whole: a pull past either end, or a swipe at rest, stretches it with some resistance, and it springs back. Lists, search and settings share the same pull.
- Themed icons fall back to a tonal version of the app's own icon instead of a generic category symbol.

### Changed
- The alphabet rail draws every letter at every text size, in portrait, landscape and split screen; it no longer thins to dots.
- The media card is one compact, translucent row tinted by the cover. A sideways swipe pauses and hides it instead of skipping the track, and the progress line runs the card's full width.
- Colors always come from the wallpaper.
- Every themed glyph is sized to the same share of the icon shape, weighted by how much of its area is filled. A monochrome layer is no longer inset twice, so glyphs such as Google Drive's are no longer tiny.
- Extracting a logo from a legacy or adaptive icon handles gradient plates, drop shadows and plates inside plates.
- Returning to Home from the app list brings the favorites back smoothly, and Home no longer fades in on every unlock.

### Removed
- Theme presets, manual accent colors, the color picker and the `/theme` search command. Backups from 0.1.0 that name an accent still restore.

### Fixed
- Search could crash with a duplicate key for apps that have several launcher activities, for example when typing "wa".
- A row stayed highlighted after its long-press menu closed.
- Switching only between light and dark did not refresh themed icons.
- Icons cached by an earlier version kept their old glyphs after an update.

## [0.1.0] - 2026-12-20

First public development build.
