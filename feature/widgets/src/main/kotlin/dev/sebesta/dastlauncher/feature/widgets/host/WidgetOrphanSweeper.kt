package dev.sebesta.dastlauncher.feature.widgets.host

import dev.sebesta.dastlauncher.core.widgets.WidgetIdSweep
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import javax.inject.Inject
import javax.inject.Singleton

/** Frees host ids that no placement holds: a provider keeps updating a widget nobody shows (spec rule 23). */
@Singleton
internal class WidgetOrphanSweeper @Inject constructor(private val host: WidgetHostGateway) {
    /** Returns the ids it deleted. Ids of pending placements are kept: their configure result may still arrive. */
    fun sweep(placements: List<WidgetPlacement>): Set<Int> {
        val orphans = WidgetIdSweep.orphanIds(
            hostIds = host.getAppWidgetIds(),
            persistedIds = placements.filterNot { it.isPendingConfig }.mapNotNull { it.appWidgetId }.toSet(),
            activePendingConfigIds = placements.filter { it.isPendingConfig }.mapNotNull { it.appWidgetId }.toSet(),
        )
        orphans.forEach(host::deleteAppWidgetId)
        return orphans
    }
}
