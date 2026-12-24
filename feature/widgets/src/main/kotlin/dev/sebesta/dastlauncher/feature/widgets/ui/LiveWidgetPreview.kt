package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.viewinterop.AndroidView
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetPreviewHostView
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
internal fun LiveWidgetPreview(
    preview: WidgetPreview.Live,
    naturalSize: DpSize,
    onFail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnFail by rememberUpdatedState(onFail)
    key(preview) {
        AndroidView(
            factory = { context ->
                WidgetPreviewHostView(context).apply {
                    this.onFail = { currentOnFail() }
                    setAppWidget(AppWidgetManager.INVALID_APPWIDGET_ID, preview.info)
                    updateAppWidget(preview.views)
                }
            },
            modifier = modifier.scaledDownFrom(naturalSize),
        )
    }
}

internal fun Modifier.scaledDownFrom(naturalSize: DpSize): Modifier = layout { measurable, constraints ->
    val width = naturalSize.width.roundToPx().coerceAtLeast(1)
    val height = naturalSize.height.roundToPx().coerceAtLeast(1)
    val placeable = measurable.measure(Constraints.fixed(width, height))
    val scale = min(1f, min(constraints.maxWidth / width.toFloat(), constraints.maxHeight / height.toFloat()))
    val shownWidth = (width * scale).roundToInt()
    val shownHeight = (height * scale).roundToInt()
    layout(shownWidth, shownHeight) {
        placeable.placeWithLayer((shownWidth - width) / 2, (shownHeight - height) / 2) {
            scaleX = scale
            scaleY = scale
        }
    }
}
