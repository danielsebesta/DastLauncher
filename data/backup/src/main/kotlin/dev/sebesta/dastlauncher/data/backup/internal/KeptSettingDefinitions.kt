package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.SettingKey

internal fun keptSettingDefinitions(): List<SettingDef> = listOf(
    FlagDef(SettingKey.RAIL_SHOWN, true, keepWhenMissing = true),
    FlagDef(SettingKey.RAIL_LETTERS_ON_HOME, true, keepWhenMissing = true),
    FlagDef(SettingKey.HOME_SUGGESTIONS, true, keepWhenMissing = true),
    FlagDef(SettingKey.HOME_SORT_BY_USAGE, false, keepWhenMissing = true),
    FlagDef(SettingKey.SEARCH_SOURCE_CONTACTS, true, keepWhenMissing = true),
    FlagDef(SettingKey.SEARCH_SOURCE_CALCULATOR, true, keepWhenMissing = true),
    FlagDef(SettingKey.SEARCH_EMPTY_FIELD_SUGGESTIONS, true, keepWhenMissing = true),
    NumberDef(
        SettingKey.CLOCK_DOTS_BRIGHTNESS_PERCENT,
        CLOCK_DOTS_BRIGHTNESS_DEFAULT,
        CLOCK_DOTS_BRIGHTNESS_MIN..CLOCK_DOTS_PERCENT_MAX,
        keepWhenMissing = true,
    ),
    NumberDef(
        SettingKey.CLOCK_DOTS_SIZE_PERCENT,
        CLOCK_DOTS_SIZE_DEFAULT,
        CLOCK_DOTS_SIZE_MIN..CLOCK_DOTS_SIZE_MAX,
        keepWhenMissing = true,
    ),
    FlagDef(SettingKey.CLOCK_DOTS_SECONDS, false, keepWhenMissing = true),
    FlagDef(SettingKey.CLOCK_DOTS_DATE, false, keepWhenMissing = true),
    FlagDef(SettingKey.GLANCE_BLUETOOTH, false, keepWhenMissing = true),
    ListDef(SettingKey.USAGE_BREAKER_APPS, keepWhenMissing = true),
    ChoiceDef(
        SettingKey.GLANCE_WEATHER_UNIT,
        SettingKey.WEATHER_UNIT_AUTO,
        setOf(SettingKey.WEATHER_UNIT_AUTO, SettingKey.WEATHER_UNIT_CELSIUS, SettingKey.WEATHER_UNIT_FAHRENHEIT),
        keepWhenMissing = true,
    ),
)

private const val CLOCK_DOTS_BRIGHTNESS_DEFAULT: Int = 100
private const val CLOCK_DOTS_BRIGHTNESS_MIN: Int = 30
private const val CLOCK_DOTS_PERCENT_MAX: Int = 100
private const val CLOCK_DOTS_SIZE_DEFAULT: Int = 75
private const val CLOCK_DOTS_SIZE_MIN: Int = 40
private const val CLOCK_DOTS_SIZE_MAX: Int = 95
