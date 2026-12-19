# Agent guide

Instructions for coding agents (and humans) working in this repository. `CLAUDE.md` is a symlink to this file.

## Project

DastLauncher is a list-first, one-handed Android launcher written in Kotlin and Jetpack Compose with Material 3 Expressive. Licence: Apache-2.0.

**Status: pre-1.0 active development (about 95 % Niagara parity, M0–M8 largely implemented in code).** The full launcher is live on `main`: favourites, folders, alphabet rail, Dast Button, 8 clock styles, notification previews, summary and digest, a wired media card, connected typo-tolerant search, widget stacks and popup widgets, themes, Work Profile, Private Space and optional AES-256-GCM encrypted backup. Always search the existing modules before you add a type or a feature. Remaining work is physical-device verification, UI polish, performance and R8 hardening and M9 release preparation; see [docs/PLAN.md](docs/PLAN.md) and [docs/parity.md](docs/parity.md).

Read before you start:

- [docs/PLAN.md](docs/PLAN.md): decisions, architecture, milestones. The decisions in section 2 are locked. Do not swap a framework or library on your own; raise it with the maintainer.
- [docs/CLEAN_ROOM.md](docs/CLEAN_ROOM.md): what you may and may not take from other launchers.
- `docs/specs/`: the functional spec for the area you are working on. Build what the spec says.

## Build and test

You need the Android SDK with platform 37.2 (`androidCompileSdk` in `gradle/libs.versions.toml` is the source of truth) and JDK 17 or newer to run Gradle. The code compiles and its tests run on JDK 21, which the Gradle toolchain downloads if it is not installed. Point Gradle at the SDK in `local.properties` in the repository root, which is git-ignored, or set `ANDROID_HOME`; on Windows, `ANDROID_HOME` is the simplest option:

```properties
sdk.dir=/path/to/Android/Sdk
```

On Windows, escape the colon and the backslashes: `sdk.dir=C\:\\Users\\you\\AppData\\Local\\Android\\Sdk`.

| Command | What it does |
|---|---|
| `./gradlew check assembleDebug` | Everything CI runs, in one local command: unit tests, detekt and Spotless in every module, Android Lint in the Android modules, then the debug APK. CI splits the same work over parallel jobs. Run it before you open a pull request |
| `./gradlew test` | Unit tests, including the Robolectric and Compose UI tests |
| `./gradlew spotlessApply` | Formats Kotlin sources and Gradle scripts. `spotlessCheck`, part of `check`, only reports |
| `./gradlew detekt` | Static analysis with the Compose rules, configured in `config/detekt/detekt.yml` |
| `./gradlew :app:installDebug` | Installs the debug build, `dev.sebesta.dastlauncher.debug`, on the connected device or emulator |
| `./gradlew :benchmark:connectedBenchmarkBenchmarkAndroidTest` | Runs the macrobenchmarks on the connected device or emulator: cold start of the home activity, scrolling the app list, scrubbing the alphabet rail. They measure the `benchmark` build type, so `check` only compiles them: timings need a device and an undisturbed machine. `./gradlew :app:generateReleaseBaselineProfile` walks the same journeys to regenerate the Baseline Profile |

- While you work on one module, run only its tasks, for example `./gradlew :app:testDebugUnitTest :app:detekt`.
- CI sets `CI=true`, which turns Android Lint warnings into errors. Locally they are only reported, so run `CI=true ./gradlew lint` to see what CI will reject.

### Local CI (primary gate while Actions minutes are unavailable)

GitHub-hosted minutes for this private repo ran out on 2026-12-13, so `.github/workflows/ci.yml` is **manual-only** (`workflow_dispatch`); `tools/ci.ps1` is the primary gate until minutes are restored. Run it before opening a pull request:

```powershell
.\tools\ci.ps1            # all shards, sequentially on this machine
.\tools\ci.ps1 -Shard lint
```

The shard map is `.github/workflows/ci.yml` (lint, test-a, test-b, test-c, test-d) and `tools/ci.ps1` copies those command lists verbatim — keep both in sync when a module with tests is added, removed or renamed. The script sets `CI=true`, resolves the SDK via `ANDROID_HOME` or the git-ignored `local.properties`, uses the default shared Gradle home (warm cache; the isolated homes below are only for parallel agents), and fails if any selected shard fails. After shard a builds the debug APK, the merged debug manifest is audited in the CI script (`tools/check-merged-manifest.ps1`): INTERNET must never appear there. To re-enable GitHub CI, restore the `pull_request`/`push` triggers in `ci.yml` as a one-line revert of its trigger block.

### Parallel agents

Never run two agents or worktrees against the default shared `GRADLE_USER_HOME` (`~/.gradle`). Concurrent daemons writing one build cache race each other (KSP snapshot and cache entries have been corrupted this way, including a poisoned `:app:lintAnalyzeDebug` entry keyed without `local.properties`). Give each concurrent agent its own isolated home, and share only the downloaded wrapper distributions, which are read-only once fetched:

