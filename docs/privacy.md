# Privacy statement

DastLauncher is designed to collect nothing.

- **No network access.** The app declares no `INTERNET` permission,
  so Android itself prevents it from opening network connections.
  There is no server, no account, no sign-in, and no cloud sync.
- **No telemetry or analytics.** No usage statistics, crash reports,
  advertising identifiers, or diagnostics are sent anywhere, because
  there is nowhere for them to be sent.
- **No third-party trackers.** The app does not embed advertising or
  analytics SDKs.

If a future version changes any of the above, this document and
the permission list must be changed publicly before that version
is released.

## What stays on the device

All data the launcher has stays in the app's private storage on
your phone unless you explicitly export it:

- **Launcher settings and layout** — your configuration, folders,
  icon choices, and similar preferences.
- **App usage information** — if you grant usage access (see below),
  the launcher can read how recently and how often apps were used in
  order to order and surface them. This is read from Android on the
  device and is not transmitted anywhere.
- **Notification content** — notification features operate on
  notifications delivered to the device. Notification text is
  sensitive: it is handled on-device only and must never be written
  into backups or logs. If you turn on **Group quiet notifications**, the launcher
  dismisses eligible low-priority notifications after Android posts a silent
  summary with counts only. You may briefly see the original. The list and
  opening actions stay in memory and are lost when notification access is
  disconnected or the launcher process stops. Turning the option off stops
  future grouping. Android cannot restore dismissed originals.
  An explicit summary rule can also group eligible notifications of normal
  importance. Rules stay on this device. They store the personal app's package
  name, the choice and, for a channel, a fingerprint of its identifier.
  Notification text and channel names are never saved. Rules stay out of backups.
  When you snooze a notification, Android handles its return. DastLauncher
  keeps no copy for later delivery.
- **Contacts matched in search** — if you grant the contacts
  permission, search can match contact names in memory so you can
  find people alongside apps. Contacts are not copied into the
  launcher's storage and are not transmitted anywhere.
- **Private Space / private profile** — where Android provides a
  private profile, the launcher must not surface its apps, icons, or
  content outside the places Android itself exposes them, and must
  respect the profile being locked or hidden. The launcher does not
  copy private-profile data into its own storage, backups, or logs.
  This is discretion in the UI, not a security boundary against
  someone who can unlock the device.

## Backups are user-controlled

Backup and restore work with files you choose: you decide whether to
create a backup, what password protects it, and where the file goes
(local storage, a computer, a cloud drive you pick). The launcher
does not upload backups anywhere by itself. Anyone who obtains a
backup file and its password can read what is in it, so store it
like you would any other personal file. Notification content and
Private Space data do not belong in backups.

## Permissions and why they exist

The setup guide explains four of them and asks for a clear yes or no to
each. Everything else is requested only by the feature that needs it.
If you decline one, the feature that needs it is limited or stays off, and
the rest of the launcher works:

- **Notification access** — an access you grant in Android system
  settings. Shows message previews, unread counts and the music
  player. Notification text stays in memory and is never saved.
- **Usage access (`PACKAGE_USAGE_STATS`)** — an app-op you grant in
  Android system settings, not a runtime prompt. Lets the launcher
  suggest the apps you use most, order apps by recent/frequent use and
  show screen-time style information. Without it, ordering falls back
  to non-usage signals.
- **Calendar (`READ_CALENDAR`)** — shows your next event under the
  clock and finds events in search. Events are read when shown and are
  not stored.
- **Nearby devices (`BLUETOOTH_CONNECT`, Android 12 and newer)** — optional
  permission for the Bluetooth battery display. If you decline or revoke
  access, the display is unavailable. The launcher never scans for devices.
- **Steps (`android.permission.health.READ_STEPS`)** — shows today's
  number of steps from Health Connect next to the date, on Android 14
  and newer. Off until you turn it on. The number is read only while
  the home screen or Settings is open, stays in memory, and is never
  saved, backed up or sent. No other health data is read, and nothing
  is written to Health Connect.
- **Contacts (`READ_CONTACTS`)** — lets search match contact names
  in memory. Nothing is written to disk from your contacts. Without
  it, search simply does not return people.
- **Access hidden profiles (`ACCESS_HIDDEN_PROFILES`)** — lets the
  private profile appear through Android's launcher APIs on versions
  that require it, together with the home role. It does not grant
  access to the contents of private-profile apps.
- **Home role** — a launcher has to be the default home app.
  Android asks you to confirm this.

The app intentionally does not request `INTERNET` or the broad
`QUERY_ALL_PACKAGES` package-visibility permission. The launcher
discovers launchable apps and icon packs through narrow intent
queries instead.

<!-- Maintainer: before first release, re-check this list line by
     line against the merged release manifest. This draft is grounded
     in the module manifests available offline at writing time; the
     app module manifest was not part of that snapshot. -->

## Data deletion

Uninstalling the app removes its private storage from the device.
Backup files you exported are yours and remain wherever you put
them until you delete them. There is no account to close and no
server-side data to request deletion of, because none exists.

## Changes to this statement

Changes to this statement are recorded in the repository history.
