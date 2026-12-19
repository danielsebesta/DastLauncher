package dev.sebesta.dastlauncher.data.apps

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Rect
import android.net.Uri
import android.os.UserHandle
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppEntryId
import javax.inject.Inject

/** Starts by the entry's profile serial, so a work app opens in the work profile and not the personal one. */
internal class LauncherAppsActivityStarter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val origin: ClipRevealLaunchOrigin,
) : ActivityStarter {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    override fun startMainActivity(id: AppEntryId, sourceBounds: SourceBounds?): Boolean = start(id) { user ->
        launcherApps.startMainActivity(id.component(), user, sourceBounds?.toRect(), origin.options(sourceBounds))
    }

    override fun startAppDetails(id: AppEntryId, sourceBounds: SourceBounds?): Boolean = start(id) { user ->
        launcherApps.startAppDetailsActivity(id.component(), user, sourceBounds?.toRect(), null)
    }

    override fun startUninstall(id: AppEntryId): Boolean {
        val user = userManager.getUserForSerialNumber(id.profileSerial) ?: return false
        val intent = Intent(Intent.ACTION_DELETE, Uri.fromParts("package", id.packageName, null))
            .putExtra(Intent.EXTRA_USER, user)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (_: SecurityException) {
            false
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    // A profile that is gone, an app removed a moment ago and a launch the system refuses all mean "cannot open now".
    private inline fun start(id: AppEntryId, start: (UserHandle) -> Unit): Boolean {
        val user = userManager.getUserForSerialNumber(id.profileSerial) ?: return false
        return try {
            start(user)
            true
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalStateException) {
            false
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    private fun AppEntryId.component() = ComponentName(packageName, activityName)

    private fun SourceBounds.toRect() = Rect(left, top, right, bottom)
}
