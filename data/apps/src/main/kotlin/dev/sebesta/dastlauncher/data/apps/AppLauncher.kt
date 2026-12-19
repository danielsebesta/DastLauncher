package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId

interface AppLauncher {
    fun launch(id: AppEntryId, sourceBounds: SourceBounds? = null): Boolean

    fun openAppInfo(id: AppEntryId, sourceBounds: SourceBounds? = null): Boolean

    fun uninstall(id: AppEntryId): Boolean
}
