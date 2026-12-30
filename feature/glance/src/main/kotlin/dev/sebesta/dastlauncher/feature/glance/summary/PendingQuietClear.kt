package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.data.notifications.model.AppSheet

internal class PendingQuietClear(val id: Long, val keys: Set<String>) {
    fun hideFrom(sheets: Collection<AppSheet>): List<AppSheet> = sheets.map { sheet ->
        sheet.copy(primary = sheet.primary.filterNot { it.collected && it.key in keys })
    }
}
