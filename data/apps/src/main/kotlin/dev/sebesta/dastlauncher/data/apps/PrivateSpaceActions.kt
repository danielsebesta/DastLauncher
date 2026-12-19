package dev.sebesta.dastlauncher.data.apps

import android.content.Context

interface PrivateSpaceActions {
    val offersSettings: Boolean

    fun installApps(host: Context, profileSerial: Long): Boolean

    fun openSettings(host: Context): Boolean

    companion object {
        val None: PrivateSpaceActions = object : PrivateSpaceActions {
            override val offersSettings: Boolean = false

            override fun installApps(host: Context, profileSerial: Long): Boolean = false

            override fun openSettings(host: Context): Boolean = false
        }
    }
}
