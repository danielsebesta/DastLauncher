package dev.sebesta.dastlauncher.data.apps

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class LauncherAppsShortcuts @Inject constructor(
    @ApplicationContext context: Context,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
    private val origin: LaunchOrigin,
) : AppShortcuts {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    override suspend fun read(id: AppEntryId): List<AppShortcut> = withContext(dispatcher) { query(id) }

    private fun query(id: AppEntryId): List<AppShortcut> {
        val user = userManager.getUserForSerialNumber(id.profileSerial) ?: return emptyList()
        val query = LauncherApps.ShortcutQuery()
            .setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST,
            )
            .setPackage(id.packageName)
            .setActivity(ComponentName(id.packageName, id.activityName))
        val shortcuts = try {
            launcherApps.getShortcuts(query, user)
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalStateException) {
            null
        }
        return shortcuts.orEmpty().map { it.toAppShortcut() }
    }

    override fun start(id: AppEntryId, shortcutId: String): Boolean {
        val user = userManager.getUserForSerialNumber(id.profileSerial) ?: return false
        val start = origin.startOf(id, near = null)
        return try {
            launcherApps.startShortcut(id.packageName, shortcutId, start.sourceRect, start.optionsBundle, user)
            origin.onLaunched(id)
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

private fun ShortcutInfo.toAppShortcut() = AppShortcut(
    id = id,
    shortLabel = shortLabel?.toString().orEmpty(),
    longLabel = longLabel?.toString().orEmpty(),
    rank = rank,
    isManifest = isDeclaredInManifest,
    isEnabled = isEnabled,
)
