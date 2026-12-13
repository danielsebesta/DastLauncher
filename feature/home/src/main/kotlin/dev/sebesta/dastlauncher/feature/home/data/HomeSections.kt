package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.apps.WithinSectionSortMode
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.apps.sortWithinSection
import dev.sebesta.dastlauncher.data.library.AppKey

/**
 * The app list as home shows it. A search-only or never entry is out of the list and the rail, and a section that loses
 * every entry goes with it (app index rules 32, 33 and 36). Favourites and folders keep the app either way (rule 34).
 */
internal fun AppIndex.homeSections(): List<AppSection> = sections.mapNotNull { section ->
    val visible = section.entries.filter { it.hiddenLevel == HiddenLevel.Shown }
    if (visible.isEmpty()) null else section.copy(entries = visible)
}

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
