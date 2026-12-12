# Agent guide

Instructions for coding agents (and humans) working in this repository. `CLAUDE.md` is a symlink to this file.

## Project

DastLauncher is a list-first, one-handed Android launcher written in Kotlin and Jetpack Compose with Material 3 Expressive. Licence: Apache-2.0.

**Status: planning.** There is no Gradle project yet. It is created in milestone M0 of [docs/PLAN.md](docs/PLAN.md); this file gets the real build commands then.

Read before you start:

- [docs/PLAN.md](docs/PLAN.md): decisions, architecture, milestones. The decisions in section 2 are locked. Do not swap a framework or library on your own; raise it with the maintainer.
- [docs/CLEAN_ROOM.md](docs/CLEAN_ROOM.md): what you may and may not take from other launchers.
- `docs/specs/`: the functional spec for the area you are working on. Build what the spec says.

## Hard rules

1. **Clean room.** Never copy or translate code, assets, strings, colour palettes or identifiers from another launcher. Do not open GPL sources or decompiled apps while writing code. The only exception is permissively licensed code (Apache-2.0, MIT, BSD) recorded in `NOTICE`.
2. **No network.** The app does not declare the `INTERNET` permission. Do not add it or any library that needs it.
3. **No user data leaves memory unless the spec says so.** Notification content is never written to disk. Nothing about Private Space apps is persisted or exported.
4. **Check the docs, not your memory.** Material 3 1.5, Navigation 3 and Room 3 are recent. Look up the current official API before using it, and never invent a version number: versions live only in `gradle/libs.versions.toml`.
5. **Stable APIs first.** An experimental API needs an `@OptIn` in one place inside `core/designsystem` (or the owning data module), wrapped behind our own function.

## Code style

- Kotlin official style, 120 columns, trailing commas. Formatting is enforced by Spotless; do not argue with it.
- Small files and small functions. One public type per file, named after it.
- Names carry the meaning. Write a comment only to explain *why* something non-obvious is done; never to restate what the code does.
- No dead code, no commented-out code, no `TODO` without an issue number.
- UI: unidirectional data flow. A screen is `Screen(state, onEvent)`; the ViewModel exposes one `StateFlow<UiState>`. Hoist state; keep composables stateless where possible.
- Data modules expose an interface and `Flow`s. Implementations are `internal`.
- A use-case class exists only when two or more ViewModels share the logic.
- Every user-visible string is a string resource. Every component has a `@Preview`.

## Material 3 rules

- Colours, type, shapes and motion come from the theme in `core/designsystem`. No raw colour, `dp` radius or duration literals in feature code.
- Choose components by what they do, not how they look. Prefer a Material 3 component; build a custom one only when none fits, and give it role, state, name and a 48 dp target.
- Content that sits on the wallpaper uses the on-wallpaper roles, not `onSurface`.
- Expressive shape and spring motion are reserved for the moments listed in the plan (alphabet rail, launching an app, glance header, media controls). Settings stay calm.
- Every gesture has a non-gesture alternative. Honour reduced motion, 200 % font scale, dark theme and RTL.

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

## Definition of done

A change is done when the build, unit tests, screenshot tests, detekt, Spotless and Android Lint pass; the spec's acceptance criteria are met; user-visible changes were tried on an emulator; and the pull-request checklist is ticked honestly. If something was not checked, say so in the pull request.
