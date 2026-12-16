# DastLauncher

A list-first Android launcher you can drive with one thumb, built with Jetpack Compose and Material 3 Expressive.

> **Status: active development (pre-1.0) — feature-complete for 1.0 scope, undergoing physical-device verification and release hardening.** The app has a one-column home with favourites (persisted) and folders, an alphabet rail, connected typo-tolerant search (apps, device settings, contacts, shortcuts, calculator, unit converter, time zones, slash commands), onboarding with a favourites picker and backup restore, a glance header with 8 clock styles, notification previews and a scheduled notification digest, wired media controls, the expressive app sheet and row popup, widget stacks and popup widgets, themes and presets, Private Space, and optional password-encrypted local backup. Progress is tracked below; the plan is in [docs/PLAN.md](docs/PLAN.md). "DastLauncher" is a working name.

## The idea

- **One thumb.** Favourites sit in a list near your thumb, and an alphabet rail on the screen edge takes you to any app in one gesture. Left-handed? Mirror it.
- **Search everything.** One field finds apps, shortcuts, contacts, events and settings, does sums and unit conversions, and Enter opens the best match.
- **See without opening.** The newest notification shows under its app, media controls and your next event sit on the home screen.
- **Private by construction.** No internet permission, no account, no analytics. Notification content stays in memory.
- **Expressive, not noisy.** Material 3 Expressive shape and motion where they help, calm everywhere else.
- **For everyone.** Every gesture has a tap alternative; TalkBack, large text and RTL are part of the definition of done.

## Key features

- **Home & alphabet rail.** One continuous column of favourites, folders, suggested apps and A–Z sections (with Czech sorting and transliteration), mirrored for left- or right-handed use.
- **Dast Button.** Corner thumb-side button with configurable tap and swipe-up actions and a long-press quick pick to switch both on the fly.
- **Glance header.** 8 typographic clock styles, configurable clock/date tap targets, next calendar event, alarm/timer and battery slots, plus a header menu.
- **Connected search.** Typo-tolerant ranking across apps, device settings screens, contacts, shortcuts, calculator, unit converter, offline time zones and `/`-prefixed slash commands.
- **Notifications & media.** In-memory notification badges and row previews, app/row popups with inline replies and actions, an on-demand notification summary and scheduled digest, and a wired media playback card with headphone music-app suggestions.
- **Widgets.** List-style widget picker with letter rail and search, inline home widgets, swipeable widget stacks, clock replacement, full-screen widgets, incoming widget pin requests, and widgets inside app and folder popups.
- **Themes & customisation.** Light, dark and pitch-black modes, wallpaper/preset/custom HCT accents, 6 ready-made theme presets with a sweep reveal animation, wallpaper dim, 12 icon shapes, icon packs with Material Symbols monochrome fallback, and bundled (Allo, Plus Jakarta Sans) or custom font files.
- **Profiles & privacy.** Work profile pause/badge, Private Space section and search/settings integration (hidden when locked, never exported), and optional AES-256-GCM password-encrypted local backup/restore (also available on the welcome screen).

## Screenshots

| Home (portrait) | App list | Search |
|---|---|---|
| ![Home screen with glance header, favourites and alphabet rail](docs/screenshots/home-portrait.png) | ![Full alphabetical app list on home](docs/screenshots/home-list.png) | ![Connected search over apps, device settings and tools](docs/screenshots/search.png) |

| Dast Button | App sheet | Themes |
|---|---|---|
| ![Dast Button with long-press quick pick](docs/screenshots/dast-button.png) | ![Expressive app sheet](docs/screenshots/app-sheet.png) | ![Theme presets in Settings](docs/screenshots/themes.png) |

## Roadmap

How far we are from a real product, counted on **2026-12-16** against `origin/main` (`9d7349fa`):

| Goal | Progress |
|---|---|
| **Daily-usable launcher** (M0–M3) | `█████████░` 91 % |
| **Release 1.0** (M0–M9) | `████████░░` 81 % |
| **Niagara parity (1.0)** | `█████████░` 95 % |

