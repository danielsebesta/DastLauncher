package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import javax.inject.Inject

internal class DefaultAppLauncher @Inject constructor(
    private val starter: ActivityStarter,
) : AppLauncher {
    override fun launch(id: AppEntryId, sourceBounds: SourceBounds?): Boolean =
        starter.startMainActivity(id, sourceBounds)

    override fun openAppInfo(id: AppEntryId, sourceBounds: SourceBounds?): Boolean =
        starter.startAppDetails(id, sourceBounds)
}
