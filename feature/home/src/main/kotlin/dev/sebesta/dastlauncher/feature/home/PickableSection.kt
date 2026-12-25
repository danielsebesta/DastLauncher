package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

internal data class PickableSection(val label: String, val apps: List<AppEntry>)

private val normalizer = TextNormalizer()

internal fun List<HomeSection>.appSections(): List<AppSection> = map { AppSection(it.label, it.entries) }

internal fun List<AppSection>.pickableApps(query: String): List<PickableSection> {
    val needle = normalizer.index(query.trim()).compact
    return mapNotNull { section ->
        val apps = section.entries
            .filter { it.canBePicked() && (needle.isEmpty() || needle in normalizer.index(it.label).compact) }
        PickableSection(section.label, apps).takeIf { apps.isNotEmpty() }
    }
}

private fun AppEntry.canBePicked(): Boolean = profileKind != ProfileKind.Private && !isSuspended && !isArchived