| Milestone | What it delivers | Progress | Missing |
|---|---|---|---|
| M0 Foundation | Gradle project, CI, app shell that can be set as the home app | `██████████` 100 % | |
| M1 Research and specs | Functional specs for every area | `████████░░` 80 % | maintainer sign-off on the specs (cross-spec critique landed in [spec-critique-2026-12.md](docs/research/spec-critique-2026-12.md), #275) |
| M2 Design system | Theme, tokens, components, screenshot tests | `█████████░` 88 % | close F-25 (partially open) and combined dark + 200 % / per-state goldens in [the M2 audit](docs/research/m2-material3-audit.md) (audit refreshed in #273) |
| M3 Core launcher | Favourites, alphabet rail, app list, app actions, work profile | `█████████░` 91 % | folder creation from the app list (parity P11); device-recorded budgets (benchmarks merged, #50) |
| M4 Search | Search engine and providers, calculator, unit converter | `█████████░` 94 % | (search benchmark for M4 exit not yet recorded) |
| M5 Live content | Notifications, media controls, glance header | `█████████░` 88 % | weather from an installed provider app (G4, no data contract yet); scheduled digest alarm proven in Robolectric (#274), not yet device-tested |
| M6 Widgets | Widget hosting, placement, stacks | `█████████░` 88 % | live widget host and incoming `CONFIRM_PIN_APPWIDGET` flow not yet device-tested (pin-widget handling landed in #280) |
| M7 Customisation | Icon packs, themes, fonts, gestures, backup | `████████░░` 83 % | live-preview theme editor (parity C3); live lock-out warning UI in Settings (`LockOut` logic and backup repair exist) |
| M8 Platform polish | Private Space, predictive back, accessibility and performance passes | `██████░░░░` 63 % | open P1–P2 assistive gaps ([input-and-assistive-audit.md](docs/research/input-and-assistive-audit.md); keyboard/gamepad/mouse landed in #302), live TalkBack/Switch Access pass and Gemini review; device performance and battery pass against budgets (off-main `HomeViewModel`, lazy row bounds #283 and #306 landed); Private Space not yet tested on Android 15+ hardware |
| M9 Release 1.0 | Translations, F-Droid and store listing | `██░░░░░░░░` 17 % | final name and application ID gate, remaining translation fixes and native review (14 locales registered #298, checker #279, partial editorial review #295/#299), `SECURITY.md` / privacy statement / fastlane images (`en-US`/`cs-CZ` metadata scaffolded #277), release signing and reproducible F-Droid build, Play path, publishing |

**Post-1.0** (deferred in [the plan](docs/PLAN.md#3-scope-of-10), so excluded from the percentages above): the calendar and files search providers; the widget page; and every layout beyond one column — the expanded-width supporting pane, list-detail settings and hinge avoidance.

Milestone percentages count the tasks in [the plan](docs/PLAN.md#9-milestones) that are inside the 1.0 scope — the post-1.0 items above are not in any denominator — at full credit when the behaviour is reachable in the app and half credit when only logic or unwired screens are merged (open pull requests never count); the two goals weight milestones by their 1.0 task count (28 tasks for M0–M3, 60 tasks for M0–M9), and Niagara parity is 96 / 101 non-network rows in [the parity checklist](docs/parity.md) (recounted in #261; 4 network rows are marked won't do). Keep this table aligned with [the progress summary](docs/PLAN.md#progress) when updating milestones.

## Tech stack

Kotlin · Jetpack Compose · Material 3 1.5 (Expressive) · Hilt · Room 3 · DataStore · Navigation 3 · Coroutines and Flow · Coil 3. Android 10 (API 29) and newer. Details and reasons are in [the plan](docs/PLAN.md#2-decisions).

## Repository layout

```
app/               the application: HomeActivity hosts home, onboarding (until the first run is done) and search, and wires the graph
benchmark/         macrobenchmarks (cold start, app list scroll, alphabet rail) and the Baseline Profile generator
build-logic/       Gradle convention plugins
config/            detekt and Android Lint configuration
core/
  common/          coroutine dispatchers
  datastore/       DataStore-backed install-ID guard (discards data restored from another install)
  designsystem/    Material 3 Expressive theme, tokens, shared components, wallpaper contrast and scrim decisions
  gestures/        home gesture recogniser and binding logic, including physical-edge/logical-swipe mapping
  model/           domain models: app entries, the app index, sections, profiles and thumb side
  testing/         shared test rules
  ui/              shared UI: app icon, home-role request, notification-access explainer
data/
  backup/          versioned backup document codec with optional password encryption
  apps/            the in-memory app index across profiles (including Private Space), launching, shortcuts
  homerole/        whether DastLauncher is the home app, and the request to become it
  icons/           Coil app-icon loading: fetcher, adaptive and monochrome icons, icon-pack priority and per-app icon choice
  library/         Room store for favourites, folders, hidden apps, custom labels and popup content choices
  media/           media playback sessions, transport controls, headphone music-app suggestions and playback-card content
  notifications/   the notification listener service, per-app notification models and visibility rules, and the in-memory row state
  search/          typo-tolerant ranking engine and providers: apps, device settings, contacts, shortcuts, calculator, unit converter, time zones, slash commands
  settings/        the stored settings as flows: appearance (theme, presets, accent, fonts, wallpaper dim), home choices (thumb side, labels, rail, Dast Button), setting ids and lock-out detection
  shortcuts/       installed apps' shortcuts (manifest, dynamic and pinned), read in memory through the platform launcher API
  usage/           DataStore-backed usage history (how often and how recently items were opened) and screen-time intents
  usagebreaker/    the apps flagged to pause before opening (flagged set and its gate, stored in DataStore)
  widgets/         saved widget records (provider and size), recovery planning, widget stack, popup widgets and height limits
feature/
  apppopup/        app sheet, folder sheet and row popup screens wired into home
  glance/          8-style clock and date header, glance/home menu, notification summary with scheduled digest, and pure slot-choice logic (calendar, alarm, battery, weather)
  home/            the one-column home: favourites, alphabet rail, app list, Dast Button with quick pick, Private Space section and home menu
  mediacard/       playback card and music-app suggestion UI wired into home
  search/          the search screen over home
  settings/        the 8-section settings screens and first-run onboarding: appearance, theme presets with reveal, home, search, notifications, gestures, privacy, backup (with password encryption), settings search and welcome/Ready/favourites picker
  usagebreaker/    the pause screen before a flagged app opens: countdown, open anyway and not now
  widgets/         widget hosting on home and popups: picker with rail and search, bind flow, placement store, swipeable stacks, clock replacement and fill screen
docs/
  PLAN.md          decisions, architecture, milestones
  CLEAN_ROOM.md    what we may take from other launchers
  parity.md        the Niagara parity checklist for 1.0
  research/        functional notes on the launchers we studied
  specs/           functional specs for DastLauncher
gradle/            Gradle wrapper and the version catalog, libs.versions.toml
.github/           CI workflows and the pull-request template
AGENTS.md          conventions and build commands for coding agents and humans (CLAUDE.md links here)
CONTRIBUTING.md    setup and how to contribute
```

Every module under `core/`, `data/` and `feature/` is included automatically when it gets a build script, so a module is created when a milestone first needs it, and only with a stated reason (see the Gradle modules rule in [AGENTS.md](AGENTS.md)). `core/` has grown past the plan; [the consolidation plan](docs/research/module-consolidation.md) shows how it comes back. The planned full set is in [the plan](docs/PLAN.md#5-architecture).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for setup and build commands. Commits follow Conventional Commits, for example `feat(rail): select letter on touch-down`.

## Acknowledgements

DastLauncher learns from the ideas of Niagara Launcher, Kvaesitso, Pixel Launcher, Grace Launcher, Victoria Launcher, openLauncher, Cyclauncher, Olauncher and ARK Launcher. It contains no code or assets from the proprietary and GPL-licensed ones (see [docs/CLEAN_ROOM.md](docs/CLEAN_ROOM.md)) and is not affiliated with any of them.

## Licence

[Apache License 2.0](LICENSE)
