package dev.sebesta.dastlauncher.feature.widgets.bind

import android.appwidget.AppWidgetProviderInfo
import android.os.UserHandle

/** A provider the user picked, with the height it starts at. */
internal data class ProviderSelection(
    val info: AppWidgetProviderInfo,
    val profile: UserHandle,
    val label: String,
    val heightDp: Int,
)
