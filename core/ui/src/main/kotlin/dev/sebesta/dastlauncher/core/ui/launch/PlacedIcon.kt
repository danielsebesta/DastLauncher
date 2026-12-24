package dev.sebesta.dastlauncher.core.ui.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.GraphicsContext
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import kotlinx.coroutines.CompletableDeferred

internal class PlacedIcon(
    val target: Any,
    val landingPlace: IconPlace?,
    private val graphics: GraphicsContext,
) {
    var coordinates: LayoutCoordinates? = null

    var covered: Boolean by mutableStateOf(false)

    private var wanted: CompletableDeferred<GraphicsLayer>? by mutableStateOf(null)

    fun visibleScreenBounds(): Rect? = screenBounds { shown, whole -> shown.area >= whole.area * MIN_VISIBLE_SHARE }

    fun wholeScreenBounds(): Rect? = screenBounds { shown, whole ->
        shown.width >= whole.width - ROUNDING && shown.height >= whole.height - ROUNDING
    }

    private fun screenBounds(accepts: (shown: Rect, whole: Rect) -> Boolean): Rect? = runCatching {
        coordinates?.takeIf { it.isAttached }?.screenBoundsWhen(accepts)
    }.getOrNull()

    suspend fun picture(): ImageBitmap {
        val request = CompletableDeferred<GraphicsLayer>()
        wanted = request
        try {
            return request.await().toImageBitmap()
        } finally {
            if (wanted === request) wanted = null
            if (request.isCompleted && !request.isCancelled) graphics.releaseGraphicsLayer(request.await())
        }
    }

    fun ContentDrawScope.drawIcon() {
        val request = wanted
        if (request != null && request.isActive) {
            val layer = graphics.createGraphicsLayer()
            layer.record { this@drawIcon.drawContent() }
            request.complete(layer)
        }
        if (!covered) drawContent()
    }
}

private fun LayoutCoordinates.screenBoundsWhen(accepts: (shown: Rect, whole: Rect) -> Boolean): Rect? {
    val end = Offset(size.width.toFloat(), size.height.toFloat())
    val inWindow = Rect(localToWindow(Offset.Zero), localToWindow(end))
    val visible = inWindow.area > 0f && accepts(boundsInWindow(), inWindow)
    return if (visible) Rect(localToScreen(Offset.Zero), localToScreen(end)) else null
}

internal val Rect.area: Float
    get() = if (isEmpty) 0f else width * height

private const val MIN_VISIBLE_SHARE = 0.5f
private const val ROUNDING = 1f
