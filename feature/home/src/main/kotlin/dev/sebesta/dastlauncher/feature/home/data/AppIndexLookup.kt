package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind

/** The entry with this identity in any profile, including the private space while it is unlocked. */
internal fun AppIndex.entryOf(id: AppEntryId): AppEntry? =
    find(id) ?: privateSpace?.entries?.firstOrNull { it.id == id }

/** The first work profile; the "Work apps" row controls it. */
internal fun AppIndex.workProfile() = profiles.firstOrNull { it.kind == ProfileKind.Work }
