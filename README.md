<p align="center">
  <img src="docs/assets/brand/dast-icon-512.png" width="112" alt="DastLauncher icon">
</p>

<h1 align="center">DastLauncher</h1>

<p align="center">
  A list-first Android launcher you can drive with one thumb.<br>
  Jetpack Compose · Material 3 Expressive · no internet permission.
</p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/licence-Apache--2.0-blue" alt="Licence: Apache-2.0"></a>
  <img src="https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white" alt="Android 10+">
  <img src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin and Jetpack Compose">
  <img src="https://img.shields.io/badge/status-pre--1.0-orange" alt="Status: pre-1.0">
</p>

| Home | App list | Search |
|---|---|---|
| ![Home with clock, favourites and alphabet rail](docs/screenshots/home-portrait.png) | ![Alphabetical app list](docs/screenshots/home-list.png) | ![Search across apps, settings and tools](docs/screenshots/search.png) |

| Dast Button | App sheet | Themes |
|---|---|---|
| ![Dast Button quick pick](docs/screenshots/dast-button.png) | ![App sheet](docs/screenshots/app-sheet.png) | ![Theme presets](docs/screenshots/themes.png) |

## Why

- **One thumb.** Favourites sit where your thumb rests, and an alphabet rail on the edge reaches any app in one gesture. Left-handed? Mirror it.
- **Search everything.** One field finds apps, shortcuts, contacts and settings, does sums and unit conversions, and Enter opens the best match.
- **See without opening.** The newest notification shows under its app, and media controls and your next event sit on home.
- **Private by construction.** No internet permission, no account, no analytics. Notification content never leaves memory.
- **For everyone.** Every gesture has a tap alternative, and TalkBack, large text and right-to-left layouts are part of done.

## Features

- **Home and alphabet rail.** One column of favourites, folders, suggestions and A–Z sections, with a wave-shaped rail that follows the thumb.
- **Dast Button.** A thumb-side button with configurable tap and swipe actions and a long-press quick pick.
- **Glance header.** Eight clock styles, next event, alarm, timer and battery, with configurable tap targets.
- **Connected search.** Typo-tolerant ranking over apps, device settings, contacts, shortcuts, a calculator, a unit converter, time zones and slash commands.
- **Notifications and media.** Previews under each app, inline replies and actions, a notification summary and digest, and a media card.
- **Widgets.** Inline widgets with resizing, swipeable stacks, a clock replacement, full-screen widgets and widgets inside app popups.
- **Themes.** Light, dark and black modes, wallpaper or custom accents, presets, twelve icon shapes, icon packs and bundled or custom fonts.
- **Profiles and backup.** Work profile and Private Space support, and optional AES-256-GCM encrypted local backup.

## Install

There is no public release yet. To try it, build the debug APK:

```sh
./gradlew :app:installDebug
```

Then pick DastLauncher as the home app when Android asks, or open its settings from the app drawer of your current launcher.

## Build

You need the Android SDK (the platform named by `androidCompileSdk` in [`gradle/libs.versions.toml`](gradle/libs.versions.toml)) and JDK 17 or newer; Gradle downloads the JDK 21 toolchain itself. Point Gradle at the SDK with `ANDROID_HOME` or a git-ignored `local.properties`:

```properties
sdk.dir=/path/to/Android/Sdk
```

| Command | What it does |
|---|---|
| `./gradlew check assembleDebug` | Unit and screenshot tests, detekt, Spotless and Lint, then the debug APK |
| `./gradlew test` | Unit tests, including Robolectric and Compose UI tests |
| `./gradlew spotlessApply` | Formats the code |
| `./gradlew :app:installDebug` | Installs the debug build on a connected device |

## Tech stack

Kotlin · Jetpack Compose · Material 3 Expressive · Hilt · Room · DataStore · Navigation 3 · Coroutines and Flow · Coil 3. Android 10 (API 29) and newer. See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the decisions and the module map.

## Contributing

Contributions are welcome. Start with [CONTRIBUTING.md](CONTRIBUTING.md), and please read the [clean-room policy](docs/CLEAN_ROOM.md) before you write code. Security issues go through the [security policy](SECURITY.md), not public issues.

## Privacy

DastLauncher works fully offline. What it stores and why is described in [docs/privacy.md](docs/privacy.md).

## Acknowledgements

DastLauncher learns from the ideas of many launchers, among them Niagara Launcher, Kvaesitso, Pixel Launcher and ARK Launcher. It contains no code or assets from proprietary or GPL-licensed launchers and is not affiliated with any of them. Reused permissively licensed code is credited in [NOTICE](NOTICE).

## Licence

[Apache License 2.0](LICENSE)
