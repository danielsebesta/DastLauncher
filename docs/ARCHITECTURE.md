# Architecture

## Decisions

These choices are settled. Changing one needs the maintainer's agreement first.

| Area | Choice |
|---|---|
| Platform | Native Android in Kotlin. `HomeActivity` is the home screen only; `SettingsActivity` runs the setup guide and settings and is the app's launcher entry |
| UI | Jetpack Compose only. Views appear only as hosted app widgets |
| Design system | Compose Material 3 with Expressive components and motion, in `core/designsystem` |
| Dependency injection | Hilt |
| Storage | Room for relational data, DataStore with kotlinx.serialization for settings |
| Navigation | Navigation 3 inside `SettingsActivity`; home is one gesture-driven screen |
| Concurrency | Coroutines and Flow |
| Images | Coil 3 with a custom fetcher for app icons |
| Color | Platform dynamic color on API 31+, MaterialKolor for seed-based schemes |
| Android versions | minSdk 29; compileSdk and targetSdk from `gradle/libs.versions.toml` |
| Build | Gradle with a version catalog and convention plugins in `build-logic`, JDK 21 toolchain |
| Tests | JUnit 4, Turbine, Robolectric, Roborazzi screenshot tests, Compose UI tests, Macrobenchmark |
| Static analysis | detekt with the Compose rules, Spotless with ktlint, Android Lint |
| Network | None. The app declares no `INTERNET` permission |
| Package visibility | `LauncherApps` plus targeted `<queries>`; no `QUERY_ALL_PACKAGES` |
| Android backup | Cloud backup and device transfer are off; the user exports a file instead |
| Distribution | GitHub Releases and F-Droid first, Google Play second |

## Principles

- **Unidirectional data flow.** A screen is `Screen(state, onEvent)`; its ViewModel exposes one `StateFlow<UiState>`.
- **Data modules expose interfaces and `Flow`s.** Implementations are `internal` and bound with Hilt.
- **Nothing sensitive is persisted.** Notification content, the names, numbers and photos of contacts, and Private Space apps stay in memory and never reach disk, logs or backups. Search keeps Android's lookup key of a contact that the user opened, for ranking, and never exports it.
- **Every persistent store is resettable.** It registers a `ResettableStore` with `InstallResetRegistry`, so data restored from another install is discarded. `StoreRegistrationTest` enforces this.

## Modules

```
app/            HomeActivity and SettingsActivity, the Hilt graph and navigation between features
benchmark/      macrobenchmarks (cold start, list scroll, rail scrub) and the Baseline Profile generator
build-logic/    Gradle convention plugins
config/         detekt, Compose stability and Lint configuration
core/
  common/       coroutine dispatchers
  datastore/    install-ID guard and the reset registry for persistent stores
  designsystem/ theme, tokens, shapes, motion and shared components
  gestures/     gesture recognizer and binding logic
  model/        domain models shared across modules
  testing/      shared test rules and screenshot helpers
  ui/           shared UI pieces: app icon, home-role request, permission explainers
data/
  apps/         the in-memory app index across profiles, launching and shortcuts
  backup/       versioned backup document with optional password encryption
  homerole/     whether DastLauncher is the home app, and the request to become it
  icons/        icon loading, adaptive and monochrome icons, icon packs
  library/      Room store for favorites, folders, hidden apps and custom labels
  media/        media sessions, transport controls and music-app suggestions
  notifications/ the notification listener and in-memory notification state
  search/       ranking engine and providers: apps, settings, contacts, shortcuts, calculator, units, time zones
  settings/     the stored settings as flows
  shortcuts/    app shortcuts through the launcher API
  usage/        usage history for suggestions
  usagebreaker/ apps flagged to pause before they open
  widgets/      saved widget records, stacks, popup widgets and height limits
feature/
  apppopup/     app sheet, folder sheet and row popup
  glance/       clock and date header, glance menu, notification summary and digest
  home/         the home column, alphabet rail, Dast Button and touch arbiter
  mediacard/    the playback card on home
  search/       the search screen
  settings/     settings screens and the setup guide
  usagebreaker/ the pause screen before a flagged app opens
  widgets/      widget hosting, picker, placement, stacks and resizing
docs/
  proposals/    features that are planned but not built
  specs/        functional specs, one per area
```

Every directory under `core/`, `data/` and `feature/` with a `build.gradle.kts` is included automatically. A new module needs a reason: at least two modules use it, or it needs hard isolation.
