package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldMatch
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.match.NameMatcher
import dev.sebesta.dastlauncher.data.search.normalize.IndexedName

/** An item takes the best tier that any of its texts reaches (rule 19 and 2.4). */
internal object EntryMatcher {
    fun match(query: SearchQuery, entry: IndexedEntry): FieldMatch? {
        val glob = query.glob
        if (glob != null) {
            var best = NameMatcher.matchGlob(glob, entry.title, FieldRole.Shown, fieldIndex = 0)
            for ((index, field) in entry.fields.withIndex()) {
                val found = NameMatcher.matchGlob(glob, field.name, field.role, index + 1) ?: continue
                if (best == null || found.isBetterThan(best)) best = found
            }
            return best
        }
        return match(query.name, entry)
    }

    fun match(query: IndexedName, entry: IndexedEntry): FieldMatch? {
        val isApp = entry.entry.source == SearchSource.Apps
        var best = NameMatcher.match(query, entry.title, FieldRole.Shown, fieldIndex = 0, isApp = isApp)
        if (best?.tier == MatchTier.Exact) return best
        for ((index, field) in entry.fields.withIndex()) {
            val found = NameMatcher.match(query, field.name, field.role, index + 1, isApp) ?: continue
            if (best == null || found.isBetterThan(best)) best = found
        }
        return best
    }

    private fun FieldMatch.isBetterThan(other: FieldMatch): Boolean = when {
        tier != other.tier -> tier < other.tier
        distance != other.distance -> distance < other.distance
        role != other.role -> role < other.role
        word != other.word -> word < other.word
        else -> character < other.character
    }
}
