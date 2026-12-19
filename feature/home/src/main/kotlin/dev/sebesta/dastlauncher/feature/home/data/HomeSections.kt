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

internal fun AppIndex.homeSections(
    modeHiddenExtra: List<ModeEntry> = emptyList(),
): List<AppSection> = sections.mapNotNull { section ->
    val visible = section.entries
        .filter { it.hiddenLevel == HiddenLevel.Shown }
        .withoutModeHidden(modeHiddenExtra)
    if (visible.isEmpty()) null else section.copy(entries = visible)
}

internal fun AppSection.toHomeSection(): HomeSection = HomeSection(label, entries.map(HomeListRow::App))

internal fun List<AppSection>.toHomeSections(): List<HomeSection> = map { it.toHomeSection() }

internal fun AppIndex.homeSections(sortByUsage: Boolean, scores: Map<AppKey, Double>): List<AppSection> {
    val visible = homeSections()
    return if (sortByUsage) visible.sortedWithinSectionsByUsage(scores) else visible
}

internal fun List<AppSection>.sortedWithinSectionsByUsage(scores: Map<AppKey, Double>): List<AppSection> {
    val scoreOf = { entry: AppEntry -> scores[entry.libraryKey()] ?: 0.0 }
    return map { section ->
        section.copy(entries = sortWithinSection(section.entries, WithinSectionSortMode.Usage, scoreOf = scoreOf))
    }
}

internal fun AppIndex.homeListSections(
    listedShortcuts: Collection<HomeShortcut>,
    labelSections: LabelSections,
    sortByUsage: Boolean = false,
    scores: Map<AppKey, Double> = emptyMap(),
    modeHiddenExtra: List<ModeEntry> = emptyList(),
): List<HomeSection> {
    val rowsBySection = LinkedHashMap<String, MutableList<HomeListRow>>()
    val shortcutOnlySections = LinkedHashMap<String, MutableList<HomeListRow>>()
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
