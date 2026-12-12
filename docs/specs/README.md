# Specs

Functional specs for DastLauncher, one file per area. A spec says what the user sees and does and how we know it works. It contains no code.

Sources a spec may draw on: [the plan](../PLAN.md), the notes in [research/](../research/), and official Android and Material 3 documentation. See [CLEAN_ROOM.md](../CLEAN_ROOM.md).

## Template

1. **Purpose**: one paragraph. What the user gets.
2. **Behaviour**: numbered rules, grouped by situation. Each rule is one observable fact.
3. **States**: loading, empty, error, permission missing, and any state specific to the area; what each shows and how the user gets out of it.
4. **Settings**: every user-facing option with its default.
5. **Accessibility**: TalkBack, Switch Access, large text, reduced motion, RTL, keyboard.
6. **Platform notes**: public Android APIs and permissions the area needs, their API levels, and the constraints that follow. Confirm each against official documentation and say when you could not.
7. **Data**: what is stored, where (database, settings, memory only), and what is exported in a backup.
8. **Acceptance criteria**: numbered, each one checkable by a test or a scripted scenario.
9. **Out of scope** for 1.0.
10. **Open questions** for the maintainer, each with a recommended answer.

## Vocabulary

Use these words the same way in every spec.

| Term | Meaning |
|---|---|
| Home | The launcher's single main surface, drawn over the wallpaper |
| Favourites | The user's chosen apps and folders, shown as rows on home |
| App list | All launchable apps, sectioned by first letter |
| Rail | The alphabet control on the screen edge that opens and scrubs the app list |
| Glance header | The area at the top of home: clock, date and one changing slot |
| App sheet | The sheet opened by long-pressing an app: shortcuts, notifications, actions |
| Preview | The newest notification shown under an app's row |
| Profile | A personal, work or private user space, as Android defines it |
| Home role | Being the device's default home app |
| Thumb side | The screen edge nearest the user's thumb; right by default, mirrored by one setting |
