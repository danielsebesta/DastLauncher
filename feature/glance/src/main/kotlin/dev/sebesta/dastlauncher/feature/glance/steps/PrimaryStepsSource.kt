package dev.sebesta.dastlauncher.feature.glance.steps

import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

internal class PrimaryStepsSource(private val canOpen: (String) -> Boolean) {
    private var known: Known? = null

    suspend fun of(now: LocalDateTime, sources: Set<String>, countOf: suspend (String) -> Long?): String? {
        val hour = now.truncatedTo(ChronoUnit.HOURS)
        val openable = sources.filter(canOpen).sorted()
        val previous = known?.takeIf { it.hour == hour && it.openable == openable }
        if (previous != null) return previous.primary
        known = null
        if (openable.size <= 1) return openable.firstOrNull()
        val counts = openable.associateWith { countOf(it) }
        val primary = openable.maxBy { counts[it] ?: -1L }
        if (counts.values.none { it == null }) known = Known(hour, openable, primary)
        return primary
    }

    private class Known(val hour: LocalDateTime, val openable: List<String>, val primary: String)
}
