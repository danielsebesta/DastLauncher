package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.SettingKey

internal fun glanceSettingDefinitions(): List<SettingDef> = listOf(
    FlagDef(SettingKey.GLANCE_NEXT_EVENT, false),
    FlagDef(SettingKey.GLANCE_NEXT_ALARM, true),
    ChoiceDef(
        SettingKey.GLANCE_BATTERY,
        SettingKey.BATTERY_SMART,
        setOf(SettingKey.BATTERY_SMART, SettingKey.BATTERY_ALWAYS, SettingKey.BATTERY_OFF),
    ),
    ChoiceDef(
        SettingKey.GLANCE_CALENDARS,
        SettingKey.CALENDARS_FOLLOW_SYSTEM,
        setOf(SettingKey.CALENDARS_FOLLOW_SYSTEM),
    ),
    FlagDef(SettingKey.GLANCE_SHOW_TIMER, true),
    FlagDef(SettingKey.GLANCE_WEATHER, false),
    TextDef(SettingKey.GLANCE_WEATHER_PACKAGE, ""),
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

private fun clockStyleDefinition(): ChoiceDef = ChoiceDef(
    SettingKey.GLANCE_CLOCK_STYLE,
    SettingKey.CLOCK_STYLE_DEFAULT,
    setOf(
        SettingKey.CLOCK_STYLE_DEFAULT,
        SettingKey.CLOCK_STYLE_COMPACT,
        SettingKey.CLOCK_STYLE_BOLD_TWO_LINE,
        SettingKey.CLOCK_STYLE_TONAL_TWO_LINE,
        SettingKey.CLOCK_STYLE_WEIGHT_CONTRAST,
        SettingKey.CLOCK_STYLE_SPACED_THIN,
        SettingKey.CLOCK_STYLE_DOT_MATRIX,
        SettingKey.CLOCK_STYLE_SEGMENTS,
        SettingKey.CLOCK_STYLE_STRIPES,
        SettingKey.CLOCK_STYLE_RINGS,
        SettingKey.CLOCK_STYLE_DIVIDER,
    ),
)
