package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.match.FieldMatch
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.usage.ProfileKind
import dev.sebesta.dastlauncher.data.usage.UsageLevel
import dev.sebesta.dastlauncher.data.usage.UsageSnapshot

/**
 * The ranking of rows inside a block (section 2.5), a pure function of the matches, the usage levels and the
 * collation. The same input always gives the same order (I9).
 *
 * Usage only reorders: nothing here adds or removes a row (I1).
 */
internal class EntryRanker(private val collation: Comparator<String>) {
    private class Candidate(val entry: IndexedEntry, val match: FieldMatch, val level: Int) {
        val rankValue: Int get() = level - match.tier.rankStep
    }

    fun rank(matches: List<Pair<IndexedEntry, FieldMatch>>, usage: UsageSnapshot): List<EntryResult> {
        val candidates = matches.map { (entry, match) -> Candidate(entry, match, levelOf(entry, usage)) }
        return candidates.sortedWith(::compare).map { EntryResult(it.entry.entry, it.match, it.level) }
    }

    private fun levelOf(indexed: IndexedEntry, usage: UsageSnapshot): Int {
        val entry = indexed.entry
        val key = entry.usageKey
        return when {
            key == null || entry.profile == ProfileKind.Private -> 0
            else -> usage.level(key, floor = if (entry.boosted) UsageLevel.FAVOURITE_FLOOR else 0)
        }
    }

    private fun compare(a: Candidate, b: Candidate): Int {
        val exact = (b.match.tier == MatchTier.Exact).compareTo(a.match.tier == MatchTier.Exact)
        if (exact != 0) return exact
        val strong = b.match.tier.isStrong.compareTo(a.match.tier.isStrong)
        if (strong != 0) return strong
        if (a.entry.entry.source.ranksByUsage) {
            val byUsage = compareByUsage(a, b)
            if (byUsage != 0) return byUsage
        } else {
            val byTime = a.entry.entry.timeOrder.compareTo(b.entry.entry.timeOrder)
            if (byTime != 0) return byTime
        }
        return compareByName(a, b)
    }

    private fun compareByUsage(a: Candidate, b: Candidate): Int {
        val rank = b.rankValue.compareTo(a.rankValue)
        if (rank != 0) return rank
        val tier = a.match.tier.compareTo(b.match.tier)
        if (tier != 0) return tier
        val shown = (a.match.role != FieldRole.Shown).compareTo(b.match.role != FieldRole.Shown)
        if (shown != 0) return shown
        val availability = a.entry.entry.availability.compareTo(b.entry.entry.availability)
        if (availability != 0) return availability
        val word = a.match.word.compareTo(b.match.word)
        if (word != 0) return word
        return a.match.character.compareTo(b.match.character)
    }

    private fun compareByName(a: Candidate, b: Candidate): Int {
        val length = a.entry.compactTitleLength.compareTo(b.entry.compactTitleLength)
        if (length != 0) return length
        val collated = collation.compare(a.entry.entry.title, b.entry.entry.title)
        if (collated != 0) return collated
        val profile = a.entry.entry.profile.compareTo(b.entry.entry.profile)
        if (profile != 0) return profile
        return a.entry.entry.id.compareTo(b.entry.entry.id)
    }
}
