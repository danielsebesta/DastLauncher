# DastLauncher

A list-first Android launcher you can drive with one thumb, built with Jetpack Compose and Material 3 Expressive.

> **Status: planning.** No app code exists yet. The plan is in [docs/PLAN.md](docs/PLAN.md). "DastLauncher" is a working name.

## The idea

- **One thumb.** Favourites sit in a list near your thumb, and an alphabet rail on the screen edge takes you to any app in one gesture. Left-handed? Mirror it.
- **Search everything.** One field finds apps, shortcuts, contacts, events and settings, does sums and unit conversions, and Enter opens the best match.
- **See without opening.** The newest notification shows under its app, media controls and your next event sit on the home screen.
- **Private by construction.** No internet permission, no account, no analytics. Notification content stays in memory.
- **Expressive, not noisy.** Material 3 Expressive shape and motion where they help, calm everywhere else.
- **For everyone.** Every gesture has a tap alternative; TalkBack, large text and RTL are part of the definition of done.

## Roadmap

| Milestone | What it delivers | State |
|---|---|---|
| M0 Foundation | Gradle project, CI, app shell that can be set as the home app | not started |
| M1 Research and specs | Functional specs for every area | research notes done |
| M2 Design system | Theme, tokens, components, screenshot tests | not started |
| M3 Core launcher | Favourites, alphabet rail, app list, app actions, work profile | not started |
| M4 Search | Search engine and providers, calculator, unit converter | not started |
| M5 Live content | Notifications, media controls, glance header | not started |
| M6 Widgets | Widget hosting, placement, stacks | not started |
| M7 Customisation | Icon packs, themes, fonts, gestures, backup | not started |
| M8 Platform polish | Private Space, large screens, accessibility and performance passes | not started |
| M9 Release 1.0 | Translations, F-Droid and store listing | not started |

## Tech stack

Kotlin · Jetpack Compose · Material 3 1.5 (Expressive) · Hilt · Room 3 · DataStore · Navigation 3 · Coroutines and Flow · Coil 3. Android 10 (API 29) and newer. Details and reasons are in [the plan](docs/PLAN.md#2-decisions).

## Repository layout

```
docs/
  PLAN.md          decisions, architecture, milestones
  CLEAN_ROOM.md    what we may take from other launchers
  research/        functional notes on the launchers we studied
  specs/           functional specs for DastLauncher (from M1)
AGENTS.md          conventions for coding agents and humans (CLAUDE.md links here)
CONTRIBUTING.md    how to contribute
```

The Android modules (`app`, `core`, `data`, `feature`) arrive with milestone M0.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Commits follow Conventional Commits, for example `feat(rail): select letter on touch-down`.

## Acknowledgements

DastLauncher learns from the ideas of Niagara Launcher, Kvaesitso, Pixel Launcher, Grace Launcher, Victoria Launcher, openLauncher, Cyclauncher, Olauncher and ARK Launcher. It contains no code or assets from the proprietary and GPL-licensed ones (see [docs/CLEAN_ROOM.md](docs/CLEAN_ROOM.md)) and is not affiliated with any of them.

## Licence

[Apache License 2.0](LICENSE)
