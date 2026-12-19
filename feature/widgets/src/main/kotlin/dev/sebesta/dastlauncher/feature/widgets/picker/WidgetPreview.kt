package dev.sebesta.dastlauncher.feature.widgets.picker

import android.graphics.Bitmap
import android.widget.RemoteViews

internal sealed interface WidgetPreview {
    data class Generated(val views: RemoteViews) : WidgetPreview

    data class Image(val bitmap: Bitmap) : WidgetPreview

    data object None : WidgetPreview
}
