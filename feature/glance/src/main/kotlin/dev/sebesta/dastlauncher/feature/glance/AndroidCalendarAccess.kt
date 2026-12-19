package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import android.content.pm.PackageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidCalendarAccess @Inject constructor(
    @ApplicationContext private val context: Context,
) : CalendarAccess {
    private var grantedState: Boolean = isGranted()
    private var promptDismissed: Boolean = false

    override val granted: Boolean get() = grantedState

    override val promptVisible: Boolean get() = !grantedState && !promptDismissed

    override fun refresh() {
        grantedState = isGranted()
        if (grantedState) promptDismissed = false
    }

    override fun dismissPrompt() {
        promptDismissed = true
    }

    private fun isGranted(): Boolean =
        context.checkSelfPermission(CalendarAccess.PERMISSION) == PackageManager.PERMISSION_GRANTED
}
