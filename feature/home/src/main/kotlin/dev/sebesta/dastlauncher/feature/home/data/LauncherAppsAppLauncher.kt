package dev.sebesta.dastlauncher.feature.home.data

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.graphics.Rect
import android.os.UserHandle
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class LauncherAppsAppLauncher @Inject constructor(
    @ApplicationContext context: Context,
) : AppLauncher {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    override fun launch(key: AppKey, sourceBounds: SourceBounds?): Boolean = attempt(key) { component, user ->
        launcherApps.startMainActivity(component, user, sourceBounds?.toRect(), null)
    }

    override fun openAppInfo(key: AppKey, sourceBounds: SourceBounds?): Boolean = attempt(key) { component, user ->
        launcherApps.startAppDetailsActivity(component, user, sourceBounds?.toRect(), null)
    }

    private fun attempt(key: AppKey, start: (ComponentName, UserHandle) -> Unit): Boolean {
        val user = userManager.getUserForSerialNumber(key.profileSerial) ?: return false
        return try {
            start(ComponentName(key.packageName, key.activityName), user)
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
