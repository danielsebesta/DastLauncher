package dev.sebesta.dastlauncher.data.apps

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppEntryId
import javax.inject.Inject

internal class DefaultAppLauncher(
    private val starter: ActivityStarter,
    private val settingsOpener: LauncherSettingsOpener,
    private val ownPackageName: String,
) : AppLauncher {
    @Inject
    constructor(
        starter: ActivityStarter,
        settingsOpener: LauncherSettingsOpener,
        @ApplicationContext context: Context,
    ) : this(starter, settingsOpener, context.packageName)

    /**
     * DastLauncher's own entry opens settings, never the home activity as a generic launch, so tapping it from
     * home does not just land back on home (app index spec rule 2).
     */
    override fun launch(id: AppEntryId, sourceBounds: SourceBounds?): Boolean =
        if (id.packageName == ownPackageName) {
            settingsOpener.open()
        } else {
            starter.startMainActivity(id, sourceBounds)
        }

    override fun openAppInfo(id: AppEntryId, sourceBounds: SourceBounds?): Boolean =
        starter.startAppDetails(id, sourceBounds)

    override fun uninstall(id: AppEntryId): Boolean = starter.startUninstall(id)
}