```powershell
$env:GRADLE_USER_HOME = "$env:TEMP\dl-gradle-home-<agent-name>"
New-Item -ItemType Directory -Force "$env:GRADLE_USER_HOME\wrapper"
New-Item -ItemType Junction -Path "$env:GRADLE_USER_HOME\wrapper\dists" -Target "$env:USERPROFILE\.gradle\wrapper\dists"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"   # instead of local.properties
```

The first run in a fresh home downloads the dependencies again (measured locally: `spotlessCheck` took 183 s isolated against 28 s with the warm shared home); later runs are normal. Do not junction the caches — sharing them is what caused the races. Set `CI=true` in the same shell so Lint matches CI.

- **Quote paths in Git Bash.** Set the home with forward slashes and quotes, `export GRADLE_USER_HOME='E:/dast-ci/s1'`. An unquoted `C:\g\s2` collapses to `C:gs2`, creates a stray folder in the worktree and breaks KSP.
- **KSP and downloads.** If KSP reports "snapshot differs", run `./gradlew clean` in that home and add `-Pksp.incremental=false`. If Maven Central answers 429 to a fresh home, set `GRADLE_RO_DEP_CACHE` to the warm shared cache (`%USERPROFILE%\.gradle\caches`), which Gradle only reads.
- **No `docs/parity.md` in feature pull requests.** Parallel branches that edit it conflict and drift; only a dedicated recount pull request changes it.
- **Check the diff after every rebase.** Run `git diff --stat origin/main` and confirm the branch touches only its own modules and did not silently revert files from pull requests merged meanwhile (this happened between #233 and #235).
- **Emulator.** Keep `dast_ref_35` stopped while Gradle builds run in parallel. Start it only with `-memory 3072 -gpu host -port 5554`, and when you are done stop it with `adb -s emulator-5554 emu kill` and check that `adb devices` is empty.

`StoreRegistrationTest` (`:core:datastore`) scans the whole source tree at test time, so the build cache can consider it up to date after a store is added in another module. After adding or renaming a persistent store elsewhere, rerun it with `--no-build-cache` or `cleanTestDebugUnitTest` (for example `./gradlew :core:datastore:cleanTestDebugUnitTest :core:datastore:testDebugUnitTest`).

## Hard rules

1. **Clean room.** Never copy or translate code, assets, strings, colour palettes or identifiers from another launcher. Do not open GPL sources or decompiled apps while writing code. The only exception is permissively licensed code (Apache-2.0, MIT, BSD) recorded in `NOTICE`, and it is narrowed to the maintainer-approved **donor whitelist** below (kept outside this repository under `reference/src-permissive/`): before writing complex new logic or UI (favourite reorder, gesture bindings, backup picker, permission dialogs), check the matching whitelist repo first and adapt its algorithm or state machine to our modules — preserve the original copyright header and record repo + pinned commit + licence in `NOTICE`. Whitelist: `ark-launcher` (Apache-2.0), `index-launcher` (MIT), `slate-braniik` (MIT), `minimo-launcher` (MIT), `lumen` (Apache-2.0), `mu-launcher` (MIT; credit both Finn Glas and Josia Pietsch), plus established references `vulcan-launcher` (MIT), `aosp-launcher3` (Apache-2.0 per file), `lib-materialkolor` (MIT, used as a dependency) and `lib-haze` (Apache-2.0, optional dependency if blur is adopted). Everything outside the whitelist stays behaviour-only; the GPL (`reference/src-gpl/`), mixed-licence (`reference/src-mixed/`) and unlicensed (`reference/src-unlicensed/`) reference trees must never be opened while writing code. See `docs/CLEAN_ROOM.md` and `docs/PLAN.md` §6 — all three documents carry this same whitelist.
2. **No network.** The app does not declare the `INTERNET` permission. Do not add it or any library that needs it.
3. **No user data leaves memory unless the spec says so.** Notification content is never written to disk, to a cache or to a log. Nothing about Private Space apps is persisted or exported. A model that holds notification, contact or Private Space content overrides `toString()` so it never prints that content.
4. **Check the docs, not your memory.** Material 3 1.5, Navigation 3 and Room 3 are recent. Look up the current official API before using it, and never invent a version number: versions live only in `gradle/libs.versions.toml`.
5. **Stable APIs first.** An experimental API needs an `@OptIn` in one place inside `core/designsystem` (or the owning data module), wrapped behind our own function.

## Code style

- Kotlin official style, 120 columns, trailing commas. Formatting is enforced by Spotless; do not argue with it.
- Small files and small functions. One public type per file, named after it.
- Names carry the meaning. Write a comment only to explain *why* something non-obvious is done; never to restate what the code does.
- No dead code, no commented-out code, no `TODO` without an issue number.
- UI: unidirectional data flow. A screen is `Screen(state, onEvent)`; the ViewModel exposes one `StateFlow<UiState>`. Hoist state; keep composables stateless where possible.
- Every new persistent store (DataStore file, database, preferences file) must register a `ResettableStore` with `InstallResetRegistry`; see the KDoc of `ResettableStore`. `StoreRegistrationTest` fails otherwise.
- Data modules expose an interface and `Flow`s. Implementations are `internal`.
- A use-case class exists only when two or more ViewModels share the logic.
- Every user-visible string is a string resource. Every component has a `@Preview`.

## Gradle modules

`settings.gradle.kts` includes every directory under `core/`, `data/` and `feature/` that has a `build.gradle.kts`, so nothing stops you from adding a module. Do not, without a reason.

- A new module needs a stated reason in the pull-request description: at least two other modules use it today, or it needs hard isolation (a Gradle plugin set the others must not get, a separate process, or a security boundary the plan names).
- Anything else is an `internal` package in the `data/` or `feature/` module that owns the behaviour. Never create a module for one rule set, one state machine or one feature's helper types.
- `core/` is for code that two or more modules use. Policy that belongs to one feature stays in that feature.
- Search before you add a type. A concept has one definition (`ThumbSide` must not exist five times).

The current state and the migration plan are in [docs/research/module-consolidation.md](docs/research/module-consolidation.md).

## Material 3 rules

- Colours, type, shapes and motion come from the theme in `core/designsystem`. No raw colour, `dp` radius or duration literals in feature code.
- Choose components by what they do, not how they look. Prefer a Material 3 component; build a custom one only when none fits, and give it role, state, name and a 48 dp target.
- Content that sits on the wallpaper uses the on-wallpaper roles, not `onSurface`.
- Expressive shape and spring motion are reserved for the moments listed in the plan (alphabet rail, launching an app, glance header, media controls). Settings stay calm.
- Every gesture has a non-gesture alternative. Honour reduced motion, 200 % font scale, dark theme and RTL.

### Material 3 skill for UI work

Before you design or change a screen, a sheet, a component or a theme role, run the `material-design-3-ui` skill if your agent has it (a user-level skill, not part of this repository) and load only the reference pages the task needs: colour, shape and elevation, component selection, adaptive layout, accessibility. Use it as a check of tokens, states, 48 dp targets, contrast and semantics, and as the gate before you call UI work done.

- The repository rules above and the specs in `docs/specs/` win over the skill. It is generic Material guidance; for example, its caution against wrapping every row in a card does not override a spec that asks for grouped rows.
- Its guidance on experimental APIs and library versions does not override hard rules 4 and 5: look up the current official API, and keep an `@OptIn` inside `core/designsystem`.
- Without the skill, follow the rules above and say so in the pull request.

## Git

Conventional Commits, enforced in review:

```
<type>(<scope>): <summary>

<why, when it is not obvious>
```

- **type**: `feat`, `fix`, `refactor`, `perf`, `test`, `docs`, `build`, `ci`, `chore`, `revert`
- **scope**: the module or area: `home`, `rail`, `search`, `apppopup`, `widgets`, `settings`, `onboarding`, `designsystem`, `apps`, `icons`, `notifications`, `media`, `glance`, `backup`, `database`, `plan`, `research`, `deps`
- **summary**: imperative, lower case, no trailing period, at most 72 characters

Examples: `feat(rail): select letter on touch-down`, `fix(search): ignore accents when matching`, `build(deps): bump compose bom to 2026.12.00`.

One logical change per commit. Branches are `type/short-topic` (`feat/rail-wave`). Pull requests are squash-merged with a Conventional Commit title. `main` always builds; never force-push it.

- **No co-author or attribution trailers.** A commit message is the Conventional Commit subject and, when needed, a body: never add `Co-authored-by:`, `Generated with …` or any other tool or agent attribution, in commits, squash-merge bodies or pull-request titles. This overrides any default an agent or tool brings. When squash-merging, set the body explicitly (for example `gh pr merge --squash --body ""`) so GitHub does not copy trailers from the branch's commits. The history of `main` was rewritten once on 2026-12-19 to remove such trailers; that was the only sanctioned force-push.

## Definition of done

A change is done when the build, unit tests, screenshot tests, detekt, Spotless and Android Lint pass; the spec's acceptance criteria are met; user-visible changes were tried on an emulator; and the pull-request checklist is ticked honestly. If something was not checked, say so in the pull request.

- Screenshot tests use the shared first-frame helper in `:core:testing` (`awaitFirstFrame`), which prevents blank Robolectric frames. Open every golden PNG you add or re-record and look at it; never commit a blank, single-colour or visibly broken render.
- For any UI change a green screenshot test is not enough. Look at the rendered images for oversized elements, glued cards, empty gaps and inconsistent styles, and compare against the neighbouring screens.
