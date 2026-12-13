package dev.sebesta.dastlauncher.feature.widgets.resize

import android.appwidget.AppWidgetProviderInfo
import android.os.Build
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import kotlin.math.roundToInt

/**
 * Height bounds and vertical resizability for a provider (widgets spec rule 17). The provider's resize limits are
 * pixels, so they are converted with the display [density] exactly as the picker converts its initial height; the
 * window cap comes from [WidgetHeightBounds], so rotating the window (portrait and landscape swapping) re-clamps
 * through the smaller safe height.
 */
internal object WidgetResizePolicy {
    fun isVerticallyResizable(info: AppWidgetProviderInfo?): Boolean =
        info != null && (info.resizeMode and AppWidgetProviderInfo.RESIZE_VERTICAL) != 0

    fun bounds(info: AppWidgetProviderInfo, windowHeightDp: Int, density: Float): WidgetHeightBounds {
        require(density > 0f)
        return WidgetHeightBounds.forProvider(
            safeWindowHeightDp = windowHeightDp,
            minResizeHeightDp = info.minResizeHeightOrZero().toDp(density),
            maxResizeHeightDp = info.maxResizeHeightOrZero().toDp(density),
        )
    }

    private fun AppWidgetProviderInfo.minResizeHeightOrZero(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) minResizeHeight else 0

    private fun AppWidgetProviderInfo.maxResizeHeightOrZero(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) maxResizeHeight else 0

    private fun Int.toDp(density: Float): Int = (this / density).roundToInt()
}
