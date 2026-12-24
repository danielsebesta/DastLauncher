package dev.sebesta.dastlauncher.feature.widgets.picker

import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.core.ui.rail.RailEntryKind

internal class PickerRailSections(homeEntries: List<RailEntry>, letters: List<String>) {
    private val entryOfSection: List<Int>
    private val sectionOfEntry: List<Int>

    val entries: List<RailEntry>

    init {
        val shared = homeEntries.filter { it.kind != RailEntryKind.Settings }
        val positions = shared.withIndex().associate { (index, entry) -> entry.label to index }
        entryOfSection = letters.runningFold(0) { before, letter -> positions[letter] ?: before }.drop(1)
        sectionOfEntry = shared.indices.map { entry ->
            entryOfSection.indexOfFirst { it >= entry }.takeIf { it >= 0 } ?: letters.lastIndex.coerceAtLeast(0)
        }
        entries = shared.mapIndexed { index, entry -> entry.copy(muted = index > 0 && index !in entryOfSection) }
    }

    fun entryOf(section: Int): Int = entryOfSection.getOrElse(section) { 0 }

    fun sectionOf(entry: Int): Int = sectionOfEntry.getOrElse(entry) { 0 }

    fun sectionToward(entry: Int, from: Int): Int {
        val target = sectionOf(entry)
        val passedBack = entry < from && entryOf(target) >= from
        return if (passedBack) (target - 1).coerceAtLeast(0) else target
    }
}
