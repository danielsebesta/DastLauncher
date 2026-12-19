package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId

internal interface ActivityStarter {
    fun startMainActivity(id: AppEntryId, sourceBounds: SourceBounds?): Boolean

    fun startAppDetails(id: AppEntryId, sourceBounds: SourceBounds?): Boolean

    fun startUninstall(id: AppEntryId): Boolean
}
