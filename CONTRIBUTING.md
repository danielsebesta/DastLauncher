# Contributing to DastLauncher

Bug reports, ideas, translations and code are welcome.

## Before you start

- **Bugs and ideas:** open an issue and pick a template. Please discuss larger changes there before you write code.
- **Specs:** [`docs/specs`](docs/specs) describes how each part of the app behaves. If your change affects that behavior, update the spec in the same pull request.
- **Code style:** [AGENTS.md](AGENTS.md) has the rules for code, Material 3 and Git.
- **Licenses:** send only code you wrote, or code under Apache-2.0, MIT or the 2- or 3-clause BSD license. Keep its copyright header and add it to [NOTICE](NOTICE). GPL and proprietary code, assets and strings can't be accepted.

## Setup

1. Install the Android SDK and JDK 17 or newer. Gradle downloads JDK 21, which compiles the code.
2. Set `ANDROID_HOME`, or create a `local.properties` file with `sdk.dir=/path/to/Android/Sdk`. On Windows, write the path as `C\:\\Users\\you\\AppData\\Local\\Android\\Sdk`.
3. Run `./gradlew check assembleDebug`. It runs all tests and checks and builds the debug APK.

Useful commands:

| Command | What it does |
|---|---|
| `./gradlew test` | Unit and screenshot tests |
| `./gradlew spotlessApply` | Formats the code |
| `./gradlew detekt` | Static analysis |
| `./gradlew :app:installDebug` | Installs the debug build on a device or emulator |
| `CI=true ./gradlew lint` | Android Lint with warnings as errors, as on CI |

## Pull requests

1. Create a branch from `main`, for example `feat/rail-wave` or `fix/search-accents`.
2. Keep the pull request to one change.
3. Write the title as a [Conventional Commit](https://www.conventionalcommits.org/), for example `feat(rail): select letter on touch-down`. Pull requests are squashed, so the title becomes the commit message. [AGENTS.md](AGENTS.md#git) lists the types and scopes.
4. Fill in the template and mark only what you checked.

Before you ask for a review, check that your change:

- has unit tests for logic and a screenshot test for new UI
- works with TalkBack, text at 200%, the dark theme and right-to-left layouts
- adds no permission or dependency without a reason in the description, and never the `INTERNET` permission
- has no code comments, apart from license headers of reused code

## Screenshot tests

Reference screenshots are in `src/test/screenshots` of each module. `./gradlew test` compares the UI with them and allows only small rendering differences between Windows and Linux. Images of failed comparisons are in `build/outputs/roborazzi`, and CI attaches them to the failed run. The screenshots rendered on CI are the reference.

After a planned visual change, run `./gradlew :<module>:recordRoborazziDebug` and look at every changed image before you commit it.

## Translations

App texts are in `res/values*/strings*.xml` of each module. English in `res/values` is the source. To fix a translation, edit the file for your language and run `python tools/check-translations.py`, which finds missing texts, plurals and placeholders. Fixing a single sentence is fine.

- Write what a native speaker would say, and keep the formal or informal tone the language already uses.
- Use the names Android uses for system screens and permissions, and keep terms the same across the app.
- Keep it short. A title has to fit a 360 dp wide screen.
- Do not translate `DastLauncher` or placeholders such as `%1$s`. Fill in every plural form.
- Store texts and release notes are in `fastlane/metadata/android/<locale>`.

## License

By contributing, you agree to license your work under the [Apache License 2.0](LICENSE) and confirm that you have the right to do so. AI-assisted contributions are welcome under the same terms, and you are responsible for what you submit.
