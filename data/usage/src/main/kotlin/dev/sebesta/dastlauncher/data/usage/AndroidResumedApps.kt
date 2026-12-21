package dev.sebesta.dastlauncher.data.usage

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

internal class AndroidResumedApps(
    context: Context,
    private val reader: UsageStatsReader,
) : ResumedApps {
    private val usageStats = context.getSystemService(UsageStatsManager::class.java)
    private val ownPackage = context.packageName

    override fun resumedBetween(fromMillis: Long, toMillis: Long): List<String>? {
        val stats = usageStats ?: return null
        if (toMillis <= fromMillis || !reader.hasAccess()) return null
        return try {
            val events = stats.queryEvents(fromMillis, toMillis) ?: return null
            val event = UsageEvents.Event()
            buildList {
                while (events.getNextEvent(event)) {
                    val packageName = event.packageName
                    if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED && packageName != ownPackage) {
                        add(packageName)
                    }
                }
            }
        } catch (_: SecurityException) {
            null
        }
    }
}
