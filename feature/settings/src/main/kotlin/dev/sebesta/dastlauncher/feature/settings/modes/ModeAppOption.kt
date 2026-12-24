package dev.sebesta.dastlauncher.feature.settings.modes

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.toModeEntryOrNull

internal data class ModeAppOption(val id: AppEntryId, val label: String, val entry: ModeEntry)

internal fun List<AppEntry>.modeAppOptions(): List<ModeAppOption> = filter { !it.isArchived }
    .mapNotNull { app -> app.toModeEntryOrNull()?.let { ModeAppOption(app.id, app.label, it) } }
    .distinctBy { it.entry }
