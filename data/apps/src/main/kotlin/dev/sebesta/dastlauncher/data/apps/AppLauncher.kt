package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId

/**
 * Starts apps from every DastLauncher surface, so a launch opens the same activity in the same profile wherever the
 * user taps. Callers mark the launch on the app index and show the "no longer available" message themselves.
 */
interface AppLauncher {
    /**
     * Opens the entry's launcher activity in the entry's own profile. The system animates the launch from
     * [sourceBounds] when it is set. Returns false when the app can no longer be launched. DastLauncher's own
     * entry opens settings instead of launching home.
     */
    fun launch(id: AppEntryId, sourceBounds: SourceBounds? = null): Boolean

    /** Opens the system's app info screen for the entry, in the entry's own profile. False when it cannot open. */
    fun openAppInfo(id: AppEntryId, sourceBounds: SourceBounds? = null): Boolean

    /**
     * Opens the system's uninstall confirmation for the entry's app, in the entry's own profile. DastLauncher never
     * uninstalls without it. False when the system cannot show it.
     */
    fun uninstall(id: AppEntryId): Boolean
}
