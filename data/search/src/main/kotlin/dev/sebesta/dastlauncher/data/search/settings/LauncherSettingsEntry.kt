package dev.sebesta.dastlauncher.data.search.settings

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.search.R
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind
import java.util.Locale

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
    val alternateLocale = if (resources.configuration.locales[0].language == CZECH_LANGUAGE) {
        Locale.ENGLISH
    } else {
        Locale.forLanguageTag(CZECH_LANGUAGE)
    }
    val alternate = stringIn(alternateLocale, R.string.search_launcher_settings_title)
    return LauncherSettingsEntry.entry(title, alternate)
}

// The configuration copy only reads the bundled other-language string; it never becomes the app locale.
// Primary distribution is the GitHub/F-Droid APK (docs/PLAN.md), not a locale-split Play bundle, so no
// Play Core language pack is involved.
@SuppressLint("AppBundleLocaleChanges")
private fun Context.stringIn(locale: Locale, @StringRes resource: Int): String {
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(locale)
    return createConfigurationContext(configuration).getString(resource)
}

private const val CZECH_LANGUAGE = "cs"
