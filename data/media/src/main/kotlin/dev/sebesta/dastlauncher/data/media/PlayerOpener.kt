package dev.sebesta.dastlauncher.data.media

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.PendingIntentOpener
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import javax.inject.Inject

internal class PlayerOpener @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appIndex: AppIndexRepository,
    private val appLauncher: AppLauncher,
    private val pendingIntents: PendingIntentOpener,
) {
    fun open(session: SessionState, sourceBounds: SourceBounds?): Boolean {
        val playerScreen = session.controller.sessionActivity()
        return (playerScreen != null && pendingIntents.open(playerScreen, sourceBounds)) ||
            openListedApp(session, sourceBounds) ||
            openPackage(session.controller.packageName)
    }

    private fun openListedApp(session: SessionState, sourceBounds: SourceBounds?): Boolean {
        val apps = appIndex.index.value.entries.filter { it.id.packageName == session.controller.packageName }
        val app = apps.firstOrNull { it.profileKind == session.profileKind } ?: return false
        return appLauncher.launch(app.id, sourceBounds)
    }

    private fun openPackage(packageName: String): Boolean {
        val launch = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        return try {
            context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
