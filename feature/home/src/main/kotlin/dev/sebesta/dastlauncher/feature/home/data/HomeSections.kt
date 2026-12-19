package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.data.apps.LabelSections
import dev.sebesta.dastlauncher.data.apps.WithinSectionSortMode
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.apps.sortWithinSection
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.feature.home.HomeListRow
import dev.sebesta.dastlauncher.feature.home.HomeSection
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.modes.withoutModeHidden

/**
 * The app list as home shows it. A search-only or never entry is out of the list and the rail, and a section that loses
 * every entry goes with it (app index rules 32, 33 and 36). Favourites and folders keep the app either way (rule 34).
 */
internal fun AppIndex.homeSections(
    modeHiddenExtra: List<ModeEntry> = emptyList(),
): List<AppSection> = sections.mapNotNull { section ->
    // User-hidden OR mode-hidden (additive, D5): a mode never unhides, and a
    // Private Space entry is never removed by a mode (fail-closed matching).
    val visible = section.entries
        .filter { it.hiddenLevel == HiddenLevel.Shown }
        .withoutModeHidden(modeHiddenExtra)
    if (visible.isEmpty()) null else section.copy(entries = visible)
}

/** An app-only section as a home section: every entry becomes an app row. */
internal fun AppSection.toHomeSection(): HomeSection = HomeSection(label, entries.map(HomeListRow::App))

/** App-only sections as home sections, in the same order. */
internal fun List<AppSection>.toHomeSections(): List<HomeSection> = map { it.toHomeSection() }

/**
 * The visible sections, with each letter's entries alone reordered by launch usage when [sortByUsage] is on
 * (parity L6); the section order never changes. Off, the index order passes through untouched.
 */
internal fun AppIndex.homeSections(sortByUsage: Boolean, scores: Map<AppKey, Double>): List<AppSection> {
    val visible = homeSections()
    return if (sortByUsage) visible.sortedWithinSectionsByUsage(scores) else visible
}

/**
 * Each section's entries alone reordered by launch usage, most-used first (parity L6), the section order unchanged.
 * An entry with no recorded score reads 0 and falls back to the sorter's alphabetical order.
 */
internal fun List<AppSection>.sortedWithinSectionsByUsage(scores: Map<AppKey, Double>): List<AppSection> {
    val scoreOf = { entry: AppEntry -> scores[entry.libraryKey()] ?: 0.0 }
    return map { section ->
        section.copy(entries = sortWithinSection(section.entries, WithinSectionSortMode.Usage, scoreOf = scoreOf))
    }
}

/**
 * The alphabetical list home draws and the rail reads: the visible app sections with every listed
 * shortcut merged in under its shown name, through the index's own collation ([LabelSections]).
 *
 * A shortcut files in the section its shown label gives it, creating that section when no app has it, so
 * a letter holding only a PWA appears in the list and on the rail. Inside a section, apps and shortcuts
 * sort together by shown label; identical labels keep the index's tie-breaks (personal before work, then
 * the label itself), an app before a shortcut of the same name and profile, then package and activity or
 * shortcut id, so the order is the same from run to run and a recomposition never reshuffles rows.
 *
 * With [sortByUsage] on, each section alone reorders by launch score as before; a shortcut has no launch
 * history and reads 0, so it sinks below scored apps in its letter and keeps its alphabetical place among
 * the unscored. Recording shortcut launches is not part of this change.
 *
 * Only listed shortcuts belong here. A shortcut pinned from an App sheet is a favourite or folder member
 * and stays out of the list (app-popup rule 28); the caller passes listed rows only.
 */
internal fun AppIndex.homeListSections(
    listedShortcuts: Collection<HomeShortcut>,
    labelSections: LabelSections,
    sortByUsage: Boolean = false,
    scores: Map<AppKey, Double> = emptyMap(),
    modeHiddenExtra: List<ModeEntry> = emptyList(),
): List<HomeSection> {
    val rowsBySection = LinkedHashMap<String, MutableList<HomeListRow>>()
    val shortcutOnlySections = LinkedHashMap<String, MutableList<HomeListRow>>()
    // Listed shortcuts are not mode entries and stay in place in v1 (D6),
    // even when their owning app is mode-hidden; only app rows leave.
    homeSections(modeHiddenExtra).forEach { section ->
        rowsBySection[section.label] = section.entries.mapTo(mutableListOf(), HomeListRow::App)
    }
    listedShortcuts.forEach { shortcut ->
        val section = labelSections.sectionOf(shortcut.label)
        val target = rowsBySection[section] ?: shortcutOnlySections.getOrPut(section) { mutableListOf() }
        target += HomeListRow.Shortcut(shortcut)
    }
    val alphabetical = rowOrder(labelSections)
    val order = if (sortByUsage) {
        compareByDescending<HomeListRow> { row -> scoreOf(row, scores) }.then(alphabetical)
    } else {
        alphabetical
    }
    val sections = rowsBySection.entries
        .map { (label, rows) ->
            val orderedRows = if (sortByUsage ||
                rows.any { it is HomeListRow.Shortcut }
            ) {
                rows.sortedWith(order)
            } else {
                rows
            }
            HomeSection(label, orderedRows)
        }
        .toMutableList()
    shortcutOnlySections.values
        .map { rows -> HomeSection(labelSections.sectionOf(rows.first().label), rows.sortedWith(order)) }
        .sortedWith { first, second -> labelSections.compare(first.rows.first().label, second.rows.first().label) }
        .forEach { shortcutSection ->
            val insertionIndex = sections.indexOfFirst { existing ->
                labelSections.compare(shortcutSection.rows.first().label, existing.rows.first().label) < 0
            }
            if (insertionIndex == -1) sections += shortcutSection else sections.add(insertionIndex, shortcutSection)
        }
    return sections
}

private fun scoreOf(row: HomeListRow, scores: Map<AppKey, Double>): Double = when (row) {
    is HomeListRow.App -> scores[row.entry.libraryKey()] ?: 0.0
    is HomeListRow.Shortcut -> 0.0
}

private fun rowOrder(labelSections: LabelSections): Comparator<HomeListRow> =
    Comparator<HomeListRow> { first, second -> labelSections.compare(first.label, second.label) }
        .thenBy { it.label }
        .thenBy { row ->
            when (row) {
                is HomeListRow.App -> row.entry.profileKind
                is HomeListRow.Shortcut -> row.shortcut.profileKind
            }
        }
        .thenBy { row -> if (row is HomeListRow.App) 0 else 1 }
        .thenBy { row ->
            when (row) {
                is HomeListRow.App -> row.entry.id.packageName
                is HomeListRow.Shortcut -> row.shortcut.key.packageName
            }
        }
        .thenBy { row ->
            when (row) {
                is HomeListRow.App -> row.entry.id.activityName
                is HomeListRow.Shortcut -> row.shortcut.key.shortcutId
            }
        }
