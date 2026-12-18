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

    // Decided step by step: no key list per comparison, and the collation only runs on a tie.
    private fun compare(a: Candidate, b: Candidate): Int =
        (b.match.tier == MatchTier.Exact).compareTo(a.match.tier == MatchTier.Exact)
            .takeIf { it != 0 }
            ?: b.match.tier.isStrong.compareTo(a.match.tier.isStrong).takeIf { it != 0 }
            ?: compareByTypo(a, b).takeIf { it != 0 }
            ?: compareBySource(a, b).takeIf { it != 0 }
            ?: compareByName(a, b)

    /** Apps that stand on their own rank by use; the rest keep the order the index gave them. */
    private fun compareBySource(a: Candidate, b: Candidate): Int = if (a.entry.entry.source.ranksByUsage) {
        compareByUsage(a, b)
    } else {
        a.entry.entry.timeOrder.compareTo(b.entry.entry.timeOrder)
    }

    /**
     * A typo match is the last resort: no amount of use lifts a half-remembered name over a clean weak one, and
     * between two typo matches the one with fewer edits comes first.
     */
    private fun compareByTypo(a: Candidate, b: Candidate): Int {
        val typo = (a.match.tier == MatchTier.Typo).compareTo(b.match.tier == MatchTier.Typo)
        if (typo != 0) return typo
        return if (a.match.tier == MatchTier.Typo) a.match.distance.compareTo(b.match.distance) else 0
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
