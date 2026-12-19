package dev.sebesta.dastlauncher.data.search.settings

import android.content.Context
import android.content.Intent
import android.provider.Settings
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import dev.sebesta.dastlauncher.data.search.shortcuts.ShortcutRecord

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

internal fun Context.settingPageShortcuts(normalizer: TextNormalizer): SettingPageShortcuts {
    val settingsPackage = runCatching {
        packageManager.resolveActivity(Intent(Settings.ACTION_SETTINGS), 0)?.activityInfo?.packageName
    }.getOrNull()
    return SettingPageShortcuts(settingsPackage, systemSettingsEntries(), normalizer)
}
