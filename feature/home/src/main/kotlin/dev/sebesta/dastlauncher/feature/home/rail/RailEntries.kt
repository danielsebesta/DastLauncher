package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.feature.home.data.AppSection
import dev.sebesta.dastlauncher.feature.home.data.SYMBOLS_SECTION

/** The home entry, then one entry per section (home and rail spec rule 18). */
internal fun railEntries(sections: List<AppSection>): List<RailEntry> =
    listOf(RailEntry(key = "home", label = "", kind = RailEntryKind.Home)) +
        sections.map { section ->
            val kind = if (section.key == SYMBOLS_SECTION) RailEntryKind.Symbols else RailEntryKind.Section
            RailEntry(key = section.key, label = section.key, kind = kind)
        }
