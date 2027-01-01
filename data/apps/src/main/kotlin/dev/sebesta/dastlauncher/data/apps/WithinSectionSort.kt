package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import java.text.Collator
import java.util.Locale

fun sortWithinSection(
    entries: List<AppEntry>,
    scoreOf: (AppEntry) -> Double = { 0.0 },
    labelComparator: Collator = Collator.getInstance(Locale.getDefault()),
): List<AppEntry> {
    val alphabetical = Comparator<AppEntry> { a, b -> labelComparator.compare(a.label, b.label) }
        .thenBy { it.label }
        .thenBy { it.profileKind }
        .thenBy { it.id.profileSerial }
        .thenBy { it.id.packageName }
        .thenBy { it.id.activityName }
    return entries.sortedWith(compareByDescending<AppEntry> { scoreOf(it) }.then(alphabetical))
}
