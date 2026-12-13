package dev.sebesta.dastlauncher.data.widgets

/**
 * Host ids that no committed placement still references.
 * Active pending-config ids are kept: configuration can still return a result after process death.
 * Abandoned pending ids are left out of [activePendingConfigIds], so they are orphans and can be deleted.
 */
object WidgetIdSweep {
    fun orphanIds(
        hostIds: Set<Int>,
        persistedIds: Set<Int>,
        activePendingConfigIds: Set<Int>,
    ): Set<Int> = hostIds - persistedIds - activePendingConfigIds
}
