package dev.sebesta.dastlauncher.feature.widgets.bind

import android.appwidget.AppWidgetProviderInfo
import android.os.UserHandle

internal data class InstalledProvider(
    val profile: UserHandle,
    val info: AppWidgetProviderInfo,
)
