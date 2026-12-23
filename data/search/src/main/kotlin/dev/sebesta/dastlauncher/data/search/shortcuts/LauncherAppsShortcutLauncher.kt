package dev.sebesta.dastlauncher.data.search.shortcuts

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.LauncherApps
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.apps.LaunchOrigin
import dev.sebesta.dastlauncher.data.search.ShortcutLauncher
import javax.inject.Inject

internal class LauncherAppsShortcutLauncher @Inject constructor(
    @ApplicationContext context: Context,
    private val origin: LaunchOrigin,
) : ShortcutLauncher {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    override fun start(id: String): Boolean {
        val shortcut = ShortcutId.parse(id) ?: return false
        val user = userManager.getUserForSerialNumber(shortcut.profileSerial) ?: return false
        val start = origin.startOf(id, near = null)
        return try {
            launcherApps.startShortcut(
                shortcut.packageName,
                shortcut.shortcutId,
                start.sourceRect,
                start.optionsBundle,
                user,
            )
            origin.onLaunched(id)
            true
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalStateException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
