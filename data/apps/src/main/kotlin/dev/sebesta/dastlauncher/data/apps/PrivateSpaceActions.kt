package dev.sebesta.dastlauncher.data.apps

import android.content.Context

interface PrivateSpaceActions {
    val offersSettings: Boolean

    fun installApps(host: Context, profileSerial: Long): Boolean

    fun openSettings(host: Context): Boolean
}
