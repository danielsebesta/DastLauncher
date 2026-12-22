package dev.sebesta.dastlauncher.data.usage

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.ZoneId
import javax.inject.Inject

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
            null
        }
    }

    override fun foregroundMillisSince(startMillis: Long): Map<String, Long> {
        if (!hasAccess()) return emptyMap()
        val stats = usageStats ?: return emptyMap()
        return try {
            stats.queryAndAggregateUsageStats(startMillis, clock()).orEmpty().mapValues {
                it.value.totalTimeInForeground
            }
        } catch (_: SecurityException) {
            emptyMap()
        }
    }
}
