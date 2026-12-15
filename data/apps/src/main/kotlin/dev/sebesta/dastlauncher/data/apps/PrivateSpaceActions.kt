package dev.sebesta.dastlauncher.data.apps

import android.content.Context

/**
 * What the private-space header asks the system to do (app index spec rules 51 and 52).
 * Nothing here is written down: the calls only hand the system's own sender to the activity that is showing home.
 */
interface PrivateSpaceActions {
    /** Android 16+ can open the system's private space settings. Below that the header hides the action. */
    val offersSettings: Boolean

    /**
     * The system's app-store chooser for the private profile (`LauncherApps.getAppMarketActivityIntent`).
     * False when the system has no chooser or refuses the sender.
     */
    fun installApps(host: Context, profileSerial: Long): Boolean

    /**
     * The system's private space settings (`LauncherApps.getPrivateSpaceSettingsIntent`).
     * False below Android 16 or when the system refuses.
     */
    fun openSettings(host: Context): Boolean

    companion object {
        /** Tests and a process that has not been given the real actions. */
        val None: PrivateSpaceActions = object : PrivateSpaceActions {
            override val offersSettings: Boolean = false

            override fun installApps(host: Context, profileSerial: Long): Boolean = false

            override fun openSettings(host: Context): Boolean = false
        }
    }
}
