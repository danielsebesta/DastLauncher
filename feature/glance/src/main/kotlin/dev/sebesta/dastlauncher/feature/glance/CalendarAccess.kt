package dev.sebesta.dastlauncher.feature.glance

import android.Manifest

internal interface CalendarAccess {
    val granted: Boolean

    val promptVisible: Boolean

    fun refresh()

    fun dismissPrompt()

    companion object {
        const val PERMISSION: String = Manifest.permission.READ_CALENDAR
    }
}
