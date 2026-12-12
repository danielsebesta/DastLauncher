# DastLauncher

A list-first Android launcher you can drive with one thumb, built with Jetpack Compose and Material 3 Expressive.

> **Status: early development, not usable as a daily launcher yet.** The home screen lists your apps with an alphabet rail; icons and search are built but not yet connected to it, favourites are not saved, and most features below are still missing. Progress is tracked in the roadmap below; the plan is in [docs/PLAN.md](docs/PLAN.md). "DastLauncher" is a working name.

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
| **Daily-usable launcher** (M0–M3) | `██████░░░░` 60 % |
| **Release 1.0** (M0–M9) | `███░░░░░░░` 30 % |

| Milestone | What it delivers | Progress | Missing |
|---|---|---|---|
| M0 Foundation | Gradle project, CI, app shell that can be set as the home app | `██████████` 100 % | |
| M1 Research and specs | Functional specs for every area | `███████░░░` 70 % | spec critique, maintainer sign-off |
| M2 Design system | Theme, tokens, components, screenshot tests | `████████░░` 75 % | Material 3 audit |
| M3 Core launcher | Favourites, alphabet rail, app list, app actions, work profile | `█████░░░░░` 50 % | app popup, saved favourites and folders, settings and onboarding, mirroring, benchmarks |
| M4 Search | Search engine and providers, calculator, unit converter | `█████░░░░░` 55 % | contacts, calendar, files, shortcuts and settings providers |
| M5 Live content | Notifications, media controls, glance header | `░░░░░░░░░░` 0 % | everything |
| M6 Widgets | Widget hosting, placement, stacks | `░░░░░░░░░░` 0 % | everything |
| M7 Customisation | Icon packs, themes, fonts, gestures, backup | `░░░░░░░░░░` 0 % | everything |
| M8 Platform polish | Private Space, large screens, accessibility and performance passes | `░░░░░░░░░░` 0 % | everything |
| M9 Release 1.0 | Translations, F-Droid and store listing | `░░░░░░░░░░` 0 % | everything |

A milestone's percentage is the share of its tasks in [the plan](docs/PLAN.md#9-milestones) that are merged; open pull requests do not count. The two goals weight milestones by estimated effort, so the large M3, M4, M6 and M7 count for more than M0. Update the bars in the pull request that changes them.

## Tech stack

Kotlin · Jetpack Compose · Material 3 1.5 (Expressive) · Hilt · Room 3 · DataStore · Navigation 3 · Coroutines and Flow · Coil 3. Android 10 (API 29) and newer. Details and reasons are in [the plan](docs/PLAN.md#2-decisions).

## Repository layout

```
app/               the application and its single activity: home shell and setup placeholder
build-logic/       Gradle convention plugins
config/            detekt and Android Lint configuration
core/
  common/          coroutine dispatchers
  database/        Room 3 database (no tables yet)
  designsystem/    Material 3 Expressive theme
  model/           domain models (none yet)
  testing/         shared test rules
data/
  homerole/        whether DastLauncher is the home app, and the request to become it
docs/
  PLAN.md          decisions, architecture, milestones
  CLEAN_ROOM.md    what we may take from other launchers
  research/        functional notes on the launchers we studied
  specs/           functional specs for DastLauncher (from M1)
gradle/            Gradle wrapper and the version catalog, libs.versions.toml
.github/           CI workflows and the pull-request template
AGENTS.md          conventions and build commands for coding agents and humans (CLAUDE.md links here)
CONTRIBUTING.md    setup and how to contribute
```

A module is created when a milestone first needs it; the `feature` modules arrive with M3. The full set is in [the plan](docs/PLAN.md#5-architecture).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for setup and build commands. Commits follow Conventional Commits, for example `feat(rail): select letter on touch-down`.

## Acknowledgements

DastLauncher learns from the ideas of Niagara Launcher, Kvaesitso, Pixel Launcher, Grace Launcher, Victoria Launcher, openLauncher, Cyclauncher, Olauncher and ARK Launcher. It contains no code or assets from the proprietary and GPL-licensed ones (see [docs/CLEAN_ROOM.md](docs/CLEAN_ROOM.md)) and is not affiliated with any of them.

## Licence

[Apache License 2.0](LICENSE)
