package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.HiddenLevel

/**
 * The app list as home shows it. A search-only or never entry is out of the list and the rail, and a section that loses
 * every entry goes with it (app index rules 32, 33 and 36). Favourites and folders keep the app either way (rule 34).
 */
internal fun AppIndex.homeSections(): List<AppSection> = sections.mapNotNull { section ->
    val visible = section.entries.filter { it.hiddenLevel == HiddenLevel.Shown }
    if (visible.isEmpty()) null else section.copy(entries = visible)
}
