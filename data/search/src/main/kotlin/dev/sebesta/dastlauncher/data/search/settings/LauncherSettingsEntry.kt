package dev.sebesta.dastlauncher.data.search.settings

import android.content.Context
import dev.sebesta.dastlauncher.data.search.R
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind

/**
 * DastLauncher's own settings as a search entry: the one settings result that always answers, in the current UI
 * language and in the other supported language as well (search spec rules 9 and 11, settings spec rule 13). No
 * setting can turn this route off, so nothing here reads a preference.
 */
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

/**
 * The entry in this device's language, with the other supported language as a searchable text, the way device
 * settings are found by English and Czech synonyms (search spec section 2.2).
 */
internal fun Context.launcherSettingsEntry(): SearchEntry {
    val title = getString(R.string.search_launcher_settings_title)
    val alternate = stringIn(alternateLanguage(), R.string.search_launcher_settings_title)
    return LauncherSettingsEntry.entry(title, alternate)
}
