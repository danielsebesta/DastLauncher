package dev.sebesta.dastlauncher.data.shortcuts

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.LaunchOrigin
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidShortcutPlatform @Inject constructor(
    @ApplicationContext context: Context,
    private val origin: LaunchOrigin,
) : ShortcutPlatform {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)
    private val densityDpi = context.resources.displayMetrics.densityDpi

    override fun isHost(): Boolean = launcherApps.hasShortcutHostPermission()

    override fun query(app: AppEntryId): List<AppShortcut> {
        val user = user(app.profileSerial) ?: return emptyList()
        val query = LauncherApps.ShortcutQuery()
            .setQueryFlags(QUERY_FLAGS)
            .setPackage(app.packageName)
            .setActivity(ComponentName(app.packageName, app.activityName))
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
        val start = origin.startOf(app, near = null)
        return try {
            launcherApps.startShortcut(app.packageName, shortcutId, start.sourceRect, start.optionsBundle, user)
            origin.onLaunched(app)
            true
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalStateException) {
            false
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    override fun canPin(app: AppEntryId, shortcutId: String): Boolean {
        val user = user(app.profileSerial) ?: return false
        val query = LauncherApps.ShortcutQuery()
            .setQueryFlags(QUERY_FLAGS)
            .setPackage(app.packageName)
            .setShortcutIds(listOf(shortcutId))
        return try {
            launcherApps.getShortcuts(query, user).orEmpty().any { it.isEnabled }
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalStateException) {
            false
        }
    }

    override fun reportPinnedSet(app: AppEntryId, shortcutIds: List<String>) {
        val user = user(app.profileSerial) ?: return
        try {
            launcherApps.pinShortcuts(app.packageName, shortcutIds, user)
        } catch (_: SecurityException) {
        } catch (_: IllegalStateException) {
        }
    }

    override fun icon(app: AppEntryId, shortcutId: String, sizePx: Int): Bitmap? =
        drawableOf(app, shortcutId) { _, drawable -> drawable.toCircleBitmap(sizePx) }

    override fun symbol(app: AppEntryId, shortcutId: String): Drawable? =
        drawableOf(app, shortcutId) { info, drawable ->
            drawable.takeIf { info.isDeclaredInManifest || !it.isPicture() }
        }

    private fun <T> drawableOf(
        app: AppEntryId,
        shortcutId: String,
        read: (ShortcutInfo, Drawable) -> T?,
    ): T? {
        val user = user(app.profileSerial) ?: return null
        val query = LauncherApps.ShortcutQuery()
            .setQueryFlags(QUERY_FLAGS)
            .setPackage(app.packageName)
            .setShortcutIds(listOf(shortcutId))
        return try {
            launcherApps.getShortcuts(query, user)?.firstOrNull()?.let { info ->
                launcherApps.getShortcutIconDrawable(info, densityDpi)?.let { read(info, it) }
            }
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
