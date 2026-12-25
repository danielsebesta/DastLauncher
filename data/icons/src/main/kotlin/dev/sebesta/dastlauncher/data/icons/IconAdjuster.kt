package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId

internal fun interface IconAdjuster {
    fun adjust(id: AppEntryId): IconAdjustment
}
