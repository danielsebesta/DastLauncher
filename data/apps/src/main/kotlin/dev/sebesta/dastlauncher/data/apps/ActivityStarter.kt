package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId

/** The system calls that start an activity, behind an interface so [DefaultAppLauncher] can be tested with a fake. */
internal interface ActivityStarter {
    /** Starts the launcher activity of [id] in its profile. False when the profile, app or activity is gone. */
    fun startMainActivity(id: AppEntryId, sourceBounds: SourceBounds?): Boolean

    /** Starts the system's app info screen for the app of [id], in its profile. */
    fun startAppDetails(id: AppEntryId, sourceBounds: SourceBounds?): Boolean

    /** Starts the system's uninstall confirmation for the app of [id], in its profile. */
    fun startUninstall(id: AppEntryId): Boolean
}
