package dev.sebesta.dastlauncher.feature.glance.summary.digest

import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.feature.glance.summary.summarizeNotifications
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * What the alarm does when it fires (notifications spec §2.9, opt-in scheduled summary): count what the on-demand
 * summary would list, post the one notification when that is more than nothing, and arm the next time.
 */
class SummaryDigest @Inject internal constructor(
    private val settings: SettingsRepository,
    private val notifications: RowNotificationsSource,
    private val appIndex: AppIndexRepository,
    private val scheduler: SummaryScheduler,
    private val notifier: SummaryNotifier,
) {
    suspend fun fire() {
        val schedule = settings.summarySchedule.first()
        try {
            if (schedule.enabled) {
                val counts = currentCounts()
                if (counts.notifications > 0) notifier.post(counts)
            }
        } finally {
            scheduler.arm(schedule)
        }
    }

    /**
     * The alarm may start a process that the listener and the app index have not filled yet; each is given a moment,
     * and a summary that finds nothing in that time posts nothing rather than guessing.
     */
    private suspend fun currentCounts(): DigestCounts {
        val sheets = withTimeoutOrNull(SETTLE) { notifications.sheets.first { it.isNotEmpty() } }.orEmpty()
        val index = withTimeoutOrNull(SETTLE) { appIndex.index.first { it.status != AppIndexStatus.Loading } }
            ?: appIndex.index.first()
        return countsOf(sheets.values, index)
    }

    private fun countsOf(
        sheets: Collection<AppSheet>,
        index: AppIndex,
    ): DigestCounts {
        val groups = summarizeNotifications(sheets, index)
        return DigestCounts(notifications = groups.sumOf { it.count }, apps = groups.size)
    }

    private companion object {
        val SETTLE: Duration = 4.seconds
    }
}
