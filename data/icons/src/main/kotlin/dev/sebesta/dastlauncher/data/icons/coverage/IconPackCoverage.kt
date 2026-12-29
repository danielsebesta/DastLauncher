package dev.sebesta.dastlauncher.data.icons.coverage

import dev.sebesta.dastlauncher.core.model.AppEntryId

data class IconPackCoverage(
    val hasUsablePack: Boolean,
    val uncovered: Set<AppEntryId>,
)
