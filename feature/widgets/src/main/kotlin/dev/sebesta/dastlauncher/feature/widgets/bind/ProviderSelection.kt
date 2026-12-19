package dev.sebesta.dastlauncher.feature.widgets.bind

import android.appwidget.AppWidgetProviderInfo
import android.os.UserHandle

internal data class ProviderSelection(
    val info: AppWidgetProviderInfo,
    val profile: UserHandle,
    val label: String,
    val heightDp: Int,
)
