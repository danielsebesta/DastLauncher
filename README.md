<h1 align="center">
  <a href="https://dastlauncher.app"><img src="docs/assets/readme/hero.webp" width="100%" alt="DastLauncher, the one-handed, list-first Android launcher"></a>
</h1>

<p align="center">
  Your favorites on Home and every other app one slide away.<br>
  Free and open source, with no ads, no accounts and <b>no internet permission</b>.
</p>

<p align="center">
  <a href="https://github.com/danielsebesta/DastLauncher/releases/latest"><img src="docs/assets/readme/get-apk.webp" width="29%" alt="Download the APK from GitHub"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/danielsebesta/DastLauncher"><img src="docs/assets/readme/get-obtainium.webp" width="29%" alt="Get it on Obtainium"></a>
  <a href="https://zapstore.dev/apps/dev.sebesta.dastlauncher"><img src="docs/assets/readme/get-zapstore.webp" width="29%" alt="Get it on Zapstore"></a>
</p>

<p align="center">
  <a href="https://github.com/danielsebesta/DastLauncher/releases/latest"><img src="https://img.shields.io/github/v/release/danielsebesta/DastLauncher?label=release" alt="Latest release"></a>
  <a href="https://github.com/danielsebesta/DastLauncher/releases"><img src="https://img.shields.io/github/downloads/danielsebesta/DastLauncher/total" alt="GitHub downloads"></a>
  <img src="https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white" alt="Android 10 or newer">
</p>

<p align="center">
  <a href="https://dastlauncher.app"><b>Website</b></a> ·
  <a href="https://dastlauncher.app/wallpapers/">Wallpapers</a> ·
  <a href="#install">Install</a> ·
  <a href="#privacy">Privacy</a> ·
  <a href="#contributing">Contribute</a>
</p>

<p align="center">
  <img src="docs/assets/readme/card-rail.webp" width="49%" alt="Slide to any letter: the alphabet rail bends around your thumb while the app list scrolls">
  <img src="docs/assets/readme/card-reply.webp" width="49%" alt="Reply from Home: answering a message in a popup next to the app">
</p>
<p align="center">
  <img src="docs/assets/readme/card-search.webp" width="49%" alt="Search finds it anyway: an app found even with a typo">
  <img src="docs/assets/readme/card-breathing.webp" width="49%" alt="Take a breath first: a flower opens and closes with your breath before you leave a mode">
</p>
<p align="center">
  <img src="docs/assets/readme/card-detox.webp" width="99%" alt="Detox mode: the same Home in color and in black and gray">
</p>

## Why

I wanted a fast, offline, one-handed list launcher in Material 3 without paywalls, so I built one for my own phone.

It's pre-1.0: defaults change and things occasionally break. Bug reports with logs are welcome.

## Features

