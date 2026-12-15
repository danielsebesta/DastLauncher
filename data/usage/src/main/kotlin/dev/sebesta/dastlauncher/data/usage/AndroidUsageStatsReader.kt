package dev.sebesta.dastlauncher.data.usage

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.ZoneId
import javax.inject.Inject

/**
 * Reads [UsageStatsManager] behind the appop check. Usage access is granted in system settings
 * ([Settings.ACTION_USAGE_ACCESS_SETTINGS]), never requested at run time, so a missing grant simply reads as
 * "no minutes".
 */
internal class AndroidUsageStatsReader @Inject constructor(
    @ApplicationContext context: Context,
    private val clock: () -> Long = System::currentTimeMillis,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
) : UsageStatsReader {
    private val appOps = context.getSystemService(AppOpsManager::class.java)
    private val usageStats = context.getSystemService(UsageStatsManager::class.java)
    private val ownPackage = context.packageName

    override fun hasAccess(): Boolean =
        appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ownPackage) ==
            AppOpsManager.MODE_ALLOWED

    override fun foregroundMillisToday(packageName: String): Long? {
        if (!hasAccess()) return null
        val stats = usageStats ?: return null
        val now = clock()
        return try {
            stats
                .queryUsageStats(UsageStatsManager.INTERVAL_DAILY, dayStartMillis(now, zone()), now)
                .orEmpty()
                .filter { it.packageName == packageName }
                .sumOf { it.totalTimeInForeground }
        } catch (_: SecurityException) {
            // Access revoked between the check and the query.
            null
        }
    }
}
