package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.match.FieldMatch
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.usage.ProfileKind
import dev.sebesta.dastlauncher.data.usage.UsageSnapshot

internal object EntryRanker {
    private class Candidate(val indexed: IndexedEntry, val match: FieldMatch, val usage: Double) {
        val timeOrder: Long = indexed.entry.run { if (source.ranksByUsage) 0 else timeOrder }
    }

    private val order = Comparator<Candidate> { a, b -> compareMatches(a, b).ifEqual { compareHabits(a, b) } }

    fun rank(matches: List<Pair<IndexedEntry, FieldMatch>>, usage: UsageSnapshot): List<EntryResult> =
        matches.map { (entry, match) -> Candidate(entry, match, usageOf(entry, usage)) }
            .sortedWith(order)
            .map { EntryResult(it.indexed.entry, it.match, it.usage) }

    private fun usageOf(indexed: IndexedEntry, usage: UsageSnapshot): Double {
        val entry = indexed.entry
        if (entry.profile == ProfileKind.Private) return 0.0
        return entry.launchScore ?: entry.usageKey?.let(usage::score) ?: 0.0
    }

    private fun compareMatches(a: Candidate, b: Candidate): Int =
        a.match.tier.compareTo(b.match.tier)
            .ifEqual { a.match.distance.compareTo(b.match.distance) }
            .ifEqual { (a.match.role != FieldRole.Shown).compareTo(b.match.role != FieldRole.Shown) }

    private fun compareHabits(a: Candidate, b: Candidate): Int {
        val first = a.indexed.entry
        val second = b.indexed.entry
        return a.timeOrder.compareTo(b.timeOrder)
            .ifEqual { b.usage.compareTo(a.usage) }
            .ifEqual { second.isFavourite.compareTo(first.isFavourite) }
            .ifEqual { a.indexed.alphabetical.compareTo(b.indexed.alphabetical) }
            .ifEqual { first.availability.compareTo(second.availability) }
            .ifEqual { first.profile.compareTo(second.profile) }
            .ifEqual { first.id.compareTo(second.id) }
    }

    private inline fun Int.ifEqual(next: () -> Int): Int = if (this != 0) this else next()
}
