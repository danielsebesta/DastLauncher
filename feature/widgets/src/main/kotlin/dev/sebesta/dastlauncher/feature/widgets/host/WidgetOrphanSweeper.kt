package dev.sebesta.dastlauncher.feature.widgets.host

import dev.sebesta.dastlauncher.data.widgets.WidgetIdSweep
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class WidgetOrphanSweeper @Inject constructor(private val host: WidgetHostGateway) {
    fun sweep(placements: List<WidgetPlacement>): Set<Int> {
        val orphans = WidgetIdSweep.orphanIds(
            hostIds = host.getAppWidgetIds(),
            persistedIds = placements.filterNot { it.isPendingConfig }.mapNotNull { it.appWidgetId }.toSet(),
            activePendingConfigIds = placements.filter { it.isPendingConfig }.mapNotNull { it.appWidgetId }.toSet(),
        )
        return orphans.filterTo(mutableSetOf()) { appWidgetId ->
            runCatching { host.deleteAppWidgetId(appWidgetId) }.isSuccess
        }
    }
}
