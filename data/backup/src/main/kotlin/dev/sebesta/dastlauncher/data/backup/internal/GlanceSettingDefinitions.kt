package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.SettingKey

/** The glance header's switches and its tap targets, plus the onboarding flag that travels with them. */
internal fun glanceSettingDefinitions(): List<SettingDef> = listOf(
    FlagDef(SettingKey.GLANCE_NEXT_EVENT, false),
    FlagDef(SettingKey.GLANCE_NEXT_ALARM, true),
    ChoiceDef(
        SettingKey.GLANCE_BATTERY,
        SettingKey.BATTERY_SMART,
        setOf(SettingKey.BATTERY_SMART, SettingKey.BATTERY_ALWAYS, SettingKey.BATTERY_OFF),
    ),
    // Calendar id lists are device-specific, so the only stored value is the portable default.
    ChoiceDef(
        SettingKey.GLANCE_CALENDARS,
        SettingKey.CALENDARS_FOLLOW_SYSTEM,
        setOf(SettingKey.CALENDARS_FOLLOW_SYSTEM),
    ),
    FlagDef(SettingKey.GLANCE_SHOW_TIMER, true),
    FlagDef(SettingKey.GLANCE_WEATHER, false),
    TextDef(SettingKey.GLANCE_WEATHER_PACKAGE, ""),
    // The glance tap targets (glance spec section 4): the named actions travel as one choice each, an app
    // binding as the "open_app" choice plus its package/activity payload texts. A file without them reads as
    // the spec defaults, the clock's alarms and the calendar's today.
    ChoiceDef(
        SettingKey.CLOCK_TAP_ACTION,
        SettingKey.TAP_CLOCK_APP,
        setOf(
            SettingKey.NOTHING,
            SettingKey.TAP_CLOCK_APP,
            SettingKey.TAP_CALENDAR_APP,
            SettingKey.TAP_SEARCH,
            SettingKey.LOCK_SCREEN,
            SettingKey.OPEN_APP,
        ),
    ),
    ChoiceDef(
        SettingKey.DATE_TAP_ACTION,
        SettingKey.TAP_CALENDAR_APP,
        setOf(
            SettingKey.NOTHING,
            SettingKey.TAP_CLOCK_APP,
            SettingKey.TAP_CALENDAR_APP,
            SettingKey.TAP_SEARCH,
            SettingKey.LOCK_SCREEN,
            SettingKey.OPEN_APP,
        ),
    ),
    TextDef(SettingKey.CLOCK_TAP_PACKAGE, ""),
    TextDef(SettingKey.CLOCK_TAP_ACTIVITY, ""),
    TextDef(SettingKey.DATE_TAP_PACKAGE, ""),
    TextDef(SettingKey.DATE_TAP_ACTIVITY, ""),
    FlagDef(SettingKey.GLANCE_SEARCH_BUTTON, true),
    clockStyleDefinition(),
    FlagDef(SettingKey.ONBOARDING_FINISHED, false),
)

// The glance clock's typographic style (parity C6); a file without it reads as the default face. The ids are the
// styles' own stable ids, so a style added in a newer build is refused here and reads as the default.
private fun clockStyleDefinition(): ChoiceDef = ChoiceDef(
    SettingKey.GLANCE_CLOCK_STYLE,
    SettingKey.CLOCK_STYLE_DEFAULT,
    setOf(
        SettingKey.CLOCK_STYLE_DEFAULT,
        SettingKey.CLOCK_STYLE_BOLD_TWO_LINE,
        SettingKey.CLOCK_STYLE_OUTLINE_TWO_LINE,
        SettingKey.CLOCK_STYLE_TONAL_TWO_LINE,
        SettingKey.CLOCK_STYLE_WEIGHT_CONTRAST,
        SettingKey.CLOCK_STYLE_SPACED_THIN,
        SettingKey.CLOCK_STYLE_DIGIT_GRID,
        SettingKey.CLOCK_STYLE_VERTICAL_COLUMN,
        SettingKey.CLOCK_STYLE_SPELLED_OUT,
        SettingKey.CLOCK_STYLE_PILL,
        SettingKey.CLOCK_STYLE_SIDE_MINUTES,
        SettingKey.CLOCK_STYLE_DIVIDER,
    ),
)
