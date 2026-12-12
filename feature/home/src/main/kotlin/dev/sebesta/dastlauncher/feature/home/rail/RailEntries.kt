package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.AppSection

/** The home entry, then one entry per section (home and rail spec rule 18). */
internal fun railEntries(sections: List<AppSection>): List<RailEntry> =
    listOf(RailEntry(key = "home", label = "", kind = RailEntryKind.Home)) +
        sections.map { section ->
            val kind = if (section.label == AppSection.OTHER) RailEntryKind.Symbols else RailEntryKind.Section
            RailEntry(key = section.label, label = section.label, kind = kind)
        }
