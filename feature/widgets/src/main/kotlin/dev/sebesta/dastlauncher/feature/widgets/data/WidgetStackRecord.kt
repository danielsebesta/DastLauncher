package dev.sebesta.dastlauncher.feature.widgets.data

import dev.sebesta.dastlauncher.data.widgets.WidgetSurface

data class WidgetStackRecord(
    val id: String,
    val surface: WidgetSurface,
    val sortOrder: Int,
    val selectedPage: Int,
    val memberUuids: List<String>,
) {
    val size: Int get() = memberUuids.size
}
