package dev.sebesta.dastlauncher.data.icons.coverage

import dev.sebesta.dastlauncher.core.model.AppEntryId

data class IconReplacementTarget(
    val id: AppEntryId,
    val label: String,
    val systemLabel: String = label,
)
