package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.AppSection

/**
 * The favourites entry, then one entry per section that exists, ending with "#" when there is one (home and rail
 * spec rule 18). The sections come from the app index with empty ones already left out.
 */
internal fun railEntries(sections: List<AppSection>): List<RailEntry> =
    listOf(RailEntry(key = "favourites", label = "", kind = RailEntryKind.Favourites)) +
        sections.map { section ->
            val kind = if (section.label == AppSection.OTHER) RailEntryKind.Symbols else RailEntryKind.Section
            RailEntry(key = section.label, label = section.label, kind = kind)
        }
