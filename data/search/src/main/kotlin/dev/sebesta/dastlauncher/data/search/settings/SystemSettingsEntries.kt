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

object SystemSettingsEntries {
    fun intentFor(id: String): Intent? = SystemSettingPage.fromId(id)?.let { Intent(it.action) }
}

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

internal fun Context.settingsEntriesFlow(): Flow<List<SearchEntry>> {
    val entries = LocaleKeyed(this) { context ->
        context.systemSettingsEntries() + listOf(context.launcherSettingsEntry())
    }
    return flow { emit(entries.get()) }
}

private fun Context.answers(page: SystemSettingPage): Boolean =
    runCatching { packageManager.resolveActivity(Intent(page.action), 0) != null }.getOrDefault(false)
