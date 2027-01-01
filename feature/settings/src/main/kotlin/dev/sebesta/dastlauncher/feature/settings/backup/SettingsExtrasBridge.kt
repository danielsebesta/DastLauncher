package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.backup.AppListEntry
import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.search.preferences.SearchOptionPreferences
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerRepository
import dev.sebesta.dastlauncher.feature.glance.DotMatrixClockOptions
import dev.sebesta.dastlauncher.feature.glance.MutableGlancePreferences
import dev.sebesta.dastlauncher.feature.glance.bluetooth.MutableBluetoothGlancePreferences
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherPreferences
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherUnit
import kotlinx.coroutines.flow.first
import javax.inject.Inject

internal class SettingsExtrasBridge @Inject constructor(
    private val settings: SettingsRepository,
    private val searchOptions: SearchOptionPreferences,
    private val glance: MutableGlancePreferences,
    private val bluetooth: MutableBluetoothGlancePreferences,
    private val usageBreaker: UsageBreakerRepository,
    private val appIndex: AppIndexRepository,
    private val weather: WeatherPreferences,
) {
    suspend fun awaitLoaded() {
        searchOptions.awaitLoaded()
        glance.awaitLoaded()
        bluetooth.awaitLoaded()
        usageBreaker.awaitLoaded()
        weather.awaitLoaded()
    }

    suspend fun addTo(base: BackupSettings): BackupSettings {
        appIndex.loadedProfiles()
        val home = settings.home.first()
        val dots = glance.dotMatrix
        return base.copy(
            flags = base.flags + mapOf(
                SettingKey.RAIL_SHOWN to home.showRail,
                SettingKey.RAIL_LETTERS_ON_HOME to home.showRailLettersOnHome,
                SettingKey.HOME_SUGGESTIONS to home.showSuggestions,
                SettingKey.HOME_SORT_BY_USAGE to home.sortWithinSectionByUsage,
                SettingKey.SEARCH_SOURCE_CONTACTS to searchOptions.contacts.value,
                SettingKey.SEARCH_SOURCE_CALCULATOR to searchOptions.calculator.value,
                SettingKey.SEARCH_EMPTY_FIELD_SUGGESTIONS to searchOptions.emptyFieldSuggestions.value,
                SettingKey.CLOCK_DOTS_SECONDS to dots.showSeconds,
                SettingKey.CLOCK_DOTS_DATE to dots.showDate,
                SettingKey.GLANCE_BLUETOOTH to bluetooth.enabled,
            ),
            numbers = base.numbers + mapOf(
                SettingKey.CLOCK_DOTS_BRIGHTNESS_PERCENT to dots.brightnessPercent,
                SettingKey.CLOCK_DOTS_SIZE_PERCENT to dots.dotSizePercent,
            ),
            lists = base.lists + (SettingKey.USAGE_BREAKER_APPS to flaggedEntries()),
            texts = base.texts + (SettingKey.GLANCE_WEATHER_PACKAGE to weather.state.providerPackage.orEmpty()),
            choices = base.choices + (SettingKey.GLANCE_WEATHER_UNIT to unitWire(weather.state.unit)),
        )
    }

    suspend fun apply(backup: BackupSettings) {
        applyHome(backup)
        backup.flags[SettingKey.SEARCH_SOURCE_CONTACTS]?.let { searchOptions.setContacts(it) }
        backup.flags[SettingKey.SEARCH_SOURCE_CALCULATOR]?.let { searchOptions.setCalculator(it) }
        backup.flags[SettingKey.SEARCH_EMPTY_FIELD_SUGGESTIONS]?.let { searchOptions.setEmptyFieldSuggestions(it) }
        backup.flags[SettingKey.GLANCE_BLUETOOTH]?.let { bluetooth.setEnabled(it) }
        applyDots(backup)
        applyWeather(backup)
        backup.lists[SettingKey.USAGE_BREAKER_APPS]?.let { entries ->
            usageBreaker.replaceFlagged(flaggedIds(entries) + flaggedOutsideTheFormat())
        }
    }

    private suspend fun applyWeather(backup: BackupSettings) {
        val unit = backup.choices[SettingKey.GLANCE_WEATHER_UNIT]
        backup.flags[SettingKey.GLANCE_WEATHER]?.takeIf { it || unit != null }?.let {
            glance.setWeather(it)
            weather.setEnabled(it)
        }
        backup.texts[SettingKey.GLANCE_WEATHER_PACKAGE]?.takeIf { it.isNotBlank() || unit != null }?.let {
            weather.setProviderPackage(it.ifBlank { null })
        }
        WeatherUnit.entries.firstOrNull { unitWire(it) == unit }?.let { weather.setUnit(it) }
    }

    private fun unitWire(unit: WeatherUnit): String = when (unit) {
        WeatherUnit.Auto -> SettingKey.WEATHER_UNIT_AUTO
        WeatherUnit.Celsius -> SettingKey.WEATHER_UNIT_CELSIUS
        WeatherUnit.Fahrenheit -> SettingKey.WEATHER_UNIT_FAHRENHEIT
    }

    private suspend fun applyHome(backup: BackupSettings) {
        val home = settings.home.first()
        backup.flags[SettingKey.RAIL_SHOWN]?.let { settings.setShowRail(it) }
        backup.flags[SettingKey.RAIL_LETTERS_ON_HOME]?.let { settings.setShowRailLettersOnHome(it) }
        val suggestions = backup.flags[SettingKey.HOME_SUGGESTIONS]
        val sorted = backup.flags[SettingKey.HOME_SORT_BY_USAGE]
        if (suggestions != null || sorted != null) {
            settings.setUsageBasedHomeOrder(
                showSuggestions = suggestions ?: home.showSuggestions,
                sortWithinSectionByUsage = sorted ?: home.sortWithinSectionByUsage,
            )
        }
    }

    private suspend fun applyDots(backup: BackupSettings) {
        val keys = listOf(
            SettingKey.CLOCK_DOTS_BRIGHTNESS_PERCENT,
            SettingKey.CLOCK_DOTS_SIZE_PERCENT,
            SettingKey.CLOCK_DOTS_SECONDS,
            SettingKey.CLOCK_DOTS_DATE,
        )
        if (keys.none { it in backup.numbers || it in backup.flags }) return
        val current = glance.dotMatrix
        glance.setDotMatrixOptions(
            DotMatrixClockOptions(
                brightnessPercent =
                backup.numbers[SettingKey.CLOCK_DOTS_BRIGHTNESS_PERCENT] ?: current.brightnessPercent,
                dotSizePercent = backup.numbers[SettingKey.CLOCK_DOTS_SIZE_PERCENT] ?: current.dotSizePercent,
                showSeconds = backup.flags[SettingKey.CLOCK_DOTS_SECONDS] ?: current.showSeconds,
                showDate = backup.flags[SettingKey.CLOCK_DOTS_DATE] ?: current.showDate,
            ).normalized(),
        )
    }

    private fun flaggedEntries(): List<String> {
        val profiles = appIndex.index.value.profiles
        return usageBreaker.flaggedApps.value.mapNotNull { id ->
            val kind = kindOfSerial(id.profileSerial, profiles) ?: return@mapNotNull null
            AppListEntry.write(AppReference(id.packageName, id.activityName, kind))
        }.sorted()
    }

    private fun flaggedOutsideTheFormat(): Set<AppEntryId> {
        val profiles = appIndex.index.value.profiles
        return usageBreaker.flaggedApps.value.filterTo(HashSet()) { kindOfSerial(it.profileSerial, profiles) == null }
    }

    private fun flaggedIds(entries: List<String>): Set<AppEntryId> {
        val profiles = appIndex.index.value.profiles
        return entries.mapNotNull(AppListEntry::read).mapNotNull { app ->
            val serial = serialOfKind(app.profileKind, profiles) ?: return@mapNotNull null
            AppEntryId(app.packageName, app.activityName, serial)
        }.toSet()
    }
}
