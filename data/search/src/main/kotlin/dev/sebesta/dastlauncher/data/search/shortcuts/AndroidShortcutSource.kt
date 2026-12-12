package dev.sebesta.dastlauncher.data.search.shortcuts

import android.content.Context
import android.content.pm.LauncherApps
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Reads shortcuts through [LauncherApps]; without the home role, or in a locked profile, it quietly gives nothing. */
internal class AndroidShortcutSource @Inject constructor(
    @ApplicationContext context: Context,
) : ShortcutSource {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    override fun isHost(): Boolean = launcherApps.hasShortcutHostPermission()

    override fun read(packageName: String, profileSerial: Long): List<ShortcutRecord> {
        if (!isHost()) return emptyList()
        val user = userManager.getUserForSerialNumber(profileSerial) ?: return emptyList()
        val query = LauncherApps.ShortcutQuery().apply {
            setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED,
            )
            setPackage(packageName)
        }
        val shortcuts = try {
            launcherApps.getShortcuts(query, user)
        } catch (_: SecurityException) {
            return emptyList()
        } catch (_: IllegalStateException) {
            return emptyList()
        } catch (_: IllegalArgumentException) {
            return emptyList()
        }
        return shortcuts.orEmpty().map { shortcut ->
            ShortcutRecord(shortcut.id, shortcut.shortLabel?.toString(), shortcut.longLabel?.toString())
        }
    }
}
