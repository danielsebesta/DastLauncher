# DastLauncher

A list-first Android launcher you can drive with one thumb, built with Jetpack Compose and Material 3 Expressive.

> **Status: early development, not ready for daily use.** The app has a one-column home with favourites (persisted), an alphabet rail, connected search (apps, contacts, shortcuts, calculator, unit converter), onboarding with a favourites picker, a glance clock/date header and notification indicators on app rows. Settings screens, widget hosting and the wired media card are still missing. Progress is tracked below; the plan is in [docs/PLAN.md](docs/PLAN.md). "DastLauncher" is a working name.

## The idea

- **One thumb.** Favourites sit in a list near your thumb, and an alphabet rail on the screen edge takes you to any app in one gesture. Left-handed? Mirror it.
- **Search everything.** One field finds apps, shortcuts, contacts, events and settings, does sums and unit conversions, and Enter opens the best match.
- **See without opening.** The newest notification shows under its app, media controls and your next event sit on the home screen.
- **Private by construction.** No internet permission, no account, no analytics. Notification content stays in memory.
- **Expressive, not noisy.** Material 3 Expressive shape and motion where they help, calm everywhere else.
- **For everyone.** Every gesture has a tap alternative; TalkBack, large text and RTL are part of the definition of done.

## Roadmap

How far we are from a real product, counting only work merged into `main`:

| Goal | Progress |
|---|---|
| **Daily-usable launcher** (M0–M3) | `████████░░` 77 % |
| **Release 1.0** (M0–M9) | `██████░░░░` 57 % |
| **Niagara parity (1.0)** | `█████░░░░░` 49 % |

| Milestone | What it delivers | Progress | Missing |
|---|---|---|---|
| M0 Foundation | Gradle project, CI, app shell that can be set as the home app | `██████████` 100 % | |
| M1 Research and specs | Functional specs for every area | `███████░░░` 70 % | spec critique, maintainer sign-off |
| M2 Design system | Theme, tokens, components, screenshot tests | `████████░░` 75 % | Material 3 audit: written up in [the M2 audit](docs/research/m2-material3-audit.md), its fixes are open |
| M3 Core launcher | Favourites, alphabet rail, app list, app actions, work profile | `██████░░░░` 64 % | complete app actions and the row popup, favourite reordering, settings activity, recorded performance budgets (the macrobenchmarks and Baseline Profile are merged, #50) |
| M4 Search | Search engine and providers, calculator, unit converter | `████████░░` 81 % | own-settings result, web-engine picker, persistent usage store; search options menu, hardware-keyboard entry |
| M5 Live content | Notifications, media controls, glance header | `██████░░░░` 63 % | notification cards in the row popup, wired media session and card, next calendar event and weather in the glance header |
| M6 Widgets | Widget hosting, placement, stacks | `███░░░░░░░` 25 % | widget host, picker and placement UI, widget in the app popup |
| M7 Customisation | Icon packs, themes, fonts, gestures, backup | `███░░░░░░░` 33 % | settings and customisation screens (theme editor, fonts, gesture bindings, backup file pickers) |
| M8 Platform polish | Private Space, predictive back, accessibility and performance passes | `█░░░░░░░░░` 13 % | finish Private Space, predictive back, accessibility pass, performance pass against the budgets |
| M9 Release 1.0 | Translations, F-Droid and store listing | `░░░░░░░░░░` 0 % | everything |

**Post-1.0** (deferred in [the plan](docs/PLAN.md#3-scope-of-10), so excluded from the percentages above): the device-settings, calendar and files search providers; the widget page; the settings search box with synonyms; and every layout beyond one column — the expanded-width supporting pane, list-detail settings and hinge avoidance.

Milestone percentages count the tasks in [the plan](docs/PLAN.md#9-milestones) that are inside the 1.0 scope — the post-1.0 items above are not in any denominator — at full credit when the behaviour is reachable in the app and half credit when only logic or unwired screens are merged (open pull requests never count); the two goals weight milestones by their 1.0 task count, and Niagara parity is (done + ½ × partial) / all 105 rows in [the parity checklist](docs/parity.md), re-checked against code on `main` (the [parity gaps](docs/research/parity-gaps.md) classifications, updated for the glance header #51, the onboarding favourites picker #62 and notification listening #64). Update the bars in the pull request that changes them.

## Tech stack

Kotlin · Jetpack Compose · Material 3 1.5 (Expressive) · Hilt · Room 3 · DataStore · Navigation 3 · Coroutines and Flow · Coil 3. Android 10 (API 29) and newer. Details and reasons are in [the plan](docs/PLAN.md#2-decisions).

## Repository layout

```
app/               the application: HomeActivity hosts home, onboarding (until the first run is done) and search, and wires the graph
benchmark/         macrobenchmarks (cold start, app list scroll, alphabet rail) and the Baseline Profile generator
build-logic/       Gradle convention plugins
config/            detekt and Android Lint configuration
core/
  backup/          versioned backup document codec
  common/          coroutine dispatchers
  contrast/        wallpaper contrast and scrim decisions
  database/        Room 3 smoke test only (no production schema here; the library tables live in data/library)
  datastore/       DataStore-backed install-ID guard (discards data restored from another install)
  designsystem/    Material 3 Expressive theme, tokens and shared components
  gestures/        home gesture recogniser and binding logic
  glance/          glance-header slot logic: calendar, alarm, battery and weather facts
  iconresolve/     icon-pack priority and per-app icon choice resolution
  inbox/           per-app notification models for the row popup
  media/           which media session the playback card shows
  model/           domain models: app entries, the app index, sections and profiles
  notices/         notification visibility classification and filtering rules
  onboarding/      onboarding flow logic and what works without the home role
  pins/            shortcut and widget pin-request decisions
  settings/        settings model: sections, gesture bindings and lock-out detection
  testing/         shared test rules
  thumbside/       left/right thumb-side mirroring
  ui/              shared UI: app icon, home-role request, notification-access explainer
  widgetlayout/    widget stack and height limits
  widgets/         saved widget records (provider and size) and recovery planning
data/
  apps/            the in-memory app index across profiles, launching, shortcuts
  homerole/        whether DastLauncher is the home app, and the request to become it
  icons/           Coil app-icon loading: fetcher, adaptive and monochrome icons
  library/         Room store for favourites, folders, hidden apps and custom labels
  notifications/   the notification listener service and its in-memory row state
  search/          ranking engine and providers: apps, contacts, shortcuts, calculator, unit converter
  usage/           how often and how recently items were opened (in-memory store)
feature/
  apppopup/        app and folder sheet screens (built, not yet wired into home)
  glance/          clock and date header shown on home
  home/            the one-column home: favourites, alphabet rail, app list
  mediacard/       playback card UI (built, not yet wired into home)
  search/          the search screen over home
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
