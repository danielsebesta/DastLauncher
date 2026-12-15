package dev.sebesta.dastlauncher.data.search.settings

import android.content.Context
import android.content.Intent
import android.provider.Settings
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import dev.sebesta.dastlauncher.data.search.shortcuts.ShortcutRecord

/**
 * The shortcuts of the system Settings app that open a page search already offers as a device-settings row, such as
 * its "Wi-Fi" shortcut next to the "Wi-Fi" page: search shows the page once, as the settings row, and leaves the
 * shortcut out (search spec rule 11).
 *
 * A launcher is not given a shortcut's intent, so the two are matched by the app that owns the shortcut and by its
 * label, compared as search compares text: without case, accents or separators, in either supported language.
 *
 * @param settingsPackage the app that answers [Settings.ACTION_SETTINGS], or null when none does
 * @param pages the device-settings entries this device offers; a page it does not offer never hides a shortcut
 */
internal class SettingPageShortcuts(
    private val settingsPackage: String?,
    pages: List<SearchEntry>,
    private val normalizer: TextNormalizer,
) {
    private val titles: Set<String> = pages
        .flatMap { page -> listOf(page.title) + page.fields.filter { it.role == FieldRole.Shown }.map { it.text } }
        .map(::compact)
        .filter(String::isNotEmpty)
        .toSet()

    fun covers(packageName: String, shortcut: ShortcutRecord): Boolean =
        packageName == settingsPackage &&
            listOfNotNull(shortcut.shortLabel, shortcut.longLabel).any { compact(it) in titles }

    private fun compact(text: String): String = normalizer.index(text).compact

    companion object {
        val None = SettingPageShortcuts(settingsPackage = null, pages = emptyList(), normalizer = TextNormalizer())
    }
}

/** The pages [systemSettingsEntries] offers on this device, with the app that shows them. */
internal fun Context.settingPageShortcuts(normalizer: TextNormalizer): SettingPageShortcuts {
    val settingsPackage = runCatching {
        packageManager.resolveActivity(Intent(Settings.ACTION_SETTINGS), 0)?.activityInfo?.packageName
    }.getOrNull()
    return SettingPageShortcuts(settingsPackage, systemSettingsEntries(), normalizer)
}
