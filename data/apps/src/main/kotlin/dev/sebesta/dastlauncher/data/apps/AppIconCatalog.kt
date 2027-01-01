package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.HiddenLevel

interface AppIconCatalog {
    fun readWarmupIds(limit: Int): List<AppEntryId>
}

internal class SnapshotAppIconCatalog(private val snapshotStore: AppCatalogSnapshotStore) : AppIconCatalog {
    override fun readWarmupIds(limit: Int): List<AppEntryId> {
        if (limit <= 0) return emptyList()
        val snapshot = snapshotStore.read() ?: return emptyList()
        val pausedProfiles = snapshot.profiles.filter { it.isPaused }.mapTo(mutableSetOf()) { it.serial }
        return snapshot.entries.asSequence()
            .filter { it.hiddenLevel == HiddenLevel.Shown.name }
            .filterNot { it.profileSerial in pausedProfiles }
            .take(limit)
            .map { AppEntryId(it.packageName, it.activityName, it.profileSerial) }
            .toList()
    }
}
