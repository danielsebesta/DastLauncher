# Specs

Functional specs for DastLauncher, one file per area. A spec says what the user sees and does and how we know it works. It contains no code. It names a platform API only where the API explains a limit or a choice.

Features that are planned and not built at all are in [docs/proposals](../proposals/).

A spec draws on official Android and Material 3 documentation and on tests with other launchers.

## Template

1. **Purpose**: one paragraph. What the user gets.
2. **Behavior**: numbered rules, grouped by situation. Each rule is one observable fact.
3. **States**: loading, empty, error, permission missing, and any state specific to the area; what each shows and how the user gets out of it.
4. **Settings**: every user-facing option with its default.
5. **Accessibility**: TalkBack, Switch Access, large text, reduced motion, RTL, keyboard.
6. **Platform notes**: public Android APIs and permissions the area needs, their API levels, and the constraints that follow. Confirm each against official documentation and say when you could not.
7. **Data**: what is stored, where (database, settings, memory only), and what is exported in a backup.
8. **Acceptance criteria**: numbered, each one checkable by a test or a scripted scenario.
9. **Out of scope** for 1.0.
10. **Open questions**, each with a recommended answer.

## Network

DastLauncher declares no `INTERNET` permission ([AGENTS.md](../../AGENTS.md) hard rule 2). Every spec follows it: web search only passes the typed text to the browser, with no in-app web results or suggestions; weather comes only from an installed weather app, and only if a data contract exists; there are no downloadable font or theme catalogs. A spec that seems to need the network says so as out of scope, not as a dependency.

## Vocabulary

Use these words the same way in every spec.

| Term | Meaning |
|---|---|
| Home | The launcher's single main surface, drawn over the wallpaper |
| Favorites | The user's chosen apps and folders, shown as rows on home |
| Column | The one scrolling surface under the glance header: favorites first, then the app list |
| Header zone | The part of home above the column's top line, where the glance header sits and does not scroll |
| App list | All launchable apps, sectioned by first letter; the part of the column after the favorites |
| Rail | The alphabet control on the screen edge that opens and scrubs the app list |
| Glance header | The area at the top of home: clock, date and one changing slot |
| App sheet | The bottom sheet opened by long-pressing an app: shortcuts and actions (rename, hide, uninstall and more) |
| Row popup | The popup that grows out of an app's row on a row swipe: its notifications, shortcuts and widget |
| Preview | The newest notification shown under an app's row |
| Profile | A personal, work or private user space, as Android defines it |
| Home role | Being the device's default home app |
| Thumb side | The screen edge nearest the user's thumb; right by default, mirrored by one setting |

## Conventions

- **Checks.** Screenshot tests cover light, dark, 200 % font scale, RTL and the left thumb side. A change to the interface is also checked on a phone with gesture navigation and with three-button navigation.
- **Post-1.0 layouts.** Wherever a spec describes expanded width (840 dp and up), a supporting pane, list-detail settings or hinge avoidance, that behavior is post-1.0. 1.0 adds only the two-column rows of Home ([home-and-rail.md](home-and-rail.md) rule 12a). The rules stay in the specs so the layouts can be added later; they are not 1.0 acceptance criteria.
- **Not built yet.** Behavior that a spec planned and the app does not have is listed in one line each under "Not built yet". The rule number stays reserved and points there.
- **Rule numbers are stable.** A new rule goes at the end of its section with the next free number, even when it belongs next to an older rule; say so in the rule.
