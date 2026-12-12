package dev.sebesta.dastlauncher.data.search.shortcuts

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.LauncherApps
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.search.ShortcutLauncher
import javax.inject.Inject

/** Starts shortcuts through [LauncherApps], in the profile the row belongs to. */
internal class LauncherAppsShortcutLauncher @Inject constructor(
    @ApplicationContext context: Context,
) : ShortcutLauncher {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    override fun start(id: String): Boolean {
        val shortcut = ShortcutId.parse(id) ?: return false
        val user = userManager.getUserForSerialNumber(shortcut.profileSerial) ?: return false
        return try {
            launcherApps.startShortcut(shortcut.packageName, shortcut.shortcutId, null, null, user)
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
