# Contributing

Thanks for helping. DastLauncher is in the planning stage, so the most useful contributions right now are comments on [docs/PLAN.md](docs/PLAN.md) and the specs in `docs/specs/`.

## Before you write code

1. Read [AGENTS.md](AGENTS.md). It holds the code style, the Material 3 rules and the Git conventions, and it applies to humans too.
2. Read [docs/CLEAN_ROOM.md](docs/CLEAN_ROOM.md). Code, assets or strings from another launcher are never accepted, including GPL projects.
3. Find the spec for the area in `docs/specs/`. If there is none, open an issue and agree on the behaviour first.

## Setup

The Gradle project is created in milestone M0. From then on you need JDK 21 and the Android SDK (platform 37); the exact commands will be listed here and in `AGENTS.md`.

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

## Licence

Contributions are accepted under the [Apache License 2.0](LICENSE), the same licence as the project.
