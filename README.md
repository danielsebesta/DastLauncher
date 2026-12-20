<p align="center">
  <img src="docs/assets/brand/dast-icon-512.png" width="112" alt="DastLauncher icon">
</p>

<h1 align="center">DastLauncher</h1>

<p align="center">
  <strong>Yet another minimal, list-based Android launcher.</strong><br>
  Phones got bigger. Thumbs didn't.<br>
  <sub>Jetpack Compose · Material 3 Expressive · zero internet permission</sub>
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

## Wait, another one?

Fair question. There are great list launchers already. This one exists because I wanted one that is open source, speaks Material 3 Expressive, never asks for the internet, and sweats details nobody will notice until they are missing.

- **Built for lazy thumbs.** Favourites sit where your thumb already rests. Everything else is one slide down an A–Z rail that bends out of the way. Left-handed? Flip it.
- **Search that does things.** One field for apps, contacts, shortcuts, settings, sums, unit conversions and time zones. Enter opens the best match.
- **Less app-hopping.** The newest notification shows under its app, and media controls and your next event sit right on home.
- **Offline out of stubbornness.** No `INTERNET` permission, no account, no analytics. Notification content never touches the disk.
- **Usable by everyone.** Every gesture has a tap alternative. TalkBack, 200 % font scale and right-to-left layouts are part of done, not a follow-up.

## What's in the box

- **Home and wave rail.** Favourites, folders, suggestions and A–Z sections in one column, with an edge rail that waves around your thumb.
- **Dast Button.** A thumb-side button with your own tap and swipe actions, plus a long-press quick pick.
- **Glance header.** Eight clock styles, your next event, the next alarm and the battery, each a tap away from its app.
- **Search.** Typo-tolerant, across apps, device settings, contacts, shortcuts, a calculator, a unit converter, time zones and `/commands`.
- **Notifications and media.** Previews and quick replies under each app, a summary and digest for the noisy ones, and a media card.
- **Widgets, yes, even here.** Resizable inline widgets, swipeable stacks, a clock replacement, full-screen widgets and widgets inside app popups.
- **Theming rabbit hole.** Light, dark and pure black, wallpaper or custom accents, presets, twelve icon shapes, icon packs and your own fonts.
- **Grown-up stuff.** Work profile, Private Space and local backups encrypted with AES-256-GCM.

## Try it

No release APK yet, so you are early. If you don't mind building from source:

```sh
./gradlew :app:installDebug
```

Pick DastLauncher when Android asks for a home app, or open its settings from your current launcher's app drawer.

## Build it yourself

You need the Android SDK (the platform named by `androidCompileSdk` in [`gradle/libs.versions.toml`](gradle/libs.versions.toml)) and JDK 17 or newer; Gradle fetches the JDK 21 toolchain on its own. Point Gradle at the SDK with `ANDROID_HOME` or a git-ignored `local.properties`:

```properties
sdk.dir=/path/to/Android/Sdk
```

| Command | What it does |
|---|---|
| `./gradlew check assembleDebug` | Unit and screenshot tests, detekt, Spotless and Lint, then the debug APK |
| `./gradlew test` | Unit tests, including Robolectric and Compose UI tests |
| `./gradlew spotlessApply` | Fixes formatting, so CI stops complaining |
| `./gradlew :app:installDebug` | Installs the debug build on a connected device |

## Under the hood

Kotlin · Jetpack Compose · Material 3 Expressive · Hilt · Room · DataStore · Navigation 3 · Coroutines · Coil 3. Android 10 and up. Why it is built the way it is lives in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Privacy, the short version

The app cannot phone home: it does not have the permission. What it keeps on the device, and why, is in [docs/privacy.md](docs/privacy.md).

## Standing on tall shoulders

DastLauncher happily borrows good ideas from launchers I respect, especially Niagara Launcher, Kvaesitso, Pixel Launcher and ARK Launcher. It is not affiliated with any of them, and reused permissively licensed code is credited in [NOTICE](NOTICE).

## Contributing

Pull requests, bug reports and "this feels weird on my phone" issues are all welcome. Start with [CONTRIBUTING.md](CONTRIBUTING.md). Security issues go privately through the [security policy](SECURITY.md).

## Licence

[Apache License 2.0](LICENSE)
