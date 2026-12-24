package dev.sebesta.dastlauncher.feature.widgets.picker

import android.appwidget.AppWidgetProviderInfo
import android.graphics.Bitmap
import android.widget.RemoteViews

internal sealed interface WidgetPreview {
    data class Live(val info: AppWidgetProviderInfo, val views: RemoteViews? = null) : WidgetPreview

    data class Image(val bitmap: Bitmap) : WidgetPreview

    data object None : WidgetPreview
}
