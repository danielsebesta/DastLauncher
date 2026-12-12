package dev.sebesta.dastlauncher.feature.search.data

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppEntryId
import javax.inject.Inject

/** Starts by the index entry's profile serial, so a work app opens in the work profile and not the personal one. */
internal class LauncherAppsAppStarter @Inject constructor(
    @ApplicationContext context: Context,
) : AppStarter {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    override fun start(id: AppEntryId): Boolean {
        val user = userManager.getUserForSerialNumber(id.profileSerial) ?: return false
        return try {
            launcherApps.startMainActivity(ComponentName(id.packageName, id.activityName), user, null, null)
            true
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalStateException) {
            false
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
