# Contributing

Thanks for helping with DastLauncher. Bug reports, ideas, translations and code are all welcome.

## Before you start

- **Bugs and ideas:** open an issue with the matching template. For a larger change, agree on the behavior in an issue before you write code.
- **Licenses:** submit only code you wrote, or code under a license compatible with Apache-2.0 (Apache-2.0, MIT, BSD) with its copyright header kept and an entry in [NOTICE](NOTICE). GPL and proprietary code, assets and strings are never accepted.
- **Specs:** the behavior of each area is described in [`docs/specs/`](docs/specs). Build what the spec says, or propose a change to it in the same pull request.
- **Conventions:** [AGENTS.md](AGENTS.md) holds the code style, the Material 3 rules and the Git conventions. It applies to humans and coding agents alike.

## Setup

1. Install the Android SDK and JDK 17 or newer. Gradle downloads the JDK 21 toolchain that compiles the code.
2. Point Gradle at the SDK with `ANDROID_HOME`, or create a git-ignored `local.properties` with `sdk.dir=/path/to/Android/Sdk`. On Windows, escape it as `sdk.dir=C\:\\Users\\you\\AppData\\Local\\Android\\Sdk`.
3. Run `./gradlew check assembleDebug`. It runs the unit and screenshot tests, detekt, Spotless and Lint, and builds the debug APK.

Useful commands:

| Command | What it does |
|---|---|
| `./gradlew test` | Unit tests only |
| `./gradlew spotlessApply` | Formats the code; run it before you commit |
| `./gradlew detekt` | Static analysis |
| `./gradlew :app:installDebug` | Installs the debug build on a device or emulator |
| `CI=true ./gradlew lint` | Lint as CI runs it, with warnings as errors |

## Workflow

1. Branch from `main`: `feat/rail-wave`, `fix/search-accents`.
2. Commit with [Conventional Commits](https://www.conventionalcommits.org/): `feat(rail): select letter on touch-down`. Types and scopes are listed in [AGENTS.md](AGENTS.md#git). Do not add co-author or tool attribution trailers.
3. Keep a pull request to one logical change and fill in the template honestly: say what you checked and what you did not.
4. Pull requests are squash-merged, and the title becomes the commit message, so it must follow the convention.

## A good change

- It does what the spec says and nothing more.
- It has tests: unit tests for logic, a screenshot test for new UI.
- It works with TalkBack, 200 % font scale, dark theme and right-to-left layouts.
- It adds no permission and no dependency without a stated reason. The app never gets the `INTERNET` permission.
- Use descriptive names. Code has no comments apart from the license headers of reused code.

## Screenshot tests

Components and screens have golden screenshots under each module's `src/test/screenshots`. `./gradlew test` compares against them and fails on any pixel that differs by more than rasterization noise between Windows and Linux (`screenshotOptions()` in `core/testing`); the diff images land in the module's `build/outputs/roborazzi`, and CI uploads them when a test fails. The goldens rendered on Linux CI are canonical.

After an intended visual change, run `./gradlew :<module>:recordRoborazziDebug`, open every changed PNG and look at it, then commit them. Never commit a blank or visibly broken render.

## Translations

User-visible text lives in `res/values*/strings*.xml` of each module; English in `res/values` is the source. To fix a text, edit the matching `values-<locale>` file and run `python tools/check-translations.py`, which checks placeholders, plurals and missing texts. A pull request that corrects a single sentence is welcome.

- Write what a native speaker would say, not a word-for-word translation, and keep the form of address the language already uses.
- Use Android's own words for system screens and permissions, and one word for one thing across the app.
- Keep it short: a button is a verb, a title fits a 360 dp screen.
- Leave `DastLauncher` and placeholders such as `%1$s` as they are, and fill every plural form the language has.
- Store texts and release notes are in `fastlane/metadata/android/<locale>`.

The files keep this layout if the translations move to Weblate later, so translations sent now are not lost.

## License

By contributing you agree that your contribution is licensed under the [Apache License 2.0](LICENSE), and you confirm you have the right to submit it. AI-assisted contributions are welcome under the same terms: you are responsible for what you submit.
