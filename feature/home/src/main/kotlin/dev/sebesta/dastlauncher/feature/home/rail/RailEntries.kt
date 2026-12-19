package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.feature.home.HomeSection

/**
 * The favourites entry, then one entry per section that exists, "#" when there is one, and always the Settings gear
 * last (home and rail spec rule 18). The letter sections merge apps and listed shortcuts with empty ones already
 * left out;
 * Settings is assembled only in home and never enters the app index.
 */
internal fun railEntries(sections: List<HomeSection>): List<RailEntry> =
    listOf(RailEntry(key = "favourites", label = "", kind = RailEntryKind.Favourites)) +
        sections.map { section ->
            val kind = if (section.label == AppSection.OTHER) RailEntryKind.Symbols else RailEntryKind.Section
            RailEntry(key = section.label, label = section.label, kind = kind)
        } +
        RailEntry(key = SETTINGS_RAIL_KEY, label = "", kind = RailEntryKind.Settings)

/** Stable key for the synthetic Settings rail entry and its column section. */
internal const val SETTINGS_RAIL_KEY = "settings"
