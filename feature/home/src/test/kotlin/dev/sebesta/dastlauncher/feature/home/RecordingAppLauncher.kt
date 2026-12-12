package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.SourceBounds

/** Records every call a screen makes to the launcher. */
internal class RecordingAppLauncher : AppLauncher {
    var canLaunch = true
    var canUninstall = true
    val launched = mutableListOf<Pair<AppEntryId, SourceBounds?>>()
    val infoOpened = mutableListOf<AppEntryId>()
    val uninstalled = mutableListOf<AppEntryId>()

    override fun launch(id: AppEntryId, sourceBounds: SourceBounds?): Boolean {
        launched += id to sourceBounds
        return canLaunch
    }

    override fun openAppInfo(id: AppEntryId, sourceBounds: SourceBounds?): Boolean {
        infoOpened += id
        return true
    }

    override fun uninstall(id: AppEntryId): Boolean {
        uninstalled += id
        return canUninstall
    }
}
