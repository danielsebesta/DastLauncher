package dev.sebesta.dastlauncher.feature.home.data

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.graphics.Rect
import android.os.UserHandle
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppEntryId
import javax.inject.Inject

internal class LauncherAppsAppLauncher @Inject constructor(
    @ApplicationContext context: Context,
) : AppLauncher {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    override fun launch(id: AppEntryId, sourceBounds: SourceBounds?): Boolean = attempt(id) { component, user ->
        launcherApps.startMainActivity(component, user, sourceBounds?.toRect(), null)
    }

    override fun openAppInfo(id: AppEntryId, sourceBounds: SourceBounds?): Boolean = attempt(id) { component, user ->
        launcherApps.startAppDetailsActivity(component, user, sourceBounds?.toRect(), null)
    }

    private fun attempt(id: AppEntryId, start: (ComponentName, UserHandle) -> Unit): Boolean {
        val user = userManager.getUserForSerialNumber(id.profileSerial) ?: return false
        return try {
            start(ComponentName(id.packageName, id.activityName), user)
            true
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalStateException) {
            false
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    private fun SourceBounds.toRect() = Rect(left, top, right, bottom)
}
