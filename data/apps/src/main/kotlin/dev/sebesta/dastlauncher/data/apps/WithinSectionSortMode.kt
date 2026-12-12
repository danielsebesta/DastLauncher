package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import java.text.Collator
import java.util.Locale

/** How the apps inside one letter section are ordered (parity L6). */
enum class WithinSectionSortMode {
    Alphabetical,
    Usage,
}

/**
 * Orders [entries] (all from one section) by [mode] and returns a new list; the input is never mutated.
 *
 * [WithinSectionSortMode.Alphabetical] orders by label with [labelComparator]. [WithinSectionSortMode.Usage]
 * orders by [scoreOf] descending first (higher is used more; a private app has no recorded score and reads 0),
 * then by the same alphabetical order, so equal scores keep the familiar Czech collation order. Remaining ties
 * follow the app index order: personal before work, then profile, label, package and activity.
 *
 * Pass the platform collator for the first system language as [labelComparator] (for example the comparator built
 * from the index's own collation); the default collates in the default locale.
 */
fun sortWithinSection(
    entries: List<AppEntry>,
    mode: WithinSectionSortMode,
    scoreOf: (AppEntry) -> Double = { 0.0 },
    labelComparator: Collator = Collator.getInstance(Locale.getDefault()),
): List<AppEntry> {
    val alphabetical = Comparator<AppEntry> { a, b -> labelComparator.compare(a.label, b.label) }
        .thenBy { it.label }
        .thenBy { it.profileKind }
        .thenBy { it.id.profileSerial }
        .thenBy { it.id.packageName }
        .thenBy { it.id.activityName }
    val order = when (mode) {
        WithinSectionSortMode.Alphabetical -> alphabetical
        WithinSectionSortMode.Usage -> compareByDescending<AppEntry> { scoreOf(it) }.then(alphabetical)
    }
    return entries.sortedWith(order)
}
