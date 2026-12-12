# Contributing

Thanks for helping. DastLauncher is at its first milestone: the build and an app shell exist, the launcher features do not. The most useful contributions right now are comments on [docs/PLAN.md](docs/PLAN.md) and the specs in `docs/specs/`.

## Before you write code

1. Read [AGENTS.md](AGENTS.md). It holds the code style, the Material 3 rules and the Git conventions, and it applies to humans too.
2. Read [docs/CLEAN_ROOM.md](docs/CLEAN_ROOM.md). Code, assets or strings from another launcher are never accepted, including GPL projects.
3. Find the spec for the area in `docs/specs/`. If there is none, open an issue and agree on the behaviour first.

## Setup

1. Install the Android SDK with platform 37.2, and JDK 17 or newer to run Gradle. Gradle downloads the JDK 21 toolchain that compiles the code.
2. Create `local.properties` in the repository root with the SDK path, for example `sdk.dir=/home/you/Android/Sdk`. On Windows, escape the colon and the backslashes: `sdk.dir=C\:\\Users\\you\\AppData\\Local\\Android\\Sdk`. The file is git-ignored.
3. Run `./gradlew check assembleDebug`. It builds the app and runs the unit tests, detekt, Spotless and Android Lint, as CI does on every pull request.

Other commands you will need:

- `./gradlew test`: unit tests only.
- `./gradlew spotlessApply`: formats the code; run it before you commit.
- `./gradlew detekt`: static analysis.
- `./gradlew :app:installDebug`: installs the debug build on a device or emulator.

[AGENTS.md](AGENTS.md#build-and-test) says what each command covers and how CI differs from a local run.

## Workflow

1. Branch from `main`: `feat/rail-wave`, `fix/search-accents`.
2. Commit with [Conventional Commits](https://www.conventionalcommits.org/): `feat(rail): select letter on touch-down`. Types and scopes are listed in `AGENTS.md`.
3. Keep a pull request to one logical change, and fill in the template honestly: say what you checked and what you did not.
4. Pull requests are squash-merged. The title becomes the commit message, so it must follow the convention.

## What a good change looks like

- It does what the spec says and nothing else.
- It has tests: unit tests for logic, a screenshot test for new UI.
- It works with TalkBack, 200 % font scale, dark theme and RTL.
- It adds no permission and no dependency without a reason in the pull request.

## Screenshot tests

Every design-system component has golden screenshots in light, dark, 200 % font scale and right to left, in `core/designsystem/src/test/screenshots`. A plain `./gradlew test` (and so `check`) compares against them and fails on a difference; the diff images are in `core/designsystem/build/outputs/roborazzi`.

- After an intended visual change, run `./gradlew :core:designsystem:recordRoborazziDebug`, look at the changed PNGs and commit them.
- The goldens are recorded on Windows and verified on Linux in CI. The two render identically, so the comparison has **no tolerance** (`changeThreshold = 0`, see `ScreenshotOptions.kt`). If a Robolectric, Roborazzi or font change ever makes CI disagree with your machine, re-record on the machine that differs least from CI, and only raise the threshold, with a note here, when the difference is anti-aliasing noise rather than a layout change.
- To see every component by hand, install the debug build and start `dev.sebesta.dastlauncher.core.designsystem.catalog.CatalogActivity` (`adb shell am start -n dev.sebesta.dastlauncher.debug/dev.sebesta.dastlauncher.core.designsystem.catalog.CatalogActivity`). It is not part of release builds.

## Licence

Contributions are accepted under the [Apache License 2.0](LICENSE), the same licence as the project.
