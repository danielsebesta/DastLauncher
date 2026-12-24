package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.core.ui.rail.RailEntryKind
import dev.sebesta.dastlauncher.feature.home.HomeSection

internal fun railEntries(sections: List<HomeSection>): List<RailEntry> =
    listOf(RailEntry(key = "favourites", label = "", kind = RailEntryKind.Favourites)) +
        sections.map { section ->
            val kind = if (section.label == AppSection.OTHER) RailEntryKind.Symbols else RailEntryKind.Section
            RailEntry(key = section.label, label = section.label, kind = kind)
        } +
        RailEntry(key = SETTINGS_RAIL_KEY, label = "", kind = RailEntryKind.Settings)

internal const val SETTINGS_RAIL_KEY = "settings"
