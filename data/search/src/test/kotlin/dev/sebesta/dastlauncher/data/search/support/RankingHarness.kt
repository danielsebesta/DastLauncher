package dev.sebesta.dastlauncher.data.search.support

import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.HiddenLevel
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.rank.EntryMatcher
import dev.sebesta.dastlauncher.data.search.rank.EntryRanker
import dev.sebesta.dastlauncher.data.search.rank.IndexedEntry
import dev.sebesta.dastlauncher.data.usage.ProfileKind
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind
import dev.sebesta.dastlauncher.data.usage.UsageRecord
import dev.sebesta.dastlauncher.data.usage.UsageSnapshot
import java.text.Collator
import java.util.Locale

val czech: Locale = Locale.forLanguageTag("cs-CZ")

/** An app for ranking tests; [level] is the usage level it is given. */
class TestApp(
    val title: String,
    val level: Int = 0,
    val original: String? = null,
    val packageName: String? = null,
    val hidden: HiddenLevel = HiddenLevel.Everywhere,
    val availability: Availability = Availability.Available,
    val profile: ProfileKind = ProfileKind.Personal,
    val boosted: Boolean = false,
    val id: String = "$title/${profile.name}",
)

private val scoreForLevel = doubleArrayOf(0.0, 1.0, 3.0, 7.0, 15.0, 31.0)

fun TestApp.toEntry(source: SearchSource = SearchSource.Apps): SearchEntry {
    val fields = listOfNotNull(
        original?.let { SearchField(it, FieldRole.Other) },
        packageName?.let { SearchField(it, FieldRole.Package) },
    )
    return SearchEntry(
        source = source,
        id = id,
        title = title,
        fields = fields,
        usageKey = UsageKey(UsageKind.App, id, profile),
        profile = profile,
        hidden = hidden,
        availability = availability,
        boosted = boosted,
    )
}

fun usageOf(apps: List<TestApp>): UsageSnapshot = UsageSnapshot(
    apps.filter { it.level > 0 }.associate {
        UsageKey(UsageKind.App, it.id, it.profile) to UsageRecord(scoreForLevel[it.level], 0)
    },
)

/** Matches and ranks the way the app provider does, without the flows around it. */
fun rankApps(
    text: String,
    apps: List<TestApp>,
    locale: Locale = czech,
    normalizer: dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer = withTransliteration,
): List<EntryResult> = rankEntries(text, apps.map { it.toEntry() }, usageOf(apps), locale, normalizer)

fun rankEntries(
    text: String,
    entries: List<SearchEntry>,
    usage: UsageSnapshot,
    locale: Locale = czech,
    normalizer: dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer = withTransliteration,
): List<EntryResult> {
    val query = SearchQuery(text, normalizer)
    if (!query.isMatchable) return emptyList()
    val matches = entries.filter { it.hidden != HiddenLevel.Never }.map { IndexedEntry(it, normalizer) }
        .mapNotNull { indexed -> EntryMatcher.match(query.name, indexed)?.let { indexed to it } }
    return EntryRanker(Collator.getInstance(locale)::compare).rank(matches, usage)
}

fun List<EntryResult>.titles(): List<String> = map { it.entry.title }
