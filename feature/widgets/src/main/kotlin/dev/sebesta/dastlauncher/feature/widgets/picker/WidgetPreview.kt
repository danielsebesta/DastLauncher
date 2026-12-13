package dev.sebesta.dastlauncher.feature.widgets.picker

import android.graphics.Bitmap
import android.widget.RemoteViews

/** What the picker shows for a provider (widgets spec rule 10). */
internal sealed interface WidgetPreview {
    /** A live preview the provider generated on Android 15 and later. */
    data class Generated(val views: RemoteViews) : WidgetPreview

    /** The provider's static preview image. */
    data class Image(val bitmap: Bitmap) : WidgetPreview

    /** No preview: the app icon and the size are all there is. */
    data object None : WidgetPreview
}
