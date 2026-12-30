package dev.sebesta.dastlauncher.feature.glance.summary.digest

import dev.sebesta.dastlauncher.data.notifications.QuietSummaryDelivery
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class AndroidQuietDelivery @Inject constructor(
    settings: SettingsRepository,
    private val notifier: AndroidSummaryNotifier,
) : QuietSummaryDelivery {
    override val enabled = settings.summarySchedule.map { it.collectQuiet }.distinctUntilChanged()

    override fun show(count: Int, apps: Int, ticket: Long): Boolean =
        runCatching { notifier.send(DigestCounts(count, apps), ticket) }.getOrDefault(false)

    override fun clear() {
        runCatching { notifier.clearQuiet() }
    }
}
