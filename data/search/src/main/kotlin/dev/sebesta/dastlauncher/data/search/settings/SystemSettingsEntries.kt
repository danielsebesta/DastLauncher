package dev.sebesta.dastlauncher.data.search.settings

import android.content.Context
import android.content.Intent
import dev.sebesta.dastlauncher.data.search.R
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * The device settings screens that search offers (search spec rule 11): a fixed list shipped with the app, filtered to
 * the pages this device answers, so a page the device does not have is never a row that opens nothing.
 *
 * Nothing leaves the device and no permission is needed: every row only starts a `Settings.ACTION_*` intent.
 */
object SystemSettingsEntries {
    /**
     * The intent that opens the page the entry [id] stands for, or null when the id is not one of ours. The caller
     * starts it and handles a device that answers no longer, as the spec's platform notes ask.
     */
    fun intentFor(id: String): Intent? = SystemSettingPage.fromId(id)?.let { Intent(it.action) }
}

/**
 * The entries in this device's language, each with the other supported language's name and its own synonyms as
 * further texts, so the page is found in either language and by words the title does not contain (rule 11 and
 * acceptance 22).
 */
internal fun Context.systemSettingsEntries(): List<SearchEntry> {
    val alternate = alternateLanguage()
    val subtitle = getString(R.string.search_setting_subtitle)
    return SystemSettingPage.entries.mapNotNull { page ->
        if (!answers(page)) return@mapNotNull null
        val keywords = getString(page.keywordsRes)
        val fields = keywords.split(',')
            .asSequence()
            .map(String::trim)
            .filter(String::isNotEmpty)
            .map { SearchField(it, FieldRole.Other) }
            .toList() + SearchField(stringIn(alternate, page.titleRes), FieldRole.Shown)
        SearchEntry(
            source = SearchSource.Settings,
            id = page.id,
            title = getString(page.titleRes),
            subtitle = subtitle,
            fields = fields,
            usageKey = UsageKey(UsageKind.Setting, page.id),
        )
    }
}

/**
 * The settings entries as a flow that search collects on every query: each collection re-reads the app's locales
 * and reuses the built list within one language ([LocaleKeyed]), so after a per-app language switch the next search
 * already answers in the new language and a keystroke never reads the package manager again.
 */
internal fun Context.settingsEntriesFlow(): Flow<List<SearchEntry>> {
    val entries = LocaleKeyed(this) { context ->
        context.systemSettingsEntries() + listOf(context.launcherSettingsEntry())
    }
    return flow { emit(entries.get()) }
}

/**
 * Whether the device has the page. `resolveActivity` answers null for an action nobody handles; it is permission free
 * and needs no `<queries>` entry, and an OEM that throws instead is read as "no".
 */
private fun Context.answers(page: SystemSettingPage): Boolean =
    runCatching { packageManager.resolveActivity(Intent(page.action), 0) != null }.getOrDefault(false)
