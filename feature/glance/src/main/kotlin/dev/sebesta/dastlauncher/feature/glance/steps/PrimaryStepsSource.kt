package dev.sebesta.dastlauncher.feature.glance.steps

import java.time.LocalDate

internal class PrimaryStepsSource(private val canOpen: (String) -> Boolean) {
    private var known: Known? = null

    suspend fun of(date: LocalDate, sources: Set<String>, countOf: suspend (String) -> Long?): String? {
        val openable = sources.filter(canOpen).sorted()
        if (openable.size <= 1) return openable.firstOrNull()
        known?.takeIf { it.date == date && it.openable == openable }?.let { return it.primary }
        val counts = openable.associateWith { countOf(it) }
        val primary = openable.maxBy { counts[it] ?: -1L }
        if (counts.values.none { it == null }) known = Known(date, openable, primary)
        return primary
    }

    private class Known(val date: LocalDate, val openable: List<String>, val primary: String)
}