| Area | What you get |
|---|---|
| **Home** | Favorites, folders and the A–Z list in one column, or two on tablets and unfolded foldables. The alphabet rail sits on the right or left |
| **Focus modes** | Detox, Work, Evening or your own, started by a schedule, Do Not Disturb, a Focus timer or an NFC tag. Optional Monochrome look, and a breathing pause before you open distracting apps or leave a mode |
| **Dast Button** | One button with tap and swipe actions you choose |
| **Clock** | Eleven styles, with the next event, alarm, battery and Health Connect steps below |
| **Notifications** | Previews, quick replies and media controls |
| **Search** | Apps, contacts, shortcuts and device settings, plus a calculator, unit and time zone conversion, and `/commands` |
| **Widgets** | Resizable, stacked or full screen, or in place of the clock |
| **Look** | Wallpaper colors, light, dark and pure black themes, icon shapes, icon packs and custom fonts |
| **Profiles** | Work profile and Private Space |
| **Backups** | Local, and encrypted with AES-256-GCM when you set a password |
| **Accessibility** | TalkBack, text up to 200%, right-to-left layouts, and a tap alternative for every gesture |
| **Languages** | 15 ([translations](CONTRIBUTING.md#translations)) |

With no internet permission, weather comes from a [weather app that sends it](docs/weather-provider.md).

<details>
<summary>More screenshots</summary>

<table>
  <tr>
    <td width="33%" valign="top"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4_dast_button.png" alt="Dast Button actions"></td>
    <td width="33%" valign="top"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5_app_sheet.png" alt="App sheet"></td>
    <td width="33%" valign="top"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6_appearance.png" alt="Themed icons in the Soft burst shape, colored from the wallpaper"></td>
  </tr>
  <tr>
    <td align="center"><sub>Dast Button</sub></td>
    <td align="center"><sub>App sheet</sub></td>
    <td align="center"><sub>Themed icons</sub></td>
  </tr>
</table>

</details>

## Install

DastLauncher needs Android 10 or newer.

- **[Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/danielsebesta/DastLauncher):** installs and updates the app from GitHub Releases. You can also add `https://github.com/danielsebesta/DastLauncher` by hand.
- **[Zapstore](https://zapstore.dev/apps/dev.sebesta.dastlauncher):** gets every release.
- **APK:** download it from the [latest release](https://github.com/danielsebesta/DastLauncher/releases/latest).

To look around first, open DastLauncher from your current launcher and tap "Try it first". Your default home app stays the same until you change it.

<details>
<summary>Verify what you downloaded</summary>

Download `DastLauncher-vX.Y.Z.apk` and `SHA256SUMS` from the [latest release](https://github.com/danielsebesta/DastLauncher/releases/latest) into the same folder, then run:

```sh
sha256sum -c SHA256SUMS
gh attestation verify DastLauncher-vX.Y.Z.apk --repo danielsebesta/DastLauncher
apksigner verify --print-certs DastLauncher-vX.Y.Z.apk
```

The second command shows that GitHub Actions built the file from this repository (version 0.1.10 and later). The third one prints the signing certificate, which must be:

```
SHA-256: 9b09716513c6a5b1893cd80c769c30f1f2e9b383e9baeefcf8c96dbf6a738917
```

</details>

## Privacy

DastLauncher keeps your data on the phone. What you send to another app, such as a web search or a reply to a message, is handled by that app. A backup goes where you save it. The [privacy policy](docs/privacy.md) lists what the app stores and why.

## Build

<p>
  <a href="https://github.com/danielsebesta/DastLauncher/actions/workflows/ci.yml?query=branch%3Amain"><img src="https://img.shields.io/github/actions/workflow/status/danielsebesta/DastLauncher/ci.yml?branch=main&label=CI" alt="CI status"></a>
  <a href="https://scorecard.dev/viewer/?uri=github.com/danielsebesta/DastLauncher"><img src="https://api.scorecard.dev/projects/github.com/danielsebesta/DastLauncher/badge" alt="OpenSSF Scorecard"></a>
</p>

<details>
<summary>Build it from source</summary>

You need JDK 17 or newer and the Android SDK platform set as `androidCompileSdk` in [`gradle/libs.versions.toml`](gradle/libs.versions.toml). Gradle downloads JDK 21 for the build itself. Set `ANDROID_HOME`, or create a `local.properties` file:

```properties
sdk.dir=/path/to/Android/Sdk
```

| Command | What it does |
|---|---|
| `./gradlew check assembleDebug` | Unit and screenshot tests, detekt, Spotless and Lint, then the debug APK |
| `./gradlew test` | Unit tests, including Robolectric and Compose UI tests |
| `./gradlew spotlessApply` | Formats Kotlin sources and Gradle scripts |
| `./gradlew :app:installDebug` | Installs the debug build on a connected device |

[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) lists the main technical choices and the modules. The behavior of each screen is described in [docs/specs](docs/specs).

</details>

## Contributing

Bug reports, translations and pull requests are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) before you start. Please report security problems in private, as described in [SECURITY.md](SECURITY.md).

## Listed in

- [Open Source Android Apps](https://github.com/pcqpcq/open-source-android-apps/blob/master/categories/personalization.md)
- [Awesome Android Root](https://github.com/awesome-android-root/awesome-android-root/blob/main/docs/apps-and-modules/customization.md)
- [Xingshu's list of free and open-source software](https://github.com/xszn/xszn.github.io/blob/main/src/software/system.md)

## Credits

DastLauncher takes ideas from Niagara Launcher, Kvaesitso, Pixel Launcher and ARK Launcher. It is not affiliated with any of them. [NOTICE](NOTICE) lists the code and fonts it reuses.

## License

[Apache License 2.0](LICENSE)

If DastLauncher is useful to you, a star on GitHub helps other people find it.
