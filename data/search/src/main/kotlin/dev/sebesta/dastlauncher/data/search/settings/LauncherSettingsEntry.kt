package dev.sebesta.dastlauncher.data.search.settings

import android.content.Context
import dev.sebesta.dastlauncher.data.search.R
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind

object LauncherSettingsEntry {
    const val ID = "dastlauncher-settings"

    fun entry(title: String, alternateTitle: String): SearchEntry = SearchEntry(
        source = SearchSource.Settings,
        id = ID,
        title = title,
        fields = listOf(SearchField(alternateTitle, FieldRole.Shown)),
        usageKey = UsageKey(UsageKind.Setting, ID),
    )
}

internal fun Context.launcherSettingsEntry(): SearchEntry {
    val title = getString(R.string.search_launcher_settings_title)
    val alternate = stringIn(alternateLanguage(), R.string.search_launcher_settings_title)
    return LauncherSettingsEntry.entry(title, alternate)
}
