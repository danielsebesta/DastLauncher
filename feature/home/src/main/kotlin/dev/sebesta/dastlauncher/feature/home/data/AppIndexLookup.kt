package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind

internal fun AppIndex.entryOf(id: AppEntryId): AppEntry? =
    find(id) ?: privateSpace?.entries?.firstOrNull { it.id == id }

internal fun AppIndex.workProfile() = profiles.firstOrNull { it.kind == ProfileKind.Work }
