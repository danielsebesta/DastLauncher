package dev.sebesta.dastlauncher.data.shortcuts

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppEntryId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidShortcutPlatform @Inject constructor(
    @ApplicationContext context: Context,
) : ShortcutPlatform {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val shortcutManager = context.getSystemService(ShortcutManager::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)
    private val densityDpi = context.resources.displayMetrics.densityDpi

    override fun isHost(): Boolean = launcherApps.hasShortcutHostPermission()

    override fun query(app: AppEntryId): List<AppShortcut> {
        val user = user(app.profileSerial) ?: return emptyList()
        val query = LauncherApps.ShortcutQuery()
            .setQueryFlags(QUERY_FLAGS)
            .setPackage(app.packageName)
            .setActivity(ComponentName(app.packageName, app.activityName))
        // A locked profile, a package removed a moment ago and a lost host role all mean "nothing to show now".
        return try {
            launcherApps.getShortcuts(query, user).orEmpty().map(ShortcutInfo::toAppShortcut)
        } catch (_: SecurityException) {
            emptyList()
        } catch (_: IllegalStateException) {
            emptyList()
        }
    }

    override fun start(app: AppEntryId, shortcutId: String): Boolean {
        val user = user(app.profileSerial) ?: return false
        return try {
            launcherApps.startShortcut(app.packageName, shortcutId, null, null, user)
            true
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalStateException) {
            false
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    override fun requestPin(app: AppEntryId, shortcutId: String): PinRequestResult {
        val user = user(app.profileSerial) ?: return PinRequestResult.Gone
        if (!shortcutManager.isRequestPinShortcutSupported) return PinRequestResult.NotSupported
        val query = LauncherApps.ShortcutQuery()
            .setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC,
            )
            .setPackage(app.packageName)
            .setShortcutIds(listOf(shortcutId))
        return try {
            val info = launcherApps.getShortcuts(query, user)?.firstOrNull()
                ?: return PinRequestResult.Gone
            if (shortcutManager.requestPinShortcut(info, null)) {
                PinRequestResult.Requested
            } else {
                PinRequestResult.NotSupported
            }
        } catch (_: SecurityException) {
            PinRequestResult.NotHost
        } catch (_: IllegalStateException) {
            PinRequestResult.Gone
        }
    }

    override fun reportPinnedSet(app: AppEntryId, shortcutIds: List<String>) {
        val user = user(app.profileSerial) ?: return
        try {
            // Not cumulative: this call is the launcher's whole pinned set for the package (app-popup rule 51).
            launcherApps.pinShortcuts(app.packageName, shortcutIds, user)
        } catch (_: SecurityException) {
        } catch (_: IllegalStateException) {
        }
    }

    override fun icon(app: AppEntryId, shortcutId: String, sizePx: Int): Bitmap? {
        val user = user(app.profileSerial) ?: return null
        val query = LauncherApps.ShortcutQuery()
            .setQueryFlags(QUERY_FLAGS)
            .setPackage(app.packageName)
            .setShortcutIds(listOf(shortcutId))
        return try {
            val info = launcherApps.getShortcuts(query, user)?.firstOrNull() ?: return null
            // The unbadged call: the row already says which profile the app belongs to.
            launcherApps.getShortcutIconDrawable(info, densityDpi)?.toCircleBitmap(sizePx)
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalStateException) {
            null
        }
    }

    override fun onShortcutsChanged(listener: (packageName: String) -> Unit) {
        launcherApps.registerCallback(PackageCallback(listener), Handler(Looper.getMainLooper()))
    }

    private fun user(serial: Long): UserHandle? = userManager.getUserForSerialNumber(serial)

    private companion object {
        const val QUERY_FLAGS = LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
            LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
            LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
    }
}

private fun ShortcutInfo.toAppShortcut() = AppShortcut(
    id = id,
    shortLabel = shortLabel?.toString().orEmpty(),
    longLabel = longLabel?.toString().orEmpty(),
    rank = rank,
    isManifest = isDeclaredInManifest,
    isDynamic = isDynamic,
    isEnabled = isEnabled,
    isPinned = isPinned,
    disabledMessage = disabledMessage?.toString(),
)

/** Every report that can change an app's shortcuts is "read this package again". */
private class PackageCallback(private val listener: (packageName: String) -> Unit) : LauncherApps.Callback() {
    override fun onShortcutsChanged(packageName: String, shortcuts: MutableList<ShortcutInfo>, user: UserHandle) =
        listener(packageName)

    override fun onPackageRemoved(packageName: String, user: UserHandle) = listener(packageName)

    override fun onPackageAdded(packageName: String, user: UserHandle) = listener(packageName)

    override fun onPackageChanged(packageName: String, user: UserHandle) = listener(packageName)

    override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) =
        packageNames.forEach(listener)

    override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) =
        packageNames.forEach(listener)
}
