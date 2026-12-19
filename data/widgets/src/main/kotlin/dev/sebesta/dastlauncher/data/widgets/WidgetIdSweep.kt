package dev.sebesta.dastlauncher.data.widgets

object WidgetIdSweep {
    fun orphanIds(
        hostIds: Set<Int>,
        persistedIds: Set<Int>,
        activePendingConfigIds: Set<Int>,
    ): Set<Int> = hostIds - persistedIds - activePendingConfigIds
}
