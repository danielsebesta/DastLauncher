package dev.sebesta.dastlauncher.feature.home.ui

import android.appwidget.AppWidgetHostView
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import kotlin.math.roundToInt

@Stable
internal class WidgetPicture {
    var host: View? = null

    var item: Rect = Rect.Zero

    var image by mutableStateOf<ImageBitmap?>(null)
        private set

    var offset = Offset.Zero
        private set

    var height = 0f
        private set

    fun take(widget: Rect?) {
        if (widget == null) return clear()
        val root = host?.rootView ?: return
        val area = widget.takeIf { it.width >= 1f && it.height >= 1f } ?: return
        if (item.height < 1f) return
        val bitmap = createBitmap(area.width.roundToInt(), area.height.roundToInt())
        val canvas = Canvas(bitmap)
        val drawn = root.widgetViews().count { view -> canvas.draw(view, area) }
        if (drawn == 0) return
        offset = area.topLeft - item.topLeft
        height = item.height
        image = bitmap.asImageBitmap()
    }

    private fun clear() {
        image = null
        offset = Offset.Zero
        height = 0f
    }

    private fun Canvas.draw(view: View, area: Rect): Boolean {
        val place = IntArray(2).also(view::getLocationInWindow)
        val centre = Offset(place[0] + view.width / 2f, place[1] + view.height / 2f)
        if (!view.isShown || !area.contains(centre)) return false
        val saved = save()
        translate(place[0] - area.left, place[1] - area.top)
        val result = runCatching { view.draw(this) }
        restoreToCount(saved)
        return result.isSuccess
    }

    private fun View.widgetViews(): Sequence<AppWidgetHostView> = when (this) {
        is AppWidgetHostView -> sequenceOf(this)
        is ViewGroup -> (0 until childCount).asSequence().flatMap { getChildAt(it).widgetViews() }
        else -> emptySequence()
    }
}
