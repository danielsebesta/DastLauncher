package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId

interface AppShortcuts {
    suspend fun read(id: AppEntryId): List<AppShortcut>

    fun start(id: AppEntryId, shortcutId: String): Boolean
}
