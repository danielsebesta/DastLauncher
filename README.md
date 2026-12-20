<p align="center">
  <img src="docs/assets/brand/dast-icon-512.png" width="112" alt="DastLauncher icon">
</p>

<h1 align="center">DastLauncher</h1>

<p align="center">
  <strong>Yet another minimal list-based Android launcher.</strong><br>
  One-handed · Material 3 Expressive · No internet permission
</p>

<p align="center">
  <a href="https://github.com/danielsebesta/DastLauncher/releases/latest"><img src="https://img.shields.io/github/v/release/danielsebesta/DastLauncher?label=release" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/licence-Apache--2.0-blue" alt="Licence: Apache-2.0"></a>
  <img src="https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white" alt="Android 10+">
  <img src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin and Jetpack Compose">
  <img src="https://img.shields.io/badge/status-pre--1.0-orange" alt="Status: pre-1.0">
</p>

<p align="center">
  <a href="https://github.com/danielsebesta/DastLauncher/releases/latest"><img src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" height="80" alt="Get it on GitHub"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/danielsebesta/DastLauncher"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" height="80" alt="Get it on Obtainium"></a>
</p>

| Home | App list | Search |
|---|---|---|
| ![Home with the clock, the next event, the media card and favourites](fastlane/metadata/android/en-US/images/phoneScreenshots/1_home.png) | ![Scrubbing the alphabet rail through the app list](fastlane/metadata/android/en-US/images/phoneScreenshots/2_list.png) | ![Search across apps, settings and tools](fastlane/metadata/android/en-US/images/phoneScreenshots/3_search.png) |

| Dast Button | App sheet | Themes |
|---|---|---|
| ![Dast Button actions](fastlane/metadata/android/en-US/images/phoneScreenshots/4_dast_button.png) | ![App sheet](fastlane/metadata/android/en-US/images/phoneScreenshots/5_app_sheet.png) | ![Theme presets](fastlane/metadata/android/en-US/images/phoneScreenshots/6_themes.png) |

## What it does

- **One-handed home.** Favourites, folders, suggestions and an A–Z app list in one column, with an alphabet rail on the thumb side. Left-handed layout included.
- **Dast Button.** A thumb-side button with your own tap and swipe actions and a long-press quick pick.
- **Glance header.** Clock in nine styles, the next event, the next alarm and the battery. Each opens its app.
- **Search.** Typo-tolerant search across apps, contacts, shortcuts and device settings, plus a calculator, unit converter, time zones and `/commands`.
- **Notifications and media.** The newest notification and quick replies under each app, a summary for noisy apps, and a media card on home.
- **Widgets.** Resizable inline widgets, stacks, a clock replacement and full-screen widgets.
- **Theming.** Light, dark and pure black, wallpaper or custom accents, presets, icon shapes, icon packs and custom fonts.
- **Profiles and backup.** Work profile, Private Space and local backups encrypted with AES-256-GCM.
- **Accessible.** Every gesture has a tap alternative. TalkBack, 200 % font scale and right-to-left layouts are supported.
- **Offline.** No `INTERNET` permission, no account, no analytics. Notification content stays in memory.

## Install

- **Obtainium** keeps DastLauncher up to date straight from GitHub Releases. With Obtainium installed, [add DastLauncher in one tap](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/danielsebesta/DastLauncher), or add `https://github.com/danielsebesta/DastLauncher` as a new app.
- **Manually:** download `DastLauncher-vX.Y.Z.apk` and `SHA256SUMS` from the [latest release](https://github.com/danielsebesta/DastLauncher/releases/latest) into the same folder, check the APK with `sha256sum -c SHA256SUMS`, then install it.

Pick DastLauncher when Android asks for a home app, or open its settings from your current launcher's app drawer. Android 10 or newer.

## Build

You need the Android SDK (the platform named by `androidCompileSdk` in [`gradle/libs.versions.toml`](gradle/libs.versions.toml)) and JDK 17 or newer; Gradle fetches the JDK 21 toolchain on its own. Point Gradle at the SDK with `ANDROID_HOME` or a git-ignored `local.properties`:

```properties
sdk.dir=/path/to/Android/Sdk
```

| Command | What it does |
|---|---|
| `./gradlew check assembleDebug` | Unit and screenshot tests, detekt, Spotless and Lint, then the debug APK |
| `./gradlew test` | Unit tests, including Robolectric and Compose UI tests |
| `./gradlew spotlessApply` | Formats Kotlin sources and Gradle scripts |
| `./gradlew :app:installDebug` | Installs the debug build on a connected device |

## Stack

Kotlin · Jetpack Compose · Material 3 Expressive · Android 10+

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the rest.

## Privacy

The app has no internet permission. What it stores on the device, and why, is described in [docs/privacy.md](docs/privacy.md).

## Credits

DastLauncher takes ideas from other launchers, especially Niagara Launcher, Kvaesitso, Pixel Launcher and ARK Launcher. It is not affiliated with any of them, and reused permissively licensed code is credited in [NOTICE](NOTICE).

## Contributing

Pull requests and bug reports are welcome. Start with [CONTRIBUTING.md](CONTRIBUTING.md). Security issues go privately through the [security policy](SECURITY.md).

## Licence

[Apache License 2.0](LICENSE)
