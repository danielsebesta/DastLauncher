<h1 align="center">
  <a href="https://dastlauncher.app"><img src="fastlane/metadata/android/en-US/images/featureGraphic.png" width="100%" alt="DastLauncher: a one-handed, list-first launcher with no internet permission"></a>
</h1>

<p align="center">
  <strong>Yet another minimal list-based Android launcher.</strong><br>
  Your favourites under your thumb, every other app one slide down the alphabet.
</p>

<p align="center">
  <a href="https://dastlauncher.app"><b>dastlauncher.app</b></a> ·
  <a href="#install">Install</a> ·
  <a href="#what-it-does">Features</a> ·
  <a href="https://dastlauncher.app/wallpapers/">Wallpapers</a> ·
  <a href="CONTRIBUTING.md">Contribute</a>
</p>

<p align="center">
  <a href="https://github.com/danielsebesta/DastLauncher/releases/latest"><img src="https://img.shields.io/github/v/release/danielsebesta/DastLauncher?label=release" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/licence-Apache--2.0-blue" alt="Licence: Apache-2.0"></a>
  <a href="https://scorecard.dev/viewer/?uri=github.com/danielsebesta/DastLauncher"><img src="https://api.scorecard.dev/projects/github.com/danielsebesta/DastLauncher/badge" alt="OpenSSF Scorecard"></a>
  <img src="https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white" alt="Android 10+">
</p>

<p align="center">
  <a href="https://github.com/danielsebesta/DastLauncher/releases/latest"><img src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" width="31%" align="middle" alt="Get it on GitHub"></a>
  <a href="https://zapstore.dev/apps/dev.sebesta.dastlauncher"><img src="https://zapstore.dev/public/get-it-on-zapstore.svg" width="27%" align="middle" alt="Get it on Zapstore"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/danielsebesta/DastLauncher"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" width="31%" align="middle" alt="Get it on Obtainium"></a>
</p>

## See it move

<table>
  <tr>
    <td width="33%" valign="top"><img src="docs/assets/readme/rail.webp" alt="A finger slides down the alphabet and the list follows letter by letter"></td>
    <td width="33%" valign="top"><img src="docs/assets/readme/popup.webp" alt="A message is answered from a popup on Home"></td>
    <td width="33%" valign="top"><img src="docs/assets/readme/search.webp" alt="A misspelt query still finds the calendar"></td>
  </tr>
  <tr>
    <td align="center"><b>One slide</b><br><sub>to any app</sub></td>
    <td align="center"><b>Reply</b><br><sub>from Home</sub></td>
    <td align="center"><b>Typos</b><br><sub>are fine</sub></td>
  </tr>
</table>

<table>
  <tr>
    <td width="33%" valign="top"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4_dast_button.png" alt="Dast Button actions"></td>
    <td width="33%" valign="top"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5_app_sheet.png" alt="App sheet"></td>
    <td width="33%" valign="top"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6_appearance.png" alt="Themed icons in the Soft burst shape, coloured from the wallpaper"></td>
  </tr>
  <tr>
    <td align="center"><b>Dast Button</b><br><sub>your actions</sub></td>
    <td align="center"><b>App sheet</b><br><sub>long-press</sub></td>
    <td align="center"><b>Theming</b><br><sub>your colours</sub></td>
  </tr>
</table>

## Why

I wanted a fast, one-handed list launcher that feels native to Material 3 Expressive, works completely offline and doesn't lock the basics behind a paywall. I couldn't find one, so I wrote it, and it's the launcher on my own phone every day.

It is still before 1.0: I'm smoothing rough edges and defaults still move, and now and then something breaks. Bug reports with a log, and ideas about how it feels to use, are very welcome.

## What it does

- **One-handed home.** Favourites, folders and the whole A–Z app list in one column, with an alphabet rail on the thumb side and a Dast Button for your own tap and swipe actions. Left-handed layout included.
- **Glance and notifications.** A clock in nine styles with the next event, alarm, battery and today's steps from Health Connect; the newest notification and quick replies under each app; a media card on home.
- **Search.** Typo-tolerant search across apps, contacts, shortcuts and device settings, plus a calculator, unit converter, time zones and `/commands`.
- **Widgets.** Resizable inline widgets, stacks, a clock replacement and full-screen widgets.
- **Theming.** Colours from your wallpaper in light, dark or pure black, icon shapes, icon packs and custom fonts.
- **Profiles and backup.** Work profile, Private Space and local backups encrypted with AES-256-GCM.
- **Accessible, in 15 languages.** Every gesture has a tap alternative, and TalkBack, 200 % text and right-to-left layouts are supported. Spot an awkward translation? See [Translations](CONTRIBUTING.md#translations).

## What it doesn't do

- No grid of icons and no pages of them: home is one list.
- No internet permission, so no weather from an API, no feeds and nothing fetched in the background. Notification content stays in memory.
- No account, no analytics, no ads and no paid tier.

## Install

- **Obtainium** keeps DastLauncher up to date straight from GitHub Releases. With Obtainium installed, [add DastLauncher in one tap](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/danielsebesta/DastLauncher), or add `https://github.com/danielsebesta/DastLauncher` as a new app.
- **[Zapstore](https://zapstore.dev/apps/dev.sebesta.dastlauncher)** lists DastLauncher and publishes each new GitHub release.
- **Manually:** download the APK from the [latest release](https://github.com/danielsebesta/DastLauncher/releases/latest).

Pick DastLauncher when Android asks for a home app, or open its settings from your current launcher's app drawer. Android 10 or newer.

<details>
<summary>Verify what you downloaded</summary>

Download `DastLauncher-vX.Y.Z.apk` and `SHA256SUMS` from the [latest release](https://github.com/danielsebesta/DastLauncher/releases/latest) into the same folder, check the APK with `sha256sum -c SHA256SUMS`, then install it. From 0.1.10, `gh attestation verify DastLauncher-vX.Y.Z.apk --repo danielsebesta/DastLauncher` also proves that GitHub Actions built the file from this repository.

Release APKs are signed with this certificate. Compare it with the output of `apksigner verify --print-certs DastLauncher-vX.Y.Z.apk`:

```
SHA-256: 9b09716513c6a5b1893cd80c769c30f1f2e9b383e9baeefcf8c96dbf6a738917
```

</details>

## Build

<details>
<summary>Build it from source</summary>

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

Built with Kotlin, Jetpack Compose and Material 3 Expressive; see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the decisions and the module map.

</details>

## Privacy

The app has no internet permission. What it stores on the device, and why, is described in [docs/privacy.md](docs/privacy.md).

## Credits

DastLauncher takes ideas from other launchers, especially Niagara Launcher, Kvaesitso, Pixel Launcher and ARK Launcher. It is not affiliated with any of them, and reused permissively licensed code is credited in [NOTICE](NOTICE).

## Contributing

Pull requests and bug reports are welcome. Start with [CONTRIBUTING.md](CONTRIBUTING.md). Security issues go privately through the [security policy](SECURITY.md).

## Licence

[Apache License 2.0](LICENSE)
