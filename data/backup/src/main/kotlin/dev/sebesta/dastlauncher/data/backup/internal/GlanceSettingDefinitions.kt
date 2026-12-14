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
    TextDef(SettingKey.CLOCK_TAP_PACKAGE, ""),
    TextDef(SettingKey.CLOCK_TAP_ACTIVITY, ""),
    TextDef(SettingKey.DATE_TAP_PACKAGE, ""),
    TextDef(SettingKey.DATE_TAP_ACTIVITY, ""),
    FlagDef(SettingKey.GLANCE_SEARCH_BUTTON, true),
    FlagDef(SettingKey.ONBOARDING_FINISHED, false),
)
